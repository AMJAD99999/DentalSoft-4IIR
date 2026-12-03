package ma.dentalsoft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Locale;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.dto.security.AuthRequest;
import ma.dentalsoft.dto.security.AuthResult;
import ma.dentalsoft.dto.security.PasswordChangeRequest;
import ma.dentalsoft.dto.security.UserProfileDto;
import ma.dentalsoft.dto.security.UserProfileUpdateRequest;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.repository.memoryDataBase.UserRepoImpl;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.impl.AuthServiceImpl;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests des cas d'utilisation Authentification : connexion, erreurs par champ,
 * profil, privileges et changement de mot de passe.
 */
public class AuthUseCaseTest {

    private UserRepository users;
    private AuthService auth;

    @Before
    public void setUp() {
        users = new UserRepoImpl();
        auth = new AuthServiceImpl(users);
    }

    @Test
    public void authentificationReussieRetourneUnPrincipalSansMotDePasse() {
        AuthResult result = auth.authenticate(new AuthRequest("medecin", "med123"));

        assertTrue(result.success());
        assertNotNull(result.principal());
        assertEquals("medecin", result.principal().login());
        assertTrue(result.principal().roles().contains(Role.MEDECIN));
        assertTrue(result.principal().roles().contains(Role.SECRETAIRE));
        assertTrue(result.principal().privileges().contains("CONSULTER_PATIENTS"));
        assertFalse(result.principal().toString().contains("med123"));
    }

    @Test
    public void erreursDeFormulaireIndexeesParChamp() {
        AuthResult result = auth.authenticate(new AuthRequest("a", ""));

        assertFalse(result.success());
        assertNull(result.principal());
        assertTrue(result.hasFieldErrors());
        assertTrue(result.fieldErrors().containsKey("login"));
        assertTrue(result.fieldErrors().containsKey("password"));
        assertNull(auth.currentSession());
    }

    @Test
    public void mauvaisIdentifiantsGardentLeMessageGenerique() {
        AuthResult result = auth.authenticate(new AuthRequest("inconnu", "motdepasse"));

        assertFalse(result.success());
        assertEquals(AuthServiceImpl.GENERIC_MESSAGE, result.message());
        assertTrue(result.fieldErrors().isEmpty());
    }

    @Test
    public void profilCourantContientLesRolesEtPrivileges() {
        auth.login("secretaire", "sec123");

        UserProfileDto profile = auth.getCurrentProfile();

        assertEquals("secretaire", profile.login());
        assertTrue(profile.roles().contains(Role.SECRETAIRE));
        assertTrue(profile.privileges().contains("GERER_PATIENTS"));
    }

    @Test
    public void modificationDuProfilMetAJourLaSessionCourante() {
        auth.login("secretaire", "sec123");

        UserProfileDto updated = auth.updateCurrentProfile(
                new UserProfileUpdateRequest("NouveauNom", "NouveauPrenom"));

        assertEquals("NouveauNom", updated.nom());
        assertEquals("NouveauNom", auth.currentSession().utilisateur().getNom());
    }

    @Test
    public void changementDeMotDePassePuisReconnexion() {
        auth.login("admin", "admin123");

        auth.changePassword(new PasswordChangeRequest("admin123", "Nouveau123", "Nouveau123"));
        auth.logout();

        Session session = auth.login("admin", "Nouveau123");
        assertNotNull(session);
        assertEquals("admin", session.utilisateur().getLogin());
    }

    @Test
    public void ancienMotDePasseIncorrectEstRefuse() {
        auth.login("admin", "admin123");

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> auth.changePassword(
                        new PasswordChangeRequest("faux", "Nouveau123", "Nouveau123")));

        assertEquals("L'ancien mot de passe est incorrect.", error.getMessage());
    }

    @Test
    public void confirmationDifferenteEstRefusee() {
        auth.login("admin", "admin123");

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> auth.changePassword(
                        new PasswordChangeRequest("admin123", "Nouveau123", "Autre123")));

        assertTrue(error.getMessage().contains("confirmation"));
    }

    @Test
    public void nouveauMotDePasseTropFaibleEstRefuse() {
        auth.login("admin", "admin123");

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> auth.changePassword(
                        new PasswordChangeRequest("admin123", "abc", "abc")));

        assertTrue(error.getMessage().contains("8 caracteres"));
    }

    @Test
    public void changementDeMotDePasseSansSessionEstRefuse() {
        assertThrows(IllegalStateException.class,
                () -> auth.changePassword(
                        new PasswordChangeRequest("admin123", "Nouveau123", "Nouveau123")));
    }

    @Test
    public void leHashStockeChangeApresLeChangement() {
        String before = users.findByLogin("admin").getPasswordHash();
        auth.login("admin", "admin123");

        auth.changePassword(new PasswordChangeRequest("admin123", "Nouveau123", "Nouveau123"));

        String after = users.findByLogin("admin").getPasswordHash();
        assertFalse(before.equals(after));
        assertTrue(after.toLowerCase(Locale.ROOT).startsWith("pbkdf2$"));
    }
}
