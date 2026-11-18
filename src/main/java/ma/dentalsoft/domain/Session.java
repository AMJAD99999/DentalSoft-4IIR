package ma.dentalsoft.domain;

import java.util.Set;

/** Session ouverte apres authentification. */
public record Session(Utilisateur utilisateur, Set<Role> roles) {
    public Session {
        roles = Set.copyOf(roles);
    }
}
