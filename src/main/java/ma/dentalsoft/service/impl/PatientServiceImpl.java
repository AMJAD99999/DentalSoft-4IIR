package ma.dentalsoft.service.impl;

import java.util.List;
import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.repository.api.PatientRepo;
import ma.dentalsoft.service.api.PatientService;
import org.springframework.stereotype.Service;

/** Couche service : applique la logique metier et delegue au repository. */
@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepo repo;

    public PatientServiceImpl(PatientRepo repo) {
        this.repo = repo;
    }

    @Override
    public List<Patient> getPatientsSortedByName() {
        return repo.findAll().stream().sorted().toList();
    }

    @Override
    public Patient findById(Long idPatient) {
        return repo.findById(idPatient);
    }

    @Override
    public Patient save(Patient patient) {
        return repo.save(patient);
    }

    @Override
    public boolean update(Patient patient) {
        return repo.update(patient);
    }

    @Override
    public boolean delete(Patient patient) {
        return repo.delete(patient);
    }

    @Override
    public boolean deleteById(Long idPatient) {
        return repo.deleteById(idPatient);
    }

    @Override
    public List<Patient> findByNomLike(String nom) {
        return repo.findByNomLike(nom);
    }
}
