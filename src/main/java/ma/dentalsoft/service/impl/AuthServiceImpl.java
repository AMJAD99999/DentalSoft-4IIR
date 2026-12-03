package ma.dentalsoft.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.dto.security.AuthRequest;
import ma.dentalsoft.dto.security.AuthResult;
import ma.dentalsoft.dto.security.PasswordChangeRequest;
import ma.dentalsoft.dto.security.UserPrincipal;
import ma.dentalsoft.dto.security.UserProfileDto;
import ma.dentalsoft.dto.security.UserProfileUpdateRequest;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.LoginFormValidator;
import ma.dentalsoft.service.api.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Verification du compte, gestion de la session et changement de mot de passe.
 *
 * <p>Le message d'erreur de connexion reste generique : il ne revele jamais
 * si le login existe (BNF-01). Les erreurs de format sont, elles, indexees
 * par champ pour l'affichage dans le formulaire.</p>
 */
@Service
public class AuthServiceImpl implements AuthService {

    public static final String GENERIC_MESSAGE = "Identifiant ou mot de passe incorrect.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginFormValidator validator;
    private volatile Session currentSession;

    public AuthServiceImpl(UserRepository userRepository) {
        this(userRepository, new Pbkdf2PasswordEncoder(), new LoginFormValidatorImpl());
    }

    @Autowired
    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           LoginFormValidator validator) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @Override
    public Session login(String login, String password) {
        AuthResult result = authenticate(new AuthRequest(login, password));
        if (!result.success()) {
            if (result.hasFieldErrors()) {
                throw new IllegalArgumentException(result.fieldErrors().values().iterator().next());
            }
            throw new IllegalArgumentException(result.message());
        }
        return currentSession;
    }

    @Override
    public AuthResult authenticate(AuthRequest request) {
        Map<String, String> errors = validator.validate(request);
        if (!errors.isEmpty()) {
            return AuthResult.failure("Formulaire invalide.", errors);
        }

        Utilisateur user = userRepository.findByLogin(request.login());
        if (user == null || !user.isActif()
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            // Message generique : on ne revele pas lequel des deux est en cause (BNF-01).
            return AuthResult.failure(GENERIC_MESSAGE);
        }

        Session session = new Session(user, user.getRoles(), LocalDateTime.now());
        currentSession = session;
        return AuthResult.success(toPrincipal(session));
    }

    @Override
    public void logout() {
        currentSession = null;
    }

    @Override
    public Session currentSession() {
        return currentSession;
    }

    @Override
    public UserPrincipal getCurrentPrincipal() {
        Session session = currentSession;
        return session == null ? null : toPrincipal(session);
    }

    @Override
    public UserProfileDto getCurrentProfile() {
        Session session = requireSession();
        Utilisateur user = userRepository.findById(session.utilisateur().getId());
        if (user == null) {
            throw new IllegalStateException("Utilisateur connecte introuvable.");
        }
        return toProfile(session, user);
    }

    @Override
    public UserProfileDto updateCurrentProfile(UserProfileUpdateRequest request) {
        Session session = requireSession();
        if (request == null || request.nom() == null || request.nom().isBlank()
                || request.prenom() == null || request.prenom().isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom sont obligatoires.");
        }

        Utilisateur existing = userRepository.findById(session.utilisateur().getId());
        if (existing == null) {
            throw new IllegalStateException("Utilisateur connecte introuvable.");
        }
        Utilisateur updated = new Utilisateur(
                existing.getId(),
                existing.getLogin(),
                request.nom().trim(),
                request.prenom().trim(),
                existing.getPasswordHash(),
                existing.getRoles(),
                existing.isActif());
        if (!userRepository.update(updated)) {
            throw new IllegalStateException("La modification du profil a echoue.");
        }
        Session refreshed = new Session(updated, updated.getRoles(), session.debut());
        currentSession = refreshed;
        return toProfile(refreshed, updated);
    }

    @Override
    public void changePassword(PasswordChangeRequest request) {
        Session session = requireSession();
        if (request == null) {
            throw new IllegalArgumentException("Les mots de passe sont obligatoires.");
        }

        Utilisateur user = userRepository.findById(session.utilisateur().getId());
        if (user == null) {
            throw new IllegalStateException("Utilisateur connecte introuvable.");
        }
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect.");
        }
        if (request.newPassword() == null || request.newPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Le nouveau mot de passe doit contenir au moins 8 caracteres.");
        }
        if (!request.newPassword().equals(request.newPasswordConfirmation())) {
            throw new IllegalArgumentException(
                    "La confirmation du nouveau mot de passe est differente.");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Le nouveau mot de passe doit etre different de l'ancien.");
        }
        if (!hasUpper(request.newPassword()) || !hasLower(request.newPassword())
                || !request.newPassword().chars().anyMatch(Character::isDigit)) {
            throw new IllegalArgumentException(
                    "Le nouveau mot de passe doit contenir une majuscule, une minuscule et un chiffre.");
        }

        String hash = passwordEncoder.encode(request.newPassword());
        if (!userRepository.updatePassword(user.getId(), hash)) {
            throw new IllegalStateException("Le mot de passe n'a pas ete modifie.");
        }
    }

    private Session requireSession() {
        Session session = currentSession;
        if (session == null) {
            throw new IllegalStateException("Aucune session active.");
        }
        return session;
    }

    private UserPrincipal toPrincipal(Session session) {
        Utilisateur user = session.utilisateur();
        return new UserPrincipal(
                user.getId(),
                user.getLogin(),
                user.getNom(),
                user.getPrenom(),
                session.roles(),
                session.privileges(),
                session.debut());
    }

    private UserProfileDto toProfile(Session session, Utilisateur user) {
        List<String> privileges = session.privileges();
        return new UserProfileDto(
                user.getId(),
                user.getLogin(),
                user.getNom(),
                user.getPrenom(),
                session.roles(),
                privileges,
                session.debut());
    }

    private static boolean hasUpper(String value) {
        return value.chars().anyMatch(Character::isUpperCase);
    }

    private static boolean hasLower(String value) {
        return value.chars().anyMatch(Character::isLowerCase);
    }
}
