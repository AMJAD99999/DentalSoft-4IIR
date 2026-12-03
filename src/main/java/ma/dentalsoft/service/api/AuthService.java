package ma.dentalsoft.service.api;

import ma.dentalsoft.domain.Session;
import ma.dentalsoft.dto.security.AuthRequest;
import ma.dentalsoft.dto.security.AuthResult;
import ma.dentalsoft.dto.security.PasswordChangeRequest;
import ma.dentalsoft.dto.security.UserPrincipal;
import ma.dentalsoft.dto.security.UserProfileDto;
import ma.dentalsoft.dto.security.UserProfileUpdateRequest;

/**
 * Authentification et session courante (BF-01, BF-02, BF-03).
 *
 * <p>Le contrat expose les cas d'utilisation du module Authentification :
 * connexion, deconnexion, profil, changement de mot de passe et chargement
 * des roles/privileges.</p>
 */
public interface AuthService {

    /** Connexion historique : leve une exception avec le message generique en cas d'echec. */
    Session login(String login, String password);

    /** Connexion detaillee : erreurs par champ et message metier dans un DTO. */
    AuthResult authenticate(AuthRequest request);

    void logout();

    Session currentSession();

    /** Utilisateur connecte sans mot de passe, ou {@code null} hors session. */
    UserPrincipal getCurrentPrincipal();

    /** Profil complet de l'utilisateur connecte. */
    UserProfileDto getCurrentProfile();

    /** Met a jour le nom et le prenom du compte connecte. */
    UserProfileDto updateCurrentProfile(UserProfileUpdateRequest request);

    /** Verifie l'ancien mot de passe puis enregistre le nouveau hash. */
    void changePassword(PasswordChangeRequest request);
}
