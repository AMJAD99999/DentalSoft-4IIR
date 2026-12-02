package ma.dentalsoft;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.Set;
import ma.dentalsoft.domain.Role;
import ma.dentalsoft.domain.Utilisateur;
import ma.dentalsoft.ui.model.AccountTableModel;
import org.junit.Test;

/** Vue pure (headless) : le modele de tableau ne contient aucune regle metier. */
public class AccountTableModelTest {

    @Test
    public void afficheLesComptesSansLogiqueMetier() {
        Utilisateur admin = new Utilisateur(1L, "admin", "Admin", "Principal",
                "hash", Set.of(Role.ADMINISTRATEUR), true);
        Utilisateur inactif = new Utilisateur(2L, "old", "Old", "Compte",
                "hash", Set.of(Role.SECRETAIRE), false);

        AccountTableModel model = new AccountTableModel();
        model.setUsers(List.of(admin, inactif));

        assertEquals(2, model.getRowCount());
        assertEquals("ID", model.getColumnName(0));
        assertEquals(Long.valueOf(1L), model.getValueAt(0, 0));
        assertEquals("admin", model.getValueAt(0, 1));
        assertEquals("ADMINISTRATEUR", model.getValueAt(0, 4));
        assertEquals("Oui", model.getValueAt(0, 5));
        assertEquals("Non", model.getValueAt(1, 5));
        assertEquals(admin, model.getUtilisateurAt(0));
    }
}
