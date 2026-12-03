package ma.dentalsoft.dto.security;

/** Informations personnelles modifiables par l'utilisateur connecte (BF-03). */
public record UserProfileUpdateRequest(String nom, String prenom) {
}
