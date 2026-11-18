package ma.dentalsoft.service.api;

import ma.dentalsoft.domain.Session;

/** Authentification et session courante (BF-01, BF-02). */
public interface AuthService {

    Session login(String login, String password);

    void logout();

    Session currentSession();
}
