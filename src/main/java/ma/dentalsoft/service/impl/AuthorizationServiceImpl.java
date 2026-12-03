package ma.dentalsoft.service.impl;

import java.util.Arrays;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import org.springframework.stereotype.Service;

/** Implementation du controle des droits, appuyee sur la session d'authentification. */
@Service
public class AuthorizationServiceImpl implements AuthorizationService {

    private final AuthService authService;

    public AuthorizationServiceImpl(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public Session requireSession() {
        Session session = authService.currentSession();
        if (session == null) {
            throw new IllegalStateException("Session expiree. Veuillez vous reconnecter.");
        }
        return session;
    }

    @Override
    public boolean hasRole(Role role) {
        Session session = authService.currentSession();
        return session != null && session.roles().contains(role);
    }

    @Override
    public void requireAnyRole(Role... roles) {
        Session session = requireSession();
        if (Arrays.stream(roles).noneMatch(session.roles()::contains)) {
            throw new SecurityException("Acces refuse : droits insuffisants.");
        }
    }
}
