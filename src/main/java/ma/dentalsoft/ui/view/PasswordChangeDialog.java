package ma.dentalsoft.ui.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import ma.dentalsoft.dto.security.PasswordChangeRequest;
import ma.dentalsoft.service.api.AuthService;

/**
 * Dialogue de changement de mot de passe (cas d'utilisation « Changer son mot
 * de passe »). L'ancien mot de passe est verifie par le service, puis le
 * nouveau hash est enregistre dans le repository.
 */
public class PasswordChangeDialog extends JDialog {

    private final AuthService authService;
    private final JPasswordField oldPassword = new JPasswordField(18);
    private final JPasswordField newPassword = new JPasswordField(18);
    private final JPasswordField confirmation = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");

    public PasswordChangeDialog(Window owner, AuthService authService) {
        super(owner, "Changer mon mot de passe", ModalityType.APPLICATION_MODAL);
        this.authService = authService;
        buildUi();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        form.add(new JLabel("Ancien mot de passe :"));
        form.add(oldPassword);
        form.add(new JLabel("Nouveau mot de passe :"));
        form.add(newPassword);
        form.add(new JLabel("Confirmation :"));
        form.add(confirmation);
        form.add(new JLabel(""));
        JLabel policy = new JLabel("8 caracteres minimum, majuscule, minuscule et chiffre.");
        policy.setFont(policy.getFont().deriveFont(10f));
        form.add(policy);

        errorLabel.setForeground(new java.awt.Color(0xC6, 0x28, 0x28));
        JPanel south = new JPanel(new BorderLayout());
        south.add(errorLabel, BorderLayout.NORTH);

        JButton cancel = new JButton("Annuler");
        cancel.addActionListener(event -> dispose());
        JButton save = new JButton("Enregistrer");
        save.addActionListener(event -> submit());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(cancel);
        actions.add(save);
        south.add(actions, BorderLayout.SOUTH);
        south.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
    }

    private void submit() {
        errorLabel.setText(" ");
        try {
            authService.changePassword(new PasswordChangeRequest(
                    new String(oldPassword.getPassword()),
                    new String(newPassword.getPassword()),
                    new String(confirmation.getPassword())));
            JOptionPane.showMessageDialog(this, "Mot de passe modifie.", "DentalSoft",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage());
        }
    }
}
