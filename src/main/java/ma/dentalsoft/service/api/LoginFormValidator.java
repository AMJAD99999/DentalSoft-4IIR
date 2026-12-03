package ma.dentalsoft.service.api;

import java.util.Map;
import ma.dentalsoft.dto.security.AuthRequest;

/**
 * Valide le formulaire de connexion avant tout acces a la base
 * (cas d'utilisation « Valider la requete de connexion »).
 */
public interface LoginFormValidator {

    /**
     * @return erreurs indexees par nom de champ ({@code login}, {@code password},
     *         {@code _global}) ; map vide si le formulaire est valide.
     */
    Map<String, String> validate(AuthRequest request);
}
