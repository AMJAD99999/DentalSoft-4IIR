package ma.dentalsoft.ui.model;

import java.util.List;
import java.util.stream.Collectors;
import javax.swing.table.AbstractTableModel;
import ma.dentalsoft.domain.Utilisateur;

/** Modele d'affichage des comptes : aucune regle metier, aucun SQL, aucun test de role. */
public class AccountTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Login", "Nom", "Prenom", "Roles", "Actif"};

    private List<Utilisateur> users = List.of();

    @Override
    public int getRowCount() {
        return users.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Utilisateur user = users.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> user.getId();
            case 1 -> user.getLogin();
            case 2 -> user.getNom();
            case 3 -> user.getPrenom();
            case 4 -> user.getRoles().stream().map(Enum::name).collect(Collectors.joining(", "));
            default -> user.isActif() ? "Oui" : "Non";
        };
    }

    public Utilisateur getUtilisateurAt(int rowIndex) {
        return users.get(rowIndex);
    }

    public void setUsers(List<Utilisateur> users) {
        this.users = users == null ? List.of() : List.copyOf(users);
        fireTableDataChanged();
    }
}
