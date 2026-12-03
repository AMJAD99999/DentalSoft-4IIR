package ma.dentalsoft.ui.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.dto.security.AuthResult;
import ma.dentalsoft.ui.controllers.api.LoginController;

/**
 * Ecran E-07 : formulaire de connexion.
 *
 * <p>La vue appelle {@link LoginController} et affiche les erreurs par champ
 * renvoyees dans {@link AuthResult}. Elle ne verifie ni le hash ni la base :
 * ces responsabilites restent dans le service (BNF-01, BNF-02).</p>
 */
public class LoginPanel extends JPanel {

    private final LoginController controller;
    private final Consumer<Session> onSuccess;
    private final JTextField loginField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel loginError = new JLabel(" ");
    private final JLabel passwordError = new JLabel(" ");
    private final JLabel globalError = new JLabel(" ");
    private final JButton loginButton = new JButton("Se connecter");

    public LoginPanel(LoginController controller, Consumer<Session> onSuccess) {
        this.controller = controller;
        this.onSuccess = onSuccess;
        buildUi();
    }

    private void buildUi() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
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

        loginError.setForeground(new java.awt.Color(0xC6, 0x28, 0x28));
        passwordError.setForeground(new java.awt.Color(0xC6, 0x28, 0x28));
        globalError.setForeground(new java.awt.Color(0xC6, 0x28, 0x28));
        loginError.setFont(loginError.getFont().deriveFont(10.5f));
        passwordError.setFont(passwordError.getFont().deriveFont(10.5f));

        gbc.gridx = 1;
        gbc.gridy = 3;
        add(loginError, gbc);
        gbc.gridy = 4;
        add(passwordError, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        add(globalError, gbc);

        JPanel buttons = new JPanel();
        loginButton.addActionListener(event -> attemptLogin());
        passwordField.addActionListener(event -> attemptLogin());
        JButton quitButton = new JButton("Quitter");
        quitButton.addActionListener(event -> System.exit(0));
        buttons.add(loginButton);
        buttons.add(quitButton);

        gbc.gridy = 6;
        add(buttons, gbc);
    }

    private void attemptLogin() {
        clearErrors();
        loginButton.setEnabled(false);
        try {
            String password = new String(passwordField.getPassword());
            AuthResult result = controller.login(loginField.getText(), password);
            if (!result.success()) {
                showErrors(result);
                passwordField.setText("");
                return;
            }
            Session session = controller.currentSession();
            onSuccess.accept(session);
        } finally {
            loginButton.setEnabled(true);
        }
    }

    private void clearErrors() {
        loginError.setText(" ");
        passwordError.setText(" ");
        globalError.setText(" ");
    }

    private void showErrors(AuthResult result) {
        Map<String, String> errors = result.fieldErrors();
        loginError.setText(errors.getOrDefault("login", " "));
        passwordError.setText(errors.getOrDefault("password", " "));
        String global = errors.getOrDefault("_global", "");
        if (global.isBlank() && errors.isEmpty()) {
            global = result.message();
        }
        globalError.setText(global.isBlank() ? " " : global);
    }
}
