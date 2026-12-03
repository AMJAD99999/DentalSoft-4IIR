package ma.dentalsoft;

import javax.swing.SwingUtilities;
import ma.dentalsoft.config.ApplicationContext;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;
import ma.dentalsoft.ui.controllers.api.LoginController;
import ma.dentalsoft.ui.controllers.api.PatientController;
import ma.dentalsoft.ui.view.LoginView;

/** Point d'entree Swing de DentalSoft V1.0. */
public final class DentalSoftApplication {

    private DentalSoftApplication() {
    }

    public static void main(String[] args) {
        ApplicationContext context = ApplicationContext.getInstance();
        AuthService authService = context.getBean(AuthService.class);
        AuthorizationService authorization = context.getBean(AuthorizationService.class);
        UserService userService = context.getBean(UserService.class);
        LoginController loginController = context.getBean(LoginController.class);
        PatientController patientController = context.getBean(PatientController.class);

        SwingUtilities.invokeLater(() -> new LoginView(
                loginController, authService, patientController, userService, authorization)
                .setVisible(true));
    }
}
