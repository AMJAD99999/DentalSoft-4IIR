package ma.dentalsoft;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ma.dentalsoft.domain.Role;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.repository.memoryDataBase.UserRepoImpl;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.impl.AuthServiceImpl;
import ma.dentalsoft.service.impl.AuthorizationServiceImpl;
import org.junit.Before;
import org.junit.Test;

/** Tests de BNF-01, RG-02 et RG-03 : le controle des droits est centralise. */
public class AuthorizationServiceTest {

    private AuthService auth;
    private AuthorizationService authorization;

    @Before
    public void setUp() {
        UserRepository users = new UserRepoImpl();
        auth = new AuthServiceImpl(users);
        authorization = new AuthorizationServiceImpl(auth);
    }

    @Test
    public void noSessionIsRejected() {
        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                authorization::requireSession);

        assertTrue(error.getMessage().contains("Session expiree"));
    }

    @Test
    public void secretaireCannotAccessClinicalAction() {
        auth.login("secretaire", "sec123");

        assertThrows(
                SecurityException.class,
                () -> authorization.requireAnyRole(Role.MEDECIN));
    }

    @Test
    public void medecinInheritsSecretaireRights_RG02() {
        // Les donnees fictives ne donnent que MEDECIN : la règle doit venir du domaine.
        auth.login("medecin", "med123");

        assertTrue(authorization.hasRole(Role.MEDECIN));
        assertTrue(authorization.hasRole(Role.SECRETAIRE));
        authorization.requireAnyRole(Role.SECRETAIRE);
    }

    @Test
    public void adminCannotBeTreatedAsMedecin() {
        auth.login("admin", "admin123");

        assertThrows(
                SecurityException.class,
                () -> authorization.requireAnyRole(Role.MEDECIN));
    }
}
