package ma.dentalsoft.domain;

import java.util.Objects;

/** Objet metier Java correspondant a une ligne de la table patients. */
public class Patient implements Comparable<Patient> {

    private Long idPatient;
    private String nom;
    private Integer age;

    public Patient() {
    }

    public Patient(Long idPatient, String nom, Integer age) {
        this.idPatient = idPatient;
        this.nom = nom;
        this.age = age;
    }

    public Long getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(Long idPatient) {
        this.idPatient = idPatient;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    @Override
    public int compareTo(Patient autre) {
        if (autre == null) {
            return 1;
        }
        String thisNom = this.nom == null ? "" : this.nom;
        String otherNom = autre.nom == null ? "" : autre.nom;
        return thisNom.compareToIgnoreCase(otherNom);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Patient autre)) {
            return false;
        }
        return Objects.equals(idPatient, autre.idPatient);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idPatient);
    }

    @Override
    public String toString() {
        return "Patient{id=" + idPatient + ", nom='" + nom + "', age=" + age + "}";
    }
}
