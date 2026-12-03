package ma.dentalsoft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import ma.dentalsoft.dto.security.AuthRequest;
import ma.dentalsoft.service.api.LoginFormValidator;
import ma.dentalsoft.service.impl.LoginFormValidatorImpl;
import org.junit.Test;

/** Tests du cas d'utilisation « Valider la requete de connexion ». */
public class LoginFormValidatorTest {

    private final LoginFormValidator validator = new LoginFormValidatorImpl();

    @Test
    public void champsVidesRetournentUneErreurParChamp() {
        Map<String, String> errors = validator.validate(new AuthRequest("", ""));

        assertTrue(errors.containsKey("login"));
        assertTrue(errors.containsKey("password"));
    }

    @Test
    public void identifiantAvecEspaceEstRefuse() {
        Map<String, String> errors = validator.validate(new AuthRequest("ad min", "admin123"));

        assertEquals("L'identifiant ne doit pas contenir d'espaces.", errors.get("login"));
    }

    @Test
    public void identifiantTropCourtEstRefuse() {
        Map<String, String> errors = validator.validate(new AuthRequest("ab", "admin123"));

        assertTrue(errors.get("login").contains("au moins 3"));
    }

    @Test
    public void motDePasseTropCourtEstRefuse() {
        Map<String, String> errors = validator.validate(new AuthRequest("admin", "abc"));

        assertTrue(errors.get("password").contains("au moins 4"));
    }

    @Test
    public void formulaireValideNeRetourneAucuneErreur() {
        Map<String, String> errors = validator.validate(new AuthRequest("admin", "admin123"));

        assertTrue(errors.isEmpty());
    }

    @Test
    public void loginEtMotDePasseIdentiquesSontRefuses() {
        Map<String, String> errors = validator.validate(new AuthRequest("admin", "admin"));

        assertEquals("L'identifiant et le mot de passe doivent etre differents.",
                errors.get("_global"));
    }
}
