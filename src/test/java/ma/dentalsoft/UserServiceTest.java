package ma.dentalsoft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.repository.memoryDataBase.UserRepoImpl;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.service.impl.AuthServiceImpl;
import ma.dentalsoft.service.impl.AuthorizationServiceImpl;
import ma.dentalsoft.service.impl.UserServiceImpl;
import ma.dentalsoft.shared.PasswordHasher;
import org.junit.Before;
import org.junit.Test;

/** Tests de BF-03 a BF-06, RG-02 et RG-03 : gestion des comptes et dernier administrateur. */
public class UserServiceTest {

    private UserRepository users;
    private AuthService auth;
    private AuthorizationService authorization;
    private UserService service;

    @Before
    public void setUp() {
        users = new UserRepoImpl();
        auth = new AuthServiceImpl(users);
        authorization = new AuthorizationServiceImpl(auth);
        service = new UserServiceImpl(users, authorization);
        auth.login("admin", "admin123");
    }

    @Test
    public void creerCompteRefuseUnDoublonQuelleQueSoitLaCasse() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.creerCompte("ADMIN", "Doublon", "Test", "pass123",
                        Set.of(Role.SECRETAIRE)));

        assertEquals("Ce login est deja utilise.", error.getMessage());
    }

    @Test
    public void creerCompteHacheLeMotDePasseEtStockeLesRoles() {
        Utilisateur created = service.creerCompte(
                "comptable", "Nouveau", "Compte", "pass123", Set.of(Role.SECRETAIRE));

        assertNotEquals("pass123", created.getPasswordHash());
        assertTrue(PasswordHasher.verify("pass123".toCharArray(), created.getPasswordHash()));
        assertTrue(created.getRoles().contains(Role.SECRETAIRE));
        assertTrue(users.existsByLogin("COMPTABLE"));
    }

    @Test
    public void dernierAdministrateurNePeutPasEtreDesactive() {
        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> service.desactiverCompte(1L));

        assertTrue(error.getMessage().contains("dernier administrateur"));
        assertTrue(users.findById(1L).isActif());
    }

    @Test
    public void dernierAdministrateurNePeutPasPerdreSonRole() {
        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> service.attribuerRoles(1L, Set.of(Role.SECRETAIRE)));

        assertTrue(error.getMessage().contains("dernier administrateur"));
        assertTrue(users.findById(1L).getRoles().contains(Role.ADMINISTRATEUR));
    }

    @Test
    public void desactiverUnCompteNonAdminEstAutorise() {
        Utilisateur created = service.creerCompte(
                "temporaire", "Temp", "Compte", "temp123", Set.of(Role.SECRETAIRE));

        assertTrue(service.desactiverCompte(created.getId()));
        assertFalse(users.findById(created.getId()).isActif());
    }

    @Test
    public void attributionDuRoleMedecinDeclencheRG02ALaConnexion() {
        Utilisateur created = service.creerCompte(
                "docteur", "Doc", "Test", "doc123", Set.of(Role.SECRETAIRE));
        service.attribuerRoles(created.getId(), Set.of(Role.MEDECIN));

        auth.logout();
        Session session = auth.login("docteur", "doc123");

        assertTrue(session.roles().contains(Role.MEDECIN));
        // RG-02 : le role SECRETAIRE n'a pas été stocke, il est calcule par Session.
        assertTrue(session.roles().contains(Role.SECRETAIRE));
    }

    @Test
    public void modifierLeProfilDUnAutreCompteEstRefuse() {
        Utilisateur admin = users.findByLogin("admin");
        auth.logout();
        auth.login("secretaire", "sec123");

        assertThrows(
                SecurityException.class,
                () -> service.modifierProfil(admin.getId(), "Admin", "Modifie"));
    }

    @Test
    public void modifierSonPropreProfilEstAutorise() {
        Utilisateur secretaire = users.findByLogin("secretaire");
        auth.logout();
        auth.login("secretaire", "sec123");

        Utilisateur updated = service.modifierProfil(
                secretaire.getId(), "Secretaire", "Modifie");

        assertEquals("Modifie", updated.getPrenom());
        assertEquals("Modifie", users.findById(secretaire.getId()).getPrenom());
        assertEquals(secretaire.getPasswordHash(), updated.getPasswordHash());
    }

    @Test
    public void listerLesComptesSansSessionEstRefuse() {
        auth.logout();

        assertThrows(IllegalStateException.class, service::listerComptes);
    }
}
