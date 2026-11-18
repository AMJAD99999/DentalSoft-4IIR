package ma.dentalsoft.service.api;

import java.util.List;
import ma.dentalsoft.domain.Patient;

/** Contrat de la couche metier du module Patient. */
public interface PatientService {

    List<Patient> getPatientsSortedByName();

    Patient findById(Long idPatient);

    Patient save(Patient patient);

    boolean update(Patient patient);

    boolean delete(Patient patient);

    boolean deleteById(Long idPatient);

    List<Patient> findByNomLike(String nom);
}
