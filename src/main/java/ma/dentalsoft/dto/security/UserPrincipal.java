package ma.dentalsoft.dto.security;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import ma.dentalsoft.domain.Role;

/**
 * Representation de l'utilisateur connecte, sans mot de passe ni hash.
 *
 * <p>Ce DTO est la seule information de session transmise a la vue et au
 * controleur ; il contient les roles effectifs (RG-02 deja appliquee) et les
 * privileges correspondants.</p>
 */
public record UserPrincipal(Long id, String login, String nom, String prenom,
                            Set<Role> roles, List<String> privileges,
                            LocalDateTime sessionStartedAt) {

    public UserPrincipal {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
        privileges = privileges == null ? List.of() : List.copyOf(privileges);
    }
}
