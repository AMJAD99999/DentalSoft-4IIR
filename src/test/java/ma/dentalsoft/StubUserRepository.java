package ma.dentalsoft;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;

/** Doublure de test : permet d'ajouter un compte inactif sans toucher au DAO applicatif. */
final class StubUserRepository implements UserRepository {

    private final Map<String, Utilisateur> users = new LinkedHashMap<>();

    void add(Utilisateur user) {
        users.put(user.getLogin().toLowerCase(Locale.ROOT), user);
    }

    @Override
    public Utilisateur findByLogin(String login) {
        if (login == null) {
            return null;
        }
        return users.get(login.trim().toLowerCase(Locale.ROOT));
    }
}
