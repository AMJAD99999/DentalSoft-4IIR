package ma.dentalsoft.ui.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.ui.controllers.api.LoginController;
import ma.dentalsoft.ui.controllers.api.PatientController;
import ma.dentalsoft.ui.model.PatientTableModel;

/**
 * Fenetre principale du socle Swing.
 *
 * <p>L'appel JDBC passe par un SwingWorker : l'EDT reste responsive pendant
 * la recherche (BNF-04). Les ecrans Comptes et Profil sont ouverts dans des
 * dialogues et n'implementent aucune regle metier.</p>
 */
public class MainFrame extends JFrame {

    private final AuthService authService;
    private final LoginController loginController;
    private final PatientController patientController;
    private final UserService userService;
    private final AuthorizationService authorization;
    private final Session session;
    private final PatientTableModel tableModel = new PatientTableModel();
    private final JTable table = new JTable(tableModel);
    private final JButton refreshButton = new JButton("Actualiser");

    public MainFrame(LoginController loginController, AuthService authService,
                     PatientController patientController, UserService userService,
                     AuthorizationService authorization, Session session) {
        this.loginController = loginController;
        this.authService = authService;
        this.patientController = patientController;
        this.userService = userService;
        this.authorization = authorization;
        this.session = session;
        buildUi();
        refreshPatients();
    }

    private void buildUi() {
        setTitle("DentalSoft - Tableau de bord (socle)");
        setSize(780, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(new JLabel(
                "Connecte : " + session.utilisateur().getPrenom()
                        + " " + session.utilisateur().getNom()));
        header.add(new JLabel("  |  Roles : " + session.roles()));

        JButton profilButton = new JButton("Mon profil");
        profilButton.addActionListener(event ->
                openDialog("Mon profil", new ProfilPanel(userService, authService, authorization)));
        header.add(profilButton);

        // Masquage d'affichage seulement : UserService reverifie les droits (RG-03).
        if (authorization.hasRole(Role.ADMINISTRATEUR)) {
            JButton accountsButton = new JButton("Comptes");
            accountsButton.addActionListener(event ->
                    openDialog("Gestion des comptes", new AccountPanel(userService, authorization)));
            header.add(accountsButton);
        }

        JButton logoutButton = new JButton("Deconnexion");
        logoutButton.addActionListener(event -> {
            loginController.logout();
            dispose();
            new LoginView(loginController, authService, patientController,
                    userService, authorization).setVisible(true);
        });
        header.add(logoutButton);

        refreshButton.addActionListener(event -> refreshPatients());

        setLayout(new BorderLayout(8, 8));
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);
    }

    private void openDialog(String title, JPanel content) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void refreshPatients() {
        refreshButton.setEnabled(false);
        new SwingWorker<List<Patient>, Void>() {
            @Override
            protected List<Patient> doInBackground() {
                return patientController.getAllPatients();
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    tableModel.setPatients(get());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "La base est momentanement indisponible. "
                                    + "Rechargez les donnees avant de reessayer.",
                            "DentalSoft",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
