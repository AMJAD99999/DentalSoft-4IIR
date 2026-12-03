package ma.dentalsoft.dto.security;

/** Donnees necessaires a un changement de mot de passe securise. */
public record PasswordChangeRequest(String oldPassword, String newPassword,
                                    String newPasswordConfirmation) {
}
