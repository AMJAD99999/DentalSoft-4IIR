package ma.dentalsoft.repository.memoryDataBase;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.shared.PasswordHasher;

/**
 * Comptes fictifs pour la demonstration (BNF-02 : aucune donnee reelle).
 *
 * <p>A remplacer par un DAO SQL en S1 : la table utilisateur et le referentiel
 * role sont decrits dans le dossier de specification.</p>
 */
public class UserRepoImpl implements UserRepository {

    private final Map<String, Utilisateur> users = new LinkedHashMap<>();

    public UserRepoImpl() {
        add(1L, "admin", "Admin", "Principal", "admin123", Set.of(Role.ADMINISTRATEUR));
        add(2L, "secretaire", "Secretaire", "Demo", "sec123", Set.of(Role.SECRETAIRE));
        // RG-02 : le medecin herite des droits administratifs/securitaires de la secretaire.
        add(3L, "medecin", "Medecin", "Demo", "med123",
                Set.of(Role.MEDECIN, Role.SECRETAIRE));
    }

    private void add(Long id, String login, String nom, String prenom,
                     String plainPassword, Set<Role> roles) {
        Utilisateur user = new Utilisateur(
                id,
                login,
                nom,
                prenom,
                PasswordHasher.hash(plainPassword.toCharArray()),
                roles,
                true);
        users.put(login.toLowerCase(Locale.ROOT), user);
    }

    @Override
    public Utilisateur findByLogin(String login) {
        if (login == null) {
            return null;
        }
        return users.get(login.trim().toLowerCase(Locale.ROOT));
    }
}
