package ma.dentalsoft.dto.security;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resultat d'une tentative d'authentification.
 *
 * <p>Le DTO separe les erreurs de formulaire (indexees par champ) du message
 * metier generique. La vue peut ainsi afficher chaque erreur sous son champ
 * sans connaitre la base ni le hachage.</p>
 */
public record AuthResult(boolean success, String message, UserPrincipal principal,
                         Map<String, String> fieldErrors) {

    public AuthResult {
        fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(new LinkedHashMap<>(fieldErrors));
    }

    public static AuthResult success(UserPrincipal principal) {
        return new AuthResult(true, "OK", principal, Map.of());
    }

    public static AuthResult failure(String message) {
        return new AuthResult(false, message, null, Map.of());
    }

    public static AuthResult failure(String message, Map<String, String> fieldErrors) {
        return new AuthResult(false, message, null, fieldErrors);
    }

    public boolean hasFieldErrors() {
        return !fieldErrors.isEmpty();
    }
}
