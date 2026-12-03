package ma.dentalsoft.service.impl;

import ma.dentalsoft.domain.Session;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.shared.PasswordHasher;
import org.springframework.stereotype.Service;

/** Verification du compte et gestion de la session courante. */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private volatile Session currentSession;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Session login(String login, String password) {
        if (login == null || login.isBlank() || password == null) {
            throw new IllegalArgumentException("Identifiant ou mot de passe incorrect.");
        }
        Utilisateur user = userRepository.findByLogin(login);
        if (user == null || !user.isActif()
                || !PasswordHasher.verify(password.toCharArray(), user.getPasswordHash())) {
            // Message generique : on ne revele pas lequel des deux est en cause (BNF-01).
            throw new IllegalArgumentException("Identifiant ou mot de passe incorrect.");
        }
        currentSession = new Session(user, user.getRoles());
        return currentSession;
    }

    @Override
    public void logout() {
        currentSession = null;
    }

    @Override
    public Session currentSession() {
        return currentSession;
    }
}
