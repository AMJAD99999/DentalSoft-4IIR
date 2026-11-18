package ma.dentalsoft.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Charge la configuration de l'application.
 *
 * <p>Ordre de priorite (du plus faible au plus eleve) :</p>
 * <ol>
 *   <li>{@code application.properties} (versionne, valeurs par defaut) ;</li>
 *   <li>{@code application-local.properties} present dans le classpath ;</li>
 *   <li>{@code application-local.properties} present dans le dossier courant.</li>
 * </ol>
 *
 * <p>Le fichier local ne doit jamais etre versionne : il peut contenir le
 * mot de passe MySQL de chaque etudiant.</p>
 */
public final class AppConfig {

    public static final String BASE_FILE = "application.properties";
    public static final String LOCAL_FILE = "application-local.properties";

    private AppConfig() {
    }

    public static Properties load() {
        Properties properties = new Properties();
        loadFromClasspath(properties, BASE_FILE, false);
        loadFromClasspath(properties, LOCAL_FILE, true);
        loadFromWorkingDirectory(properties);
        return properties;
    }

    private static void loadFromClasspath(Properties properties, String fileName, boolean optional) {
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                if (optional) {
                    return;
                }
                throw new IllegalStateException(
                        "Fichier " + fileName + " introuvable dans src/main/resources.");
            }
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de " + fileName + " impossible.", e);
        }
    }

    private static void loadFromWorkingDirectory(Properties properties) {
        Path localFile = Path.of(LOCAL_FILE);
        if (!Files.exists(localFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(localFile, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Lecture de " + localFile.toAbsolutePath() + " impossible.", e);
        }
    }
}
