package ma.dentalsoft.domain;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Session ouverte apres authentification. */
public record Session(Utilisateur utilisateur, Set<Role> roles, LocalDateTime debut) {
    public Session {
        Set<Role> effectifs = new LinkedHashSet<>(roles);
        // RG-02 : le medecin herite des droits de la secretaire.
        // La regle est calculee ici, une seule fois, et non dupliquee dans les donnees.
        if (effectifs.contains(Role.MEDECIN)) {
            effectifs.add(Role.SECRETAIRE);
        }
        roles = Set.copyOf(effectifs);
        debut = debut == null ? LocalDateTime.now() : debut;
    }

    /** Constructeur de compatibilite : horodate la session au moment de l'ouverture. */
    public Session(Utilisateur utilisateur, Set<Role> roles) {
        this(utilisateur, roles, LocalDateTime.now());
    }

    /** Privileges effectifs, union des roles (RG-02 deja appliquee). */
    public List<String> privileges() {
        return List.copyOf(Role.privilegesOf(roles));
    }
}
