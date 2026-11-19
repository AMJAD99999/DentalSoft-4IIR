package ma.dentalsoft.config;

import java.lang.reflect.Constructor;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import ma.dentalsoft.repository.api.PatientRepo;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.PatientService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.ui.controllers.api.PatientController;

/**
 * Conteneur IoC minimaliste de DentalSoft.
 *
 * <p>Il lit la configuration, cree le repository Patient selon le mode choisi
 * ({@code mysql} ou {@code memory}), puis injecte les dependances par
 * constructeur : Repository -&gt; Service -&gt; Controller. Le socle
 * d'authentification utilise actuellement un repository memoire.</p>
 */
public final class ApplicationContext {

    private static volatile ApplicationContext instance;

    private final Map<Class<?>, Object> beansByClass = new HashMap<>();
    private Connection connection;

    private ApplicationContext() {
        try {
            Properties properties = AppConfig.load();
            String mode = required(properties, "repository.mode").toLowerCase(Locale.ROOT);

            PatientRepo patientRepo = createPatientRepository(properties, mode);
            UserRepository userRepository = createUserRepository(properties, mode);

            PatientService patientService = createBean(
                    properties, "service.patientService", PatientService.class,
                    PatientRepo.class, patientRepo);
            PatientController patientController = createBean(
                    properties, "controller.patientController", PatientController.class,
                    PatientService.class, patientService);
            AuthService authService = createBean(
                    properties, "service.authService", AuthService.class,
                    UserRepository.class, userRepository);
            AuthorizationService authorizationService = createBean(
                    properties, "service.authorizationService", AuthorizationService.class,
                    AuthService.class, authService);
            UserService userService = createBean(
                    properties, "service.userService", UserService.class,
                    new Class<?>[]{UserRepository.class, AuthorizationService.class},
                    userRepository, authorizationService);

            beansByClass.put(PatientRepo.class, patientRepo);
            beansByClass.put(UserRepository.class, userRepository);
            beansByClass.put(PatientService.class, patientService);
            beansByClass.put(PatientController.class, patientController);
            beansByClass.put(AuthService.class, authService);
            beansByClass.put(AuthorizationService.class, authorizationService);
            beansByClass.put(UserService.class, userService);

            if (connection != null) {
                beansByClass.put(Connection.class, connection);
                Runtime.getRuntime().addShutdownHook(new Thread(this::closeConnection));
            }

            System.out.printf(
                    "[OK] Contexte IoC initialise (mode=%s) : Repository, Service, Controller, Auth, Authorization, User.%n",
                    mode);
        } catch (Exception e) {
            closeConnection();
            throw new IllegalStateException(
                    "Initialisation de DentalSoft echouee : " + rootMessage(e), e);
        }
    }

    public static ApplicationContext getInstance() {
        if (instance == null) {
            synchronized (ApplicationContext.class) {
                if (instance == null) {
                    instance = new ApplicationContext();
                }
            }
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> beanClass) {
        Object bean = beansByClass.get(beanClass);
        if (bean == null) {
            throw new IllegalArgumentException(
                    "Aucun composant enregistre pour : " + beanClass.getName());
        }
        return (T) bean;
    }

    private PatientRepo createPatientRepository(Properties properties, String mode)
            throws Exception {
        return switch (mode) {
            case "memory" -> {
                String className = required(properties, "dao.patientDao.memory");
                yield (PatientRepo) Class.forName(className)
                        .getDeclaredConstructor()
                        .newInstance();
            }
            case "mysql" -> {
                connection = JdbcConnectionFactory.createConnection(properties);
                yield createBean(properties, "dao.patientDao", PatientRepo.class,
                        Connection.class, connection);
            }
            default -> throw new IllegalStateException(
                    "Mode repository inconnu : " + mode + ". Valeurs acceptees : mysql, memory.");
        };
    }

    private UserRepository createUserRepository(Properties properties, String mode)
            throws Exception {
        return switch (mode) {
            case "memory" -> {
                String className = required(properties, "dao.userDao.memory");
                yield (UserRepository) Class.forName(className)
                        .getDeclaredConstructor()
                        .newInstance();
            }
            case "mysql" -> createBean(
                    properties, "dao.userDao", UserRepository.class,
                    Connection.class, connection);
            default -> throw new IllegalStateException(
                    "Mode repository inconnu : " + mode + ". Valeurs acceptees : mysql, memory.");
        };
    }

    private static <T> T createBean(Properties properties,
                                    String key,
                                    Class<T> expectedType,
                                    Class<?> constructorParameterType,
                                    Object constructorParameter) throws Exception {
        return createBean(properties, key, expectedType,
                new Class<?>[]{constructorParameterType}, constructorParameter);
    }

    private static <T> T createBean(Properties properties,
                                    String key,
                                    Class<T> expectedType,
                                    Class<?>[] constructorParameterTypes,
                                    Object... constructorParameters) throws Exception {
        String className = required(properties, key);
        Constructor<?> constructor = Class.forName(className)
                .getDeclaredConstructor(constructorParameterTypes);
        return expectedType.cast(constructor.newInstance(constructorParameters));
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Propriete absente : " + key);
        }
        return value.trim();
    }

    private static String rootMessage(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage() == null ? current.toString() : current.getMessage();
    }

    private void closeConnection() {
        if (connection == null) {
            return;
        }
        try {
            if (!connection.isClosed()) {
                connection.close();
                System.out.println("[INFO] Connexion MySQL fermee.");
            }
        } catch (SQLException e) {
            System.err.println("[WARN] Fermeture MySQL : " + e.getMessage());
        }
    }
}
