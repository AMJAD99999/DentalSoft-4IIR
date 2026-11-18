package ma.dentalsoft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.repository.memoryDataBase.PatientRepoImpl;
import ma.dentalsoft.repository.memoryDataBase.VirtualDataBase;
import org.junit.Before;
import org.junit.Test;

/** Tests du repository memoire : aucune base MySQL n'est necessaire. */
public class PatientMemoryRepoTest {

    private PatientRepoImpl repo;

    @Before
    public void setUp() {
        VirtualDataBase.reset();
        repo = new PatientRepoImpl();
    }

    @Test
    public void findAllReturnsDemoData() {
        assertEquals(9, repo.findAll().size());
    }

    @Test
    public void crudCycleWorks() {
        Patient saved = repo.save(new Patient(null, "Nouveau Patient", 25));
        assertNotNull(saved.getIdPatient());

        assertEquals("Nouveau Patient", repo.findById(saved.getIdPatient()).getNom());

        assertTrue(repo.update(new Patient(saved.getIdPatient(), "Patient Modifie", 26)));
        assertEquals("Patient Modifie", repo.findById(saved.getIdPatient()).getNom());

        assertEquals(1, repo.findByNomLike("modifie").size());

        assertTrue(repo.deleteById(saved.getIdPatient()));
        assertNull(repo.findById(saved.getIdPatient()));
    }

    @Test
    public void updateUnknownIdReturnsFalse() {
        assertEquals(false, repo.update(new Patient(999L, "Inexistant", 30)));
    }
}
