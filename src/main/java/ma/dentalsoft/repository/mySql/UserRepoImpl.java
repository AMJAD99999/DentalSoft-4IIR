package ma.dentalsoft.repository.mySql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.repository.api.UserRepository;
import ma.dentalsoft.repository.jdbc.JdbcUtil;
import ma.dentalsoft.shared.RepositoryException;

/** Implementation JDBC/MySQL du repository des comptes (tables utilisateur / role / utilisateur_role). */
public class UserRepoImpl implements UserRepository {

    private static final String COLUMNS =
            "id_utilisateur, login, nom, prenom, password_hash, actif";

    private final Connection connection;

    public UserRepoImpl(Connection connection) {
        this.connection = connection;
    }

    private static String normalize(String login) {
        return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }

    private Set<Role> loadRoles(Long id) throws SQLException {
        String sql = "SELECT r.code FROM `role` r "
                + "JOIN utilisateur_role ur ON ur.id_role = r.id_role "
                + "WHERE ur.id_utilisateur = ? ORDER BY r.code";
        Set<Role> roles = new LinkedHashSet<>();
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, id);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                roles.add(Role.valueOf(resultSet.getString("code")));
            }
            return roles;
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    private Utilisateur toUser(ResultSet resultSet, Set<Role> roles) throws SQLException {
        return new Utilisateur(
                resultSet.getLong("id_utilisateur"),
                resultSet.getString("login"),
                resultSet.getString("nom"),
                resultSet.getString("prenom"),
                resultSet.getString("password_hash"),
                roles,
                resultSet.getBoolean("actif"));
    }

    @Override
    public Utilisateur findByLogin(String login) {
        String key = normalize(login);
        if (key.isEmpty()) {
            return null;
        }
        String sql = "SELECT " + COLUMNS + " FROM utilisateur WHERE login = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, key);
            resultSet = statement.executeQuery();
            if (!resultSet.next()) {
                return null;
            }
            return toUser(resultSet, loadRoles(resultSet.getLong("id_utilisateur")));
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la recherche du compte " + key, e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public Utilisateur findById(Long id) {
        if (id == null) {
            return null;
        }
        String sql = "SELECT " + COLUMNS + " FROM utilisateur WHERE id_utilisateur = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, id);
            resultSet = statement.executeQuery();
            if (!resultSet.next()) {
                return null;
            }
            return toUser(resultSet, loadRoles(id));
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la recherche du compte " + id, e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public List<Utilisateur> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM utilisateur ORDER BY id_utilisateur";
        List<Utilisateur> users = new ArrayList<>();
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                users.add(toUser(resultSet, loadRoles(resultSet.getLong("id_utilisateur"))));
            }
            return users;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la lecture des comptes", e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean existsByLogin(String login) {
        String key = normalize(login);
        if (key.isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) AS nb FROM utilisateur WHERE login = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, key);
            resultSet = statement.executeQuery();
            return resultSet.next() && resultSet.getInt("nb") > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant le controle du login", e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public Utilisateur create(Utilisateur user) {
        if (user == null) {
            throw new IllegalArgumentException("Le compte a creer ne peut pas etre null.");
        }
        String sql = "INSERT INTO utilisateur (login, nom, prenom, password_hash, actif) "
                + "VALUES (?, ?, ?, ?, ?)";
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, true,
                    normalize(user.getLogin()), user.getNom(), user.getPrenom(),
                    user.getPasswordHash(), user.isActif());
            if (statement.executeUpdate() == 0) {
                throw new RepositoryException("Aucun compte n'a ete ajoute.");
            }
            generatedKeys = statement.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new RepositoryException("MySQL n'a retourne aucun identifiant de compte.");
            }
            Long id = generatedKeys.getLong(1);
            setRoles(id, user.getRoles());
            return new Utilisateur(id, normalize(user.getLogin()), user.getNom(), user.getPrenom(),
                    user.getPasswordHash(), Set.copyOf(user.getRoles()), user.isActif());
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la creation du compte", e);
        } finally {
            JdbcUtil.closeResource(generatedKeys);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean update(Utilisateur user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        String sql = "UPDATE utilisateur SET nom = ?, prenom = ? WHERE id_utilisateur = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false,
                    user.getNom(), user.getPrenom(), user.getId());
            int affected = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Modification du compte", affected);
            return affected > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la modification du compte", e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean setActif(Long id, boolean actif) {
        if (id == null) {
            return false;
        }
        String sql = "UPDATE utilisateur SET actif = ? WHERE id_utilisateur = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, actif, id);
            int affected = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Activation du compte", affected);
            return affected > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant l'activation du compte", e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean setRoles(Long id, Set<Role> roles) {
        if (id == null || roles == null) {
            return false;
        }
        PreparedStatement delete = null;
        PreparedStatement insert = null;
        try {
            delete = JdbcUtil.prepareStatement(
                    connection, "DELETE FROM utilisateur_role WHERE id_utilisateur = ?", false, id);
            delete.executeUpdate();

            String sql = "INSERT INTO utilisateur_role (id_utilisateur, id_role) "
                    + "SELECT ?, id_role FROM `role` WHERE code = ?";
            insert = JdbcUtil.prepareStatement(connection, sql, false);
            for (Role role : roles) {
                insert.setLong(1, id);
                insert.setString(2, role.name());
                insert.addBatch();
            }
            insert.executeBatch();
            return true;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant l'attribution des roles", e);
        } finally {
            JdbcUtil.closeResource(insert);
            JdbcUtil.closeResource(delete);
        }
    }

    @Override
    public boolean updatePassword(Long id, String passwordHash) {
        if (id == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        String sql = "UPDATE utilisateur SET password_hash = ? WHERE id_utilisateur = ?";
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, passwordHash, id);
            int affected = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Changement du mot de passe", affected);
            return affected > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant le changement du mot de passe", e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }
}
