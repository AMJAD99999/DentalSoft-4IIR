package ma.dentalsoft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.List;
import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.repository.memoryDataBase.PatientRepoImpl;
import ma.dentalsoft.repository.memoryDataBase.VirtualDataBase;
import ma.dentalsoft.service.impl.PatientServiceImpl;
import org.junit.Before;
import org.junit.Test;

/** Tests de la couche service avec le repository memoire. */
public class PatientServiceTest {

    private PatientServiceImpl service;

    @Before
    public void setUp() {
        VirtualDataBase.reset();
        service = new PatientServiceImpl(new PatientRepoImpl());
    }

    @Test
    public void patientsAreSortedByNameIgnoringCase() {
        List<Patient> patients = service.getPatientsSortedByName();
        assertEquals("Amina", patients.get(0).getNom());
        assertEquals("Tarek", patients.get(patients.size() - 1).getNom());
    }

    @Test
    public void serviceCanCreateAndRetrievePatient() {
        Patient created = service.save(new Patient(null, "Sami", 22));
        assertNotNull(created.getIdPatient());
        assertEquals("Sami", service.findById(created.getIdPatient()).getNom());
    }
}
