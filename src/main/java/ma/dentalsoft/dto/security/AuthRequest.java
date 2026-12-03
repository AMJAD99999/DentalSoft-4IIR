package ma.dentalsoft.dto.security;

/** Donnees saisies dans le formulaire de connexion (cas d'utilisation Authentification). */
public record AuthRequest(String login, String password) {
}
