package ma.dentalsoft.ui.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.ui.controllers.api.PatientController;

/** Ecran E-07 : connexion avec message d'erreur generique. */
public class LoginView extends JFrame {

    private final AuthService authService;
    private final PatientController patientController;
    private final JTextField loginField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton = new JButton("Se connecter");

    public LoginView(AuthService authService, PatientController patientController) {
        this.authService = authService;
        this.patientController = patientController;
        buildUi();
    }

    private void buildUi() {
        setTitle("DentalSoft - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("DentalSoft — YOU SMILE");
        title.setFont(title.getFont().deriveFont(18f));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        root.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        root.add(new JLabel("Identifiant :"), gbc);
        gbc.gridx = 1;
        root.add(loginField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        root.add(new JLabel("Mot de passe :"), gbc);
        gbc.gridx = 1;
        root.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        root.add(errorLabel, gbc);

        JPanel buttons = new JPanel();
        loginButton.addActionListener(event -> attemptLogin());
        passwordField.addActionListener(event -> attemptLogin());
        JButton quitButton = new JButton("Quitter");
        quitButton.addActionListener(event -> System.exit(0));
        buttons.add(loginButton);
        buttons.add(quitButton);

        gbc.gridy = 4;
        root.add(buttons, gbc);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private void attemptLogin() {
        errorLabel.setText(" ");
        loginButton.setEnabled(false);
        try {
            String password = new String(passwordField.getPassword());
            var session = authService.login(loginField.getText(), password);
            dispose();
            new MainFrame(authService, patientController, session).setVisible(true);
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            passwordField.setText("");
            loginButton.setEnabled(true);
        }
    }
}
