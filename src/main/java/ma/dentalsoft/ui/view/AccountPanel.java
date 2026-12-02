package ma.dentalsoft.ui.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.ui.model.AccountTableModel;

/**
 * Administration des comptes (BF-04 a BF-06).
 *
 * <p>La vue n'appelle que {@link UserService} : unicite du login, dernier
 * administrateur et attribution des roles sont controlés cote metier. Les
 * boutons admin sont simplement masques pour les non-administrateurs, ce qui
 * n'est qu'une commodite d'affichage et jamais une protection (RG-03).</p>
 */
public class AccountPanel extends JPanel {

    private final UserService userService;
    private final AccountTableModel tableModel = new AccountTableModel();
    private final JTable table = new JTable(tableModel);
    private final JButton refreshButton = new JButton("Actualiser");
    private final JButton createButton = new JButton("Nouveau compte");
    private final JButton activateButton = new JButton("Activer");
    private final JButton deactivateButton = new JButton("Desactiver");
    private final JButton rolesButton = new JButton("Attribuer roles");

    public AccountPanel(UserService userService, AuthorizationService authorization) {
        this.userService = userService;
        buildUi(authorization);
        refresh();
    }

    private void buildUi(AuthorizationService authorization) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(new JLabel("Gestion des comptes"));
        header.add(refreshButton);
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(createButton);
        actions.add(activateButton);
        actions.add(deactivateButton);
        actions.add(rolesButton);
        add(actions, BorderLayout.SOUTH);

        refreshButton.addActionListener(event -> refresh());
        createButton.addActionListener(event -> openCreateDialog());
        activateButton.addActionListener(event -> setSelectedActif(true));
        deactivateButton.addActionListener(event -> setSelectedActif(false));
        rolesButton.addActionListener(event -> openRolesDialog());

        boolean admin = authorization.hasRole(Role.ADMINISTRATEUR);
        createButton.setEnabled(admin);
        activateButton.setEnabled(admin);
        deactivateButton.setEnabled(admin);
        rolesButton.setEnabled(admin);
    }

    private void refresh() {
        refreshButton.setEnabled(false);
        new SwingWorker<List<Utilisateur>, Void>() {
            @Override
            protected List<Utilisateur> doInBackground() {
                return userService.listerComptes();
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    tableModel.setUsers(get());
                } catch (Exception e) {
                    showError("Impossible de charger les comptes.");
                }
            }
        }.execute();
    }

    private Utilisateur selectedUser() {
        int row = table.getSelectedRow();
        return row < 0 ? null : tableModel.getUtilisateurAt(row);
    }

    private void setSelectedActif(boolean actif) {
        Utilisateur user = selectedUser();
        if (user == null) {
            showError("Selectionnez un compte.");
            return;
        }
        try {
            if (actif) {
                userService.activerCompte(user.getId());
            } else {
                userService.desactiverCompte(user.getId());
            }
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void openCreateDialog() {
        JTextField login = new JTextField(16);
        JTextField nom = new JTextField(16);
        JTextField prenom = new JTextField(16);
        JPasswordField password = new JPasswordField(16);
        Set<JCheckBox> roleBoxes = roleCheckBoxes();

        JPanel form = formPanel(
                field("Login", login),
                field("Nom", nom),
                field("Prenom", prenom),
                field("Mot de passe", password),
                rolesRow(roleBoxes));

        if (showFormDialog("Nouveau compte", form)) {
            try {
                userService.creerCompte(login.getText(), nom.getText(), prenom.getText(),
                        new String(password.getPassword()), selectedRoles(roleBoxes));
                refresh();
            } catch (RuntimeException e) {
                showError(e.getMessage());
            }
        }
    }

    private void openRolesDialog() {
        Utilisateur user = selectedUser();
        if (user == null) {
            showError("Selectionnez un compte.");
            return;
        }
        Set<JCheckBox> roleBoxes = roleCheckBoxes();
        for (JCheckBox box : roleBoxes) {
            if (user.getRoles().contains(Role.valueOf(box.getName()))) {
                box.setSelected(true);
            }
        }
        JPanel form = formPanel(rolesRow(roleBoxes));
        if (showFormDialog("Roles de " + user.getLogin(), form)) {
            try {
                userService.attribuerRoles(user.getId(), selectedRoles(roleBoxes));
                refresh();
            } catch (RuntimeException e) {
                showError(e.getMessage());
            }
        }
    }

    private static Set<JCheckBox> roleCheckBoxes() {
        Set<JCheckBox> boxes = new LinkedHashSet<>();
        for (Role role : Role.values()) {
            JCheckBox box = new JCheckBox(role.name());
            box.setName(role.name());
            boxes.add(box);
        }
        return boxes;
    }

    private static Set<Role> selectedRoles(Set<JCheckBox> boxes) {
        Set<Role> roles = new LinkedHashSet<>();
        for (JCheckBox box : boxes) {
            if (box.isSelected()) {
                roles.add(Role.valueOf(box.getName()));
            }
        }
        return roles;
    }

    private static JPanel rolesRow(Set<JCheckBox> boxes) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Roles :"));
        boxes.forEach(row::add);
        return row;
    }

    private static JPanel field(String label, JTextField component) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel(label + " :"));
        row.add(component);
        return row;
    }

    private static JPanel formPanel(JPanel... rows) {
        JPanel form = new JPanel(new GridLayout(rows.length, 1, 4, 4));
        for (JPanel row : rows) {
            form.add(row);
        }
        return form;
    }

    private boolean showFormDialog(String title, JPanel form) {
        int result = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return result == JOptionPane.OK_OPTION;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "DentalSoft", JOptionPane.ERROR_MESSAGE);
    }
}
