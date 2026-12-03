package ma.dentalsoft.ui.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import ma.dentalsoft.domain.Session;
import ma.dentalsoft.service.api.AuthService;
import ma.dentalsoft.service.api.AuthorizationService;
import ma.dentalsoft.service.api.UserService;

/** E-02 : profil du compte connecte et changement de mot de passe (BF-03). */
public class ProfilPanel extends JPanel {

    private final UserService userService;
    private final AuthService authService;
    private final Session session;
    private final JTextField nomField;
    private final JTextField prenomField;

    public ProfilPanel(UserService userService, AuthService authService,
                       AuthorizationService authorization) {
        this.userService = userService;
        this.authService = authService;
        this.session = authorization.requireSession();
        this.nomField = new JTextField(session.utilisateur().getNom(), 18);
        this.prenomField = new JTextField(session.utilisateur().getPrenom(), 18);
        buildUi();
    }

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Identifiant :"));
        form.add(new JLabel(session.utilisateur().getLogin()));
        form.add(new JLabel("Nom :"));
        form.add(nomField);
        form.add(new JLabel("Prenom :"));
        form.add(prenomField);
        form.add(new JLabel("Roles effectifs :"));
        form.add(new JLabel(session.roles().toString()));
        add(form, BorderLayout.CENTER);

        JButton saveButton = new JButton("Enregistrer");
        saveButton.addActionListener(event -> save());
        JButton passwordButton = new JButton("Changer mon mot de passe");
        passwordButton.addActionListener(event -> new PasswordChangeDialog(
                SwingUtilities.getWindowAncestor(this), authService).setVisible(true));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(passwordButton);
        actions.add(saveButton);
        add(actions, BorderLayout.SOUTH);
    }

    private void save() {
        try {
            userService.modifierProfil(
                    session.utilisateur().getId(),
                    nomField.getText(),
                    prenomField.getText());
            JOptionPane.showMessageDialog(this, "Profil mis a jour.", "DentalSoft",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "DentalSoft",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
