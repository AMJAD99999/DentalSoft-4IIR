package ma.dentalsoft.ui.model;

import java.util.List;
import javax.swing.table.AbstractTableModel;
import ma.dentalsoft.domain.Patient;

/** Modele d'affichage Swing : aucune regle metier ni requete SQL ici. */
public class PatientTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Nom", "Age"};

    private List<Patient> patients = List.of();

    @Override
    public int getRowCount() {
        return patients.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Patient patient = patients.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> patient.getIdPatient();
            case 1 -> patient.getNom();
            default -> patient.getAge();
        };
    }

    public void setPatients(List<Patient> patients) {
        this.patients = patients == null ? List.of() : List.copyOf(patients);
        fireTableDataChanged();
    }
}
