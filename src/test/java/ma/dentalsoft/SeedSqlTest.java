package ma.dentalsoft;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import ma.dentalsoft.shared.PasswordHasher;
import org.junit.Test;

/** Verifie que les comptes fictifs du seed SQL sont reellement exploitables avec PBKDF2. */
public class SeedSqlTest {

    @Test
    public void lesHachagesDesComptesDeDemoSontValides() throws IOException {
        String sql;
        try (InputStream in = getClass().getResourceAsStream("/db/seed.sql")) {
            assertNotNull("seed.sql doit etre dans les ressources", in);
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        assertCompte(sql, "admin", "admin123");
        assertCompte(sql, "secretaire", "sec123");
        assertCompte(sql, "medecin", "med123");
    }

    private void assertCompte(String sql, String login, String password) {
        Matcher matcher = Pattern
                .compile("'" + login + "'[\\s\\S]*?'(PBKDF2\\$[^']+)'")
                .matcher(sql);
        assertTrue("Aucun hachage trouve pour " + login, matcher.find());
        assertTrue("Mot de passe invalide pour " + login,
                PasswordHasher.verify(password.toCharArray(), matcher.group(1)));
    }
}
