package ma.dentalsoft.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import ma.dentalsoft.dto.security.AuthRequest;
import ma.dentalsoft.service.api.LoginFormValidator;
import org.springframework.stereotype.Component;

/**
 * Validation du formulaire de connexion.
 *
 * <p>La connexion reste volontairement permissive sur la complexite : les
 * comptes de demonstration du professeur ({@code admin123}, etc.) doivent
 * pouvoir se connecter. La complexite est exigee au changement de mot de
 * passe, pas a la saisie du mot de passe existant.</p>
 */
@Component
public class LoginFormValidatorImpl implements LoginFormValidator {

    private static final int LOGIN_MIN = 3;
    private static final int LOGIN_MAX = 60;
    private static final int PASSWORD_MIN = 4;
    private static final int PASSWORD_MAX = 128;

    @Override
    public Map<String, String> validate(AuthRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (request == null) {
            errors.put("_global", "Formulaire de connexion invalide.");
            return errors;
        }

        String login = request.login() == null ? null : request.login().trim();
        String password = request.password();

        if (login == null || login.isEmpty()) {
            errors.put("login", "L'identifiant est obligatoire.");
        } else if (login.length() < LOGIN_MIN) {
            errors.put("login", "L'identifiant doit contenir au moins " + LOGIN_MIN + " caracteres.");
        } else if (login.length() > LOGIN_MAX) {
            errors.put("login", "L'identifiant ne doit pas depasser " + LOGIN_MAX + " caracteres.");
        } else if (login.chars().anyMatch(Character::isISOControl)
                || login.chars().anyMatch(Character::isWhitespace)) {
            errors.put("login", "L'identifiant ne doit pas contenir d'espaces.");
        } else if (!login.matches("[A-Za-z0-9._@-]+")) {
            errors.put("login", "L'identifiant contient des caracteres invalides.");
        }

        if (password == null || password.isBlank()) {
            errors.put("password", "Le mot de passe est obligatoire.");
        } else if (password.length() < PASSWORD_MIN) {
            errors.put("password", "Le mot de passe doit contenir au moins " + PASSWORD_MIN + " caracteres.");
        } else if (password.length() > PASSWORD_MAX) {
            errors.put("password", "Le mot de passe est trop long (maximum " + PASSWORD_MAX + ").");
        } else if (password.chars().anyMatch(Character::isISOControl)) {
            errors.put("password", "Le mot de passe contient des caracteres invalides.");
        }

        if (login != null && password != null && !login.isEmpty()
                && !password.isBlank() && login.equals(password)) {
            errors.put("_global", "L'identifiant et le mot de passe doivent etre differents.");
        }
        return errors;
    }
}
