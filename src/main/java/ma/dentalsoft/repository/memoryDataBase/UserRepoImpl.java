package ma.dentalsoft.repository.memoryDataBase;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
 * <p>Le stockage memoire applique les memes regles d'unicite que la table SQL :
 * un login ne peut pas etre utilise deux fois, quelle que soit la casse.</p>
 */
public class UserRepoImpl implements UserRepository {

    private final Map<Long, Utilisateur> byId = new LinkedHashMap<>();
    private final Map<String, Utilisateur> byLogin = new LinkedHashMap<>();
    private long sequence;

    public UserRepoImpl() {
        add(1L, "admin", "Admin", "Principal", "admin123", Set.of(Role.ADMINISTRATEUR));
        add(2L, "secretaire", "Secretaire", "Demo", "sec123", Set.of(Role.SECRETAIRE));
        // RG-02 n'est pas dupliquee ici : elle est calculee dans Session.
        add(3L, "medecin", "Medecin", "Demo", "med123", Set.of(Role.MEDECIN));
        sequence = 3L;
    }

    private void add(Long id, String login, String nom, String prenom,
                     String plainPassword, Set<Role> roles) {
        store(new Utilisateur(
                id,
                normalize(login),
                nom,
                prenom,
                PasswordHasher.hash(plainPassword.toCharArray()),
                roles,
                true));
    }

    private void store(Utilisateur user) {
        byId.put(user.getId(), user);
        byLogin.put(normalize(user.getLogin()), user);
    }

    private static String normalize(String login) {
        return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public Utilisateur findByLogin(String login) {
        String key = normalize(login);
        return key.isEmpty() ? null : byLogin.get(key);
    }

    @Override
    public Utilisateur findById(Long id) {
        return id == null ? null : byId.get(id);
    }

    @Override
    public List<Utilisateur> findAll() {
        return new ArrayList<>(byId.values());
    }

    @Override
    public boolean existsByLogin(String login) {
        return byLogin.containsKey(normalize(login));
    }

    @Override
    public Utilisateur create(Utilisateur user) {
        if (user == null) {
            throw new IllegalArgumentException("Le compte a creer ne peut pas etre null.");
        }
        String key = normalize(user.getLogin());
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }
        if (byLogin.containsKey(key)) {
            throw new IllegalArgumentException("Ce login est deja utilise.");
        }
        Utilisateur saved = new Utilisateur(
                ++sequence,
                key,
                user.getNom(),
                user.getPrenom(),
                user.getPasswordHash(),
                user.getRoles(),
                user.isActif());
        store(saved);
        return saved;
    }

    @Override
    public boolean update(Utilisateur user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        Utilisateur existing = byId.get(user.getId());
        if (existing == null) {
            return false;
        }
        store(new Utilisateur(
                existing.getId(),
                existing.getLogin(),
                user.getNom(),
                user.getPrenom(),
                existing.getPasswordHash(),
                user.getRoles(),
                user.isActif()));
        return true;
    }

    @Override
    public boolean setActif(Long id, boolean actif) {
        Utilisateur existing = findById(id);
        if (existing == null) {
            return false;
        }
        store(new Utilisateur(
                existing.getId(),
                existing.getLogin(),
                existing.getNom(),
                existing.getPrenom(),
                existing.getPasswordHash(),
                existing.getRoles(),
                actif));
        return true;
    }

    @Override
    public boolean setRoles(Long id, Set<Role> roles) {
        Utilisateur existing = findById(id);
        if (existing == null) {
            return false;
        }
        store(new Utilisateur(
                existing.getId(),
                existing.getLogin(),
                existing.getNom(),
                existing.getPrenom(),
                existing.getPasswordHash(),
                Set.copyOf(roles),
                existing.isActif()));
        return true;
    }

    @Override
    public boolean updatePassword(Long id, String passwordHash) {
        Utilisateur existing = findById(id);
        if (existing == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        store(new Utilisateur(
                existing.getId(),
                existing.getLogin(),
                existing.getNom(),
                existing.getPrenom(),
                passwordHash,
                existing.getRoles(),
                existing.isActif()));
        return true;
    }
}
