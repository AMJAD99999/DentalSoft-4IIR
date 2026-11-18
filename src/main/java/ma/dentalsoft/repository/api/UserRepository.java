package ma.dentalsoft.repository.api;

import ma.dentalsoft.domain.Utilisateur;

/** Acces aux comptes utilisateurs. */
public interface UserRepository {
    Utilisateur findByLogin(String login);
}
