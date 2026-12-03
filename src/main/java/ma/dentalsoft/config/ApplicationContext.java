package ma.dentalsoft.config;

import java.util.Properties;
import org.springframework.beans.BeansException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.PropertiesPropertySource;

/**
 * Facade du contexte Spring Boot utilisee par l'application Swing.
 *
 * <p>Le conteneur Spring instancie les repositories, services et controleurs,
 * puis injecte leurs dependances par constructeur. Cette classe conserve une
 * API simple ({@link #getInstance()} et {@link #getBean(Class)}) pour ne pas
 * coupler les vues Swing au conteneur.</p>
 */
public final class ApplicationContext {

    private static volatile ApplicationContext instance;

    private final AnnotationConfigApplicationContext spring;

    private ApplicationContext() {
        Properties properties = AppConfig.load();
        spring = new AnnotationConfigApplicationContext();
        // Rend repository.mode visible par les @ConditionalOnProperty avant le refresh.
        spring.getEnvironment().getPropertySources()
                .addFirst(new PropertiesPropertySource("dentalsoft", properties));
        spring.register(SpringConfiguration.class);
        spring.refresh();
        String mode = properties.getProperty("repository.mode", "memory").trim();
        System.out.printf(
                "[OK] Contexte Spring initialise (mode=%s) : Repository, Service, Controller, Auth, Authorization, User.%n",
                mode);
        Runtime.getRuntime().addShutdownHook(
                new Thread(this::close, "dentalsoft-spring-shutdown"));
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

    public <T> T getBean(Class<T> beanClass) {
        try {
            return spring.getBean(beanClass);
        } catch (BeansException e) {
            throw new IllegalArgumentException(
                    "Aucun composant Spring enregistre pour : " + beanClass.getName(), e);
        }
    }

    public void close() {
        if (spring.isActive()) {
            spring.close();
        }
    }
}
