package ma.dentalsoft.ui.controllers.console;

import java.util.List;
import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.service.api.PatientService;
import ma.dentalsoft.ui.controllers.api.PatientController;
import org.springframework.stereotype.Component;

/**
 * Controleur de presentation pour le module Patient.
 *
 * <p>Il ne contient ni SQL ni regle metier : il prepare seulement les donnees
 * pour la vue (Swing ou console).</p>
 */
@Component
public class PatientControllerImpl implements PatientController {

    private final PatientService service;

    public PatientControllerImpl(PatientService service) {
        this.service = service;
    }

    @Override
    public List<Patient> getAllPatients() {
        return service.getPatientsSortedByName();
    }

    @Override
    public Patient findById(Long idPatient) {
        return service.findById(idPatient);
    }

    @Override
    public Patient save(Patient patient) {
        return service.save(patient);
    }

    @Override
    public boolean update(Patient patient) {
        return service.update(patient);
    }

    @Override
    public boolean delete(Patient patient) {
        return service.delete(patient);
    }

    @Override
    public boolean delete(Long idPatient) {
        return service.deleteById(idPatient);
    }

    @Override
    public List<Patient> findByNomLike(String nom) {
        return service.findByNomLike(nom);
    }
}
