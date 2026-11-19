package ma.dentalsoft.ui.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.service.api.AuthService;

/**
 * Ecran E-07 : formulaire de connexion reutilisable.
 *
 * <p>La vue ne fait qu'appeler {@link AuthService} et transmettre la session
 * ouverte au callback ; le message d'erreur generique vient du service (BNF-01).</p>
 */
public class LoginPanel extends JPanel {

    private final AuthService authService;
    private final Consumer<Session> onSuccess;
    private final JTextField loginField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton = new JButton("Se connecter");

    public LoginPanel(AuthService authService, Consumer<Session> onSuccess) {
        this.authService = authService;
        this.onSuccess = onSuccess;
        buildUi();
    }

    private void buildUi() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("DentalSoft — YOU SMILE");
        title.setFont(title.getFont().deriveFont(18f));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(new JLabel("Identifiant :"), gbc);
        gbc.gridx = 1;
        add(loginField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Mot de passe :"), gbc);
        gbc.gridx = 1;
        add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(errorLabel, gbc);

        JPanel buttons = new JPanel();
        loginButton.addActionListener(event -> attemptLogin());
        passwordField.addActionListener(event -> attemptLogin());
        JButton quitButton = new JButton("Quitter");
        quitButton.addActionListener(event -> System.exit(0));
        buttons.add(loginButton);
        buttons.add(quitButton);

        gbc.gridy = 4;
        add(buttons, gbc);
    }

    private void attemptLogin() {
        errorLabel.setText(" ");
        loginButton.setEnabled(false);
        try {
            String password = new String(passwordField.getPassword());
            Session session = authService.login(loginField.getText(), password);
            onSuccess.accept(session);
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            passwordField.setText("");
            loginButton.setEnabled(true);
        }
    }
}
