package ma.dentalsoft.domain;

import java.util.LinkedHashSet;
import java.util.Set;

/** Compte de connexion d'un acteur du cabinet (donnees fictives dans cette version socle). */
public class Utilisateur {

    private final Long id;
    private final String login;
    private final String nom;
    private final String prenom;
    private final String passwordHash;
    private final Set<Role> roles;
    private final boolean actif;

    public Utilisateur(Long id, String login, String nom, String prenom,
                       String passwordHash, Set<Role> roles, boolean actif) {
        this.id = id;
        this.login = login;
        this.nom = nom;
        this.prenom = prenom;
        this.passwordHash = passwordHash;
        this.roles = new LinkedHashSet<>(roles);
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(roles);
    }

    public boolean isActif() {
        return actif;
    }
}
