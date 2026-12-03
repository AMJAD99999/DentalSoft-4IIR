package ma.dentalsoft.config;

import java.sql.Connection;
import java.util.Properties;
import ma.dentalsoft.repository.api.PatientRepo;
import ma.dentalsoft.repository.api.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Spring Boot du contexte applicatif DentalSoft.
 *
 * <p>Spring instancie les services et le controleur (annotations
 * {@code @Service} / {@code @Component}) puis injecte leurs dependances par
 * constructeur. Le repository est choisi avec {@code repository.mode} :</p>
 *
 * <ul>
 *   <li>{@code memory} (par defaut si absent) : donnees fictives, aucun MySQL ;</li>
 *   <li>{@code mysql} : DAO JDBC sur la connexion fournie par
 *       {@link JdbcConnectionFactory}.</li>
 * </ul>
 */
@Configuration
@ComponentScan(basePackages = {
        "ma.dentalsoft.service",
        "ma.dentalsoft.ui.controllers"
})
public class SpringConfiguration {

    @Bean
    public Properties appProperties() {
        return AppConfig.load();
    }

    /** Mode demonstration / tests : aucun serveur base de donnees requis. */
    @Configuration
    @ConditionalOnProperty(name = "repository.mode", havingValue = "memory", matchIfMissing = true)
    static class MemoryRepositories {

        @Bean
        public PatientRepo patientRepo() {
            return new ma.dentalsoft.repository.memoryDataBase.PatientRepoImpl();
        }

        @Bean
        public UserRepository userRepository() {
            return new ma.dentalsoft.repository.memoryDataBase.UserRepoImpl();
        }
    }

    /** Mode production : JDBC/MySQL, SQL uniquement dans les DAO. */
    @Configuration
    @ConditionalOnProperty(name = "repository.mode", havingValue = "mysql")
    static class MysqlRepositories {

        @Bean(destroyMethod = "close")
        public Connection connection(@Qualifier("appProperties") Properties appProperties) {
            return JdbcConnectionFactory.createConnection(appProperties);
        }

        @Bean
        public PatientRepo patientRepo(Connection connection) {
            return new ma.dentalsoft.repository.mySql.PatientRepoImpl(connection);
        }

        @Bean
        public UserRepository userRepository(Connection connection) {
            return new ma.dentalsoft.repository.mySql.UserRepoImpl(connection);
        }
    }
}
