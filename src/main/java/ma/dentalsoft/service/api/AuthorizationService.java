package ma.dentalsoft.service.api;

import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;

/**
 * Controle centralise des droits applicatifs (BNF-01, RG-02, RG-03).
 *
 * <p>Aucun service metier ne doit tester directement les roles : il delegue
 * a ce contrat. La vue Swing ne fait que masquer des boutons, elle ne
 * constitue jamais une protection.</p>
 */
public interface AuthorizationService {

    /** Retourne la session courante ou leve une exception si elle est absente. */
    Session requireSession();

    /** Vrai si la session courante possede le role (RG-02 deja applique). */
    boolean hasRole(Role role);

    /** Leve une SecurityException si aucun des roles attendus n'est present. */
    void requireAnyRole(Role... roles);
}
