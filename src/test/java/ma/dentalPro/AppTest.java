package ma.dentalsoft;

import ma.dentalsoft.domain.Patient;
import org.junit.Test;
import static org.junit.Assert.*;

/** Tests simples ne necessitant pas de serveur MySQL. */
public class AppTest {
    @Test
    public void patientStoresItsFields() {
        Patient patient = new Patient(7L, "Amine", 21);
        assertEquals(Long.valueOf(7L), patient.getIdPatient());
        assertEquals("Amine", patient.getNom());
        assertEquals(Integer.valueOf(21), patient.getAge());
    }

    @Test
    public void patientsAreComparedByName() {
        Patient a = new Patient(1L, "Amine", 20);
        Patient b = new Patient(2L, "Omar", 22);
        assertTrue(a.compareTo(b) < 0);
    }
}
