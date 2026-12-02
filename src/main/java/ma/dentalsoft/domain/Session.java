package ma.dentalsoft.domain;

import java.util.LinkedHashSet;
import java.util.Set;

/** Session ouverte apres authentification. */
public record Session(Utilisateur utilisateur, Set<Role> roles) {
    public Session {
        Set<Role> effectifs = new LinkedHashSet<>(roles);
        // RG-02 : le medecin herite des droits de la secretaire.
        // La regle est calculee ici, une seule fois, et non dupliquee dans les donnees.
        if (effectifs.contains(Role.MEDECIN)) {
            effectifs.add(Role.SECRETAIRE);
        }
        roles = Set.copyOf(effectifs);
    }
}
