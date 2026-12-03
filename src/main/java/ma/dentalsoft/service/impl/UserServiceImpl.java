package ma.dentalsoft.service.impl;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.shared.PasswordHasher;
import org.springframework.stereotype.Service;

/**
 * Regles metier des comptes : unicite du login, activation, dernier administrateur
 * et attribution des roles. Les droits sont controlés par AuthorizationService,
 * jamais par la vue Swing.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuthorizationService authorization;

    public UserServiceImpl(UserRepository userRepository, AuthorizationService authorization) {
        this.userRepository = userRepository;
        this.authorization = authorization;
    }

    @Override
    public Utilisateur creerCompte(String login, String nom, String prenom,
                                   String password, Set<Role> roles) {
        authorization.requireAnyRole(Role.ADMINISTRATEUR);

        String key = normalize(login);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }
        if (userRepository.existsByLogin(key)) {
            throw new IllegalArgumentException("Ce login est deja utilise.");
        }
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom sont obligatoires.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Au moins un role est obligatoire.");
        }

        Utilisateur account = new Utilisateur(
                null,
                key,
                nom.trim(),
                prenom.trim(),
                PasswordHasher.hash(password.toCharArray()),
                Set.copyOf(roles),
                true);
        return userRepository.create(account);
    }

    @Override
    public boolean desactiverCompte(Long id) {
        authorization.requireAnyRole(Role.ADMINISTRATEUR);
        Utilisateur target = requireFound(id);

        if (target.isActif() && target.getRoles().contains(Role.ADMINISTRATEUR)
                && countActiveAdmins() <= 1) {
            throw new IllegalStateException(
                    "Le dernier administrateur ne peut pas etre desactive.");
        }
        return userRepository.setActif(id, false);
    }

    @Override
    public boolean activerCompte(Long id) {
        authorization.requireAnyRole(Role.ADMINISTRATEUR);
        requireFound(id);
        return userRepository.setActif(id, true);
    }

    @Override
    public boolean attribuerRoles(Long id, Set<Role> roles) {
        authorization.requireAnyRole(Role.ADMINISTRATEUR);
        Utilisateur target = requireFound(id);

        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Au moins un role est obligatoire.");
        }
        if (target.isActif()
                && target.getRoles().contains(Role.ADMINISTRATEUR)
                && !roles.contains(Role.ADMINISTRATEUR)
                && countActiveAdmins() <= 1) {
            throw new IllegalStateException(
                    "Le dernier administrateur doit conserver le role administrateur.");
        }
        return userRepository.setRoles(id, Set.copyOf(roles));
    }

    @Override
    public List<Utilisateur> listerComptes() {
        authorization.requireAnyRole(Role.ADMINISTRATEUR);
        return userRepository.findAll();
    }

    @Override
    public Utilisateur modifierProfil(Long id, String nom, String prenom) {
        Session session = authorization.requireSession();
        if (!session.utilisateur().getId().equals(id)) {
            authorization.requireAnyRole(Role.ADMINISTRATEUR);
        }
        Utilisateur target = requireFound(id);

        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom sont obligatoires.");
        }
        Utilisateur updated = new Utilisateur(
                target.getId(),
                target.getLogin(),
                nom.trim(),
                prenom.trim(),
                target.getPasswordHash(),
                target.getRoles(),
                target.isActif());
        if (!userRepository.update(updated)) {
            throw new IllegalStateException("La modification du profil a echoue.");
        }
        return updated;
    }

    private Utilisateur requireFound(Long id) {
        Utilisateur target = userRepository.findById(id);
        if (target == null) {
            throw new IllegalArgumentException("Compte introuvable.");
        }
        return target;
    }

    private long countActiveAdmins() {
        return userRepository.findAll().stream()
                .filter(Utilisateur::isActif)
                .filter(user -> user.getRoles().contains(Role.ADMINISTRATEUR))
                .count();
    }

    private static String normalize(String login) {
        return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }
}
