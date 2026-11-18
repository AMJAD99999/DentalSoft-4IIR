package ma.dentalsoft.repository.memoryDataBase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.repository.api.PatientRepo;

/**
 * Implementation en memoire du repository Patient.
 *
 * <p>Elle permet de demarrer l'application et d'executer les tests sans
 * serveur MySQL. Elle respecte exactement le meme contrat que le DAO JDBC.</p>
 */
public class PatientRepoImpl implements PatientRepo {

    @Override
    public List<Patient> findAll() {
        return new ArrayList<>(VirtualDataBase.patients());
    }

    @Override
    public Patient findById(Long identity) {
        if (identity == null) {
            return null;
        }
        return VirtualDataBase.patients().stream()
                .filter(patient -> identity.equals(patient.getIdPatient()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Patient> findByNomLike(String mc) {
        String needle = mc == null ? "" : mc.trim().toLowerCase(Locale.ROOT);
        return VirtualDataBase.patients().stream()
                .filter(patient -> patient.getNom() != null)
                .filter(patient -> patient.getNom().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    @Override
    public Patient save(Patient newElement) {
        if (newElement == null) {
            throw new IllegalArgumentException("Le patient a enregistrer ne peut pas etre null.");
        }
        long maxId = VirtualDataBase.patients().stream()
                .map(Patient::getIdPatient)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        newElement.setIdPatient(maxId + 1);
        VirtualDataBase.patients().add(newElement);
        return newElement;
    }

    @Override
    public boolean update(Patient newValuesElement) {
        if (newValuesElement == null || newValuesElement.getIdPatient() == null) {
            return false;
        }
        List<Patient> patients = VirtualDataBase.patients();
        for (int index = 0; index < patients.size(); index++) {
            Patient current = patients.get(index);
            if (newValuesElement.getIdPatient().equals(current.getIdPatient())) {
                patients.set(index, newValuesElement);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean delete(Patient element) {
        return element != null && deleteById(element.getIdPatient());
    }

    @Override
    public boolean deleteById(Long identity) {
        if (identity == null) {
            return false;
        }
        return VirtualDataBase.patients()
                .removeIf(patient -> identity.equals(patient.getIdPatient()));
    }
}
