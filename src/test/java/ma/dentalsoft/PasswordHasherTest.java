package ma.dentalsoft;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ma.dentalsoft.shared.PasswordHasher;
import org.junit.Test;

/** Verification du hachage PBKDF2 (BNF-02). */
public class PasswordHasherTest {

    @Test
    public void validPasswordIsAccepted() {
        String hash = PasswordHasher.hash("admin123".toCharArray());
        assertTrue(PasswordHasher.verify("admin123".toCharArray(), hash));
    }

    @Test
    public void wrongPasswordAndMalformedHashAreRejected() {
        String hash = PasswordHasher.hash("admin123".toCharArray());
        assertFalse(PasswordHasher.verify("wrong".toCharArray(), hash));
        assertFalse(PasswordHasher.verify("admin123".toCharArray(), "not-a-hash"));
    }
}
