package ma.dentalsoft.ui.controllers.api;

import java.util.List;
import ma.dentalsoft.domain.Patient;

/** Contrat des operations exposees par un controleur de patients. */
public interface PatientController {

    /** Retourne les patients tries par nom (aucun affichage dans le controleur). */
    List<Patient> getAllPatients();

    Patient findById(Long idPatient);

    Patient save(Patient patient);

    boolean update(Patient patient);

    boolean delete(Patient patient);

    boolean delete(Long idPatient);

    List<Patient> findByNomLike(String nom);
}
