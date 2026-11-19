package ma.dentalsoft;

import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.memoryDataBase.UserRepoImpl;

/** Doublure de test : permet d'ajouter un compte inactif sans toucher au DAO applicatif. */
final class StubUserRepository extends UserRepoImpl {

    void add(Utilisateur user) {
        create(user);
    }
}
