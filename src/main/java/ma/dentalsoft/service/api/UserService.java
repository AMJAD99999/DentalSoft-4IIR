package ma.dentalsoft.service.api;

import java.util.List;
import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Utilisateur;

/** Gestion des comptes et des profils (BF-03 a BF-06). */
public interface UserService {

    Utilisateur creerCompte(String login, String nom, String prenom,
                            String password, Set<Role> roles);

    boolean desactiverCompte(Long id);

    boolean activerCompte(Long id);

    boolean attribuerRoles(Long id, Set<Role> roles);

    List<Utilisateur> listerComptes();

    Utilisateur modifierProfil(Long id, String nom, String prenom);
}
