package ma.dentalsoft.repository.memoryDataBase;

import java.util.ArrayList;
import java.util.List;
import ma.dentalsoft.domain.Patient;

/**
 * Base de donnees volatile utilisee par le mode {@code memory}.
 *
 * <p>La liste est conservee dans un etat static afin que les ajouts et les
 * suppressions restent visibles entre deux appels au repository.</p>
 */
public final class VirtualDataBase {

    private static final List<Patient> PATIENTS = new ArrayList<>(initialData());

    private VirtualDataBase() {
    }

    public static List<Patient> patients() {
        return PATIENTS;
    }

    /** Restaure le jeu de donnees de demonstration (utile pour les tests). */
    public static void reset() {
        PATIENTS.clear();
        PATIENTS.addAll(initialData());
    }

    private static List<Patient> initialData() {
        return List.of(
                new Patient(1L, "Fadoua", 20),
                new Patient(2L, "Omar", 22),
                new Patient(4L, "Souhail", 23),
                new Patient(5L, "Amine", 18),
                new Patient(6L, "Tarek", 17),
                new Patient(7L, "Amina", 20),
                new Patient(8L, "Tanae", 30),
                new Patient(9L, "Ayman", 26),
                new Patient(10L, "Btihal", 27)
        );
    }
}
