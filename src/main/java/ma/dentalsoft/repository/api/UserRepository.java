package ma.dentalsoft.repository.api;

import java.util.List;
import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Utilisateur;

/** Acces aux comptes utilisateurs (BF-04 a BF-06). */
public interface UserRepository {

    Utilisateur findByLogin(String login);

    Utilisateur findById(Long id);

    List<Utilisateur> findAll();

    /** Vrai si un compte existe deja avec ce login, sans distinction de casse. */
    boolean existsByLogin(String login);

    /** Insere un compte et retourne l'instance avec son identifiant genere. */
    Utilisateur create(Utilisateur user);

    /** Met a jour les champs du compte (sans changer son login ni ses roles). */
    boolean update(Utilisateur user);

    boolean setActif(Long id, boolean actif);

    /** Remplace l'ensemble des roles du compte. */
    boolean setRoles(Long id, Set<Role> roles);

    /** Enregistre un nouveau hash de mot de passe (jamais le mot de passe en clair). */
    boolean updatePassword(Long id, String passwordHash);
}
