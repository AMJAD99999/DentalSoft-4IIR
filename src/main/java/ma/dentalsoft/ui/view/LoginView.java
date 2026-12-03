package ma.dentalsoft.ui.view;

import javax.swing.JFrame;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.ui.controllers.api.LoginController;
import ma.dentalsoft.ui.controllers.api.PatientController;

/** Fenetre E-07 : simple conteneur du {@link LoginPanel} reutilisable. */
public class LoginView extends JFrame {

    public LoginView(LoginController loginController, AuthService authService,
                     PatientController patientController, UserService userService,
                     AuthorizationService authorization) {
        setTitle("DentalSoft - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        LoginPanel panel = new LoginPanel(loginController, session -> {
            dispose();
            new MainFrame(loginController, authService, patientController,
                    userService, authorization, session).setVisible(true);
        });
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }
}
