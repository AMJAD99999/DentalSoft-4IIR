package ma.dentalsoft.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Charge la configuration de l'application.
 *
 * <p>Ordre de priorite (du plus faible au plus eleve) :</p>
 * <ol>
 *   <li>{@code application.properties} embarque dans le classpath ;</li>
 *   <li>{@code application.properties} place a cote du JAR (dossier courant) ;</li>
 *   <li>{@code application-local.properties} du classpath (developpement) ;</li>
 *   <li>{@code application-local.properties} du dossier courant ;</li>
 *   <li>fichier designe par {@code -Ddentalsoft.config=...}.</li>
 * </ol>
 *
 * <p>Le JAR reste ainsi configurable sans recompilation, comme demande dans
 * les consignes. Le fichier local ne doit jamais etre versionne.</p>
 */
public final class AppConfig {

    public static final String BASE_FILE = "application.properties";
    public static final String LOCAL_FILE = "application-local.properties";
    public static final String CONFIG_PROPERTY = "dentalsoft.config";

    private AppConfig() {
    }

    public static Properties load() {
        Properties properties = new Properties();
        loadFromClasspath(properties, BASE_FILE, false);
        loadFromFile(properties, Path.of(BASE_FILE), true);
        loadFromClasspath(properties, LOCAL_FILE, true);
        loadFromFile(properties, Path.of(LOCAL_FILE), true);

        String explicit = System.getProperty(CONFIG_PROPERTY);
        if (explicit != null && !explicit.isBlank()) {
            loadFromFile(properties, Path.of(explicit.trim()), false);
        }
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
                load(properties, reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de " + fileName + " impossible.", e);
        }
    }

    private static void loadFromFile(Properties properties, Path file, boolean optional) {
        if (!Files.exists(file)) {
            if (optional) {
                return;
            }
            throw new IllegalStateException("Fichier de configuration introuvable : "
                    + file.toAbsolutePath());
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            load(properties, reader);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de " + file.toAbsolutePath() + " impossible.", e);
        }
    }

    /** Charge le fichier en tolerant un BOM UTF-8 (frequent avec le Bloc-notes Windows). */
    private static void load(Properties properties, Reader reader) throws IOException {
        StringBuilder content = new StringBuilder();
        char[] buffer = new char[4096];
        int read;
        while ((read = reader.read(buffer)) >= 0) {
            content.append(buffer, 0, read);
        }
        String text = content.toString();
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
            text = text.substring(1);
        }
        properties.load(new StringReader(text));
    }
}
