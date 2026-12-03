package ma.dentalsoft.dto.security;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import ma.dentalsoft.domain.Role;

/** Profil complet affichable de l'utilisateur connecte, sans mot de passe. */
public record UserProfileDto(Long id, String login, String nom, String prenom,
                             Set<Role> roles, List<String> privileges,
                             LocalDateTime sessionStartedAt) {

    public UserProfileDto {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
        privileges = privileges == null ? List.of() : List.copyOf(privileges);
    }
}
