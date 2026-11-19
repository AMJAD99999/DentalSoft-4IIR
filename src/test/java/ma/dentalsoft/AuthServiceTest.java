package ma.dentalsoft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.repository.memoryDataBase.UserRepoImpl;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.impl.AuthServiceImpl;
import ma.dentalsoft.shared.PasswordHasher;
import org.junit.Test;

/** Tests de BF-01, BF-02, BNF-01 et RG-03 (lot de comptes fictifs). */
public class AuthServiceTest {

    private static final String GENERIC_MESSAGE = "Identifiant ou mot de passe incorrect.";

    private AuthService newAuthService() {
        UserRepository users = new UserRepoImpl();
        return new AuthServiceImpl(users);
    }

    @Test
    public void validCredentialsOpenSession() {
        AuthService auth = newAuthService();

        Session session = auth.login("medecin", "med123");

        assertNotNull(session);
        assertEquals("medecin", session.utilisateur().getLogin());
        assertNotNull(auth.currentSession());
    }

    @Test
    public void wrongPasswordUsesGenericMessage() {
        AuthService auth = newAuthService();

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> auth.login("medecin", "mauvais"));

        assertEquals(GENERIC_MESSAGE, error.getMessage());
        assertNull(auth.currentSession());
    }

    @Test
    public void unknownLoginUsesSameMessage() {
        AuthService auth = newAuthService();

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> auth.login("inconnu", "nimportequoi"));

        assertEquals(GENERIC_MESSAGE, error.getMessage());
    }

    @Test
    public void inactiveUserIsRejected() {
        StubUserRepository users = new StubUserRepository();
        String hash = PasswordHasher.hash("test123".toCharArray());
        users.add(new Utilisateur(
                9L, "inactif", "Inactif", "Compte",
                hash, Set.of(Role.SECRETAIRE), false));
        AuthService auth = new AuthServiceImpl(users);

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> auth.login("inactif", "test123"));

        assertEquals(GENERIC_MESSAGE, error.getMessage());
        assertNull(auth.currentSession());
    }

    @Test
    public void logoutInvalidatesSession() {
        AuthService auth = newAuthService();
        auth.login("admin", "admin123");

        auth.logout();

        assertNull(auth.currentSession());
    }
}
