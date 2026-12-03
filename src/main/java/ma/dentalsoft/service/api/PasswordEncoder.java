package ma.dentalsoft.service.api;

/**
 * Contrat de hachage et de verification des mots de passe (BNF-02).
 *
 * <p>La vue et le controleur ne manipulent jamais le hash : ils passent par
 * les services. L'implementation reste interchangeable (PBKDF2 ici).</p>
 */
public interface PasswordEncoder {

    /** Produit une representation non reversible du mot de passe. */
    String encode(CharSequence rawPassword);

    /** Compare un mot de passe en clair avec le hash enregistre. */
    boolean matches(CharSequence rawPassword, String encodedPassword);
}
