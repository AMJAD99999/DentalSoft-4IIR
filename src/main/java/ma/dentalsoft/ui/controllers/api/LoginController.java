package ma.dentalsoft.ui.controllers.api;

import ma.dentalsoft.domain.Session;
import ma.dentalsoft.dto.security.AuthResult;

/**
 * Controleur du module Authentification.
 *
 * <p>Il recoit les actions de la vue, appelle le service et retourne un
 * resultat DTO. La vue ne connait ni le repository ni le hachage.</p>
 */
public interface LoginController {

    /** Tente une connexion et retourne soit un principal, soit des erreurs par champ. */
    AuthResult login(String login, String password);

    /** Session ouverte par la derniere connexion reussie. */
    Session currentSession();

    /** Termine la session courante. */
    void logout();
}
