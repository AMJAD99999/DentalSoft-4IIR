package ma.dentalsoft.domain;

import java.util.LinkedHashSet;
import java.util.Set;

/** Roles applicatifs de DentalSoft (RG-02 : Medecin herite des droits Secretaire). */
public enum Role {
    ADMINISTRATEUR,
    SECRETAIRE,
    MEDECIN;

    /**
     * Privileges portes par le role. Ils sont derives du role et ne sont pas
     * stockes en base : une seule source de verite, comme pour RG-02.
     */
    public Set<String> privileges() {
        return switch (this) {
            case ADMINISTRATEUR -> Set.of(
                    "GERER_COMPTES",
                    "CONSULTER_PATIENTS",
                    "GERER_PATIENTS",
                    "CONSULTER_DOSSIER",
                    "CONSULTER_AGENDA",
                    "CONSULTER_FACTURES");
            case SECRETAIRE -> Set.of(
                    "CONSULTER_PATIENTS",
                    "GERER_PATIENTS",
                    "GERER_AGENDA",
                    "CONSULTER_FACTURES");
            case MEDECIN -> Set.of(
                    "CONSULTER_PATIENTS",
                    "GERER_PATIENTS",
                    "CONSULTER_AGENDA",
                    "GERER_DOSSIER",
                    "CONSULTER_FACTURES");
        };
    }

    /** Union des privileges de tous les roles effectifs. */
    public static Set<String> privilegesOf(Set<Role> roles) {
        Set<String> result = new LinkedHashSet<>();
        for (Role role : roles) {
            result.addAll(role.privileges());
        }
        return Set.copyOf(result);
    }
}
