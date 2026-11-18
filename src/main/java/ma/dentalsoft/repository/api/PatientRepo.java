package ma.dentalsoft.repository.api;

import java.util.List;
import ma.dentalsoft.domain.Patient;

public interface PatientRepo extends CrudRepo<Patient, Long>
{


    List<Patient> findByNomLike(String mc);
}
