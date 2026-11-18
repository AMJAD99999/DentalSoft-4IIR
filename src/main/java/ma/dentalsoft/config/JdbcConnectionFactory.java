package ma.dentalsoft.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fabrique unique de connexion JDBC (responsabilite Factory). */
public final class JdbcConnectionFactory {
    private JdbcConnectionFactory() { }

    public static Connection createConnection(Properties properties) {
        String driver = required(properties, "dataSource.driver");
        String url = required(properties, "dataSource.url");
        String user = required(properties, "dataSource.user");
        String password = properties.getProperty("dataSource.pass", "");

        try {
            Class.forName(driver);
            Connection connection = DriverManager.getConnection(url, user, password);
            System.out.println("[OK] Connexion MySQL etablie : " + url);
            return connection;
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote JDBC introuvable : " + driver
                    + ". Verifiez la dependance MySQL dans pom.xml.", e);
        } catch (SQLException e) {
            throw new IllegalStateException("Connexion MySQL impossible. Verifiez que MySQL est demarre, "
                    + "que la base dentalSoftBD existe et que user/password sont corrects. Detail : "
                    + e.getMessage(), e);
        }
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Propriete obligatoire absente : " + key);
        }
        return value.trim();
    }
}
