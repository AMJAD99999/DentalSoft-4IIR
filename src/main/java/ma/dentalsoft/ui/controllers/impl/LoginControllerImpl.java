package ma.dentalsoft.ui.controllers.impl;

import ma.dentalsoft.domain.Session;
import ma.dentalsoft.dto.security.AuthRequest;
import ma.dentalsoft.dto.security.AuthResult;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.ui.controllers.api.LoginController;
import org.springframework.stereotype.Component;

/**
 * Implementation du controleur de connexion.
 *
 * <p>Aucune regle metier ici : le service valide le formulaire, verifie le
 * hash et ouvre la session. Le controleur se contente d' adapter les types
 * entre la vue Swing et le service.</p>
 */
@Component
public class LoginControllerImpl implements LoginController {

    private final AuthService authService;

    public LoginControllerImpl(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public AuthResult login(String login, String password) {
        return authService.authenticate(new AuthRequest(login, password));
    }

    @Override
    public Session currentSession() {
        return authService.currentSession();
    }

    @Override
    public void logout() {
        authService.logout();
    }
}
