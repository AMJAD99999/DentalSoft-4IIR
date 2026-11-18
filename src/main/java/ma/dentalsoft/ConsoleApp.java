package ma.dentalsoft;

import java.util.List;
import java.util.Scanner;
import ma.dentalsoft.config.ApplicationContext;
import ma.dentalsoft.domain.Patient;
import ma.dentalsoft.shared.RepositoryException;
import ma.dentalsoft.ui.controllers.api.PatientController;

/** Mode console de diagnostic de DentalSoft : menu console pour tester les operations CRUD. */
public class ConsoleApp {

    public static void main(String[] args) {
        try {
            PatientController controller = ApplicationContext.getInstance()
                    .getBean(PatientController.class);
            runMenu(controller);
        } catch (Exception e) {
            System.err.println("\n[ERREUR] " + e.getMessage());
            System.err.println("Consultez README.md et docs/04_Guide_IntelliJ_GitHub.md pour le diagnostic.");
        }
    }

    private static void runMenu(PatientController controller) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println("\n========== DENTALSOFT - GESTION DES PATIENTS (MODE DIAGNOSTIC) ==========");
                System.out.println("1. Afficher tous les patients");
                System.out.println("2. Rechercher un patient par ID");
                System.out.println("3. Rechercher des patients par nom");
                System.out.println("4. Ajouter un patient");
                System.out.println("5. Modifier un patient");
                System.out.println("6. Supprimer un patient");
                System.out.println("0. Quitter");
                System.out.print("Votre choix : ");

                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> printPatients(controller.getAllPatients());
                        case "2" -> findById(controller, scanner);
                        case "3" -> searchByName(controller, scanner);
                        case "4" -> addPatient(controller, scanner);
                        case "5" -> updatePatient(controller, scanner);
                        case "6" -> deletePatient(controller, scanner);
                        case "0" -> running = false;
                        default -> System.out.println("Choix invalide. Reessayez.");
                    }
                } catch (RepositoryException | IllegalArgumentException e) {
                    System.err.println("[ERREUR] " + e.getMessage());
                }
            }
            System.out.println("Au revoir !");
        }
    }

    private static void printPatients(List<Patient> patients) {
        if (patients.isEmpty()) {
            System.out.println("Aucun patient trouve.");
            return;
        }
        patients.forEach(System.out::println);
    }

    private static void findById(PatientController controller, Scanner scanner) {
        long id = readLong(scanner, "ID du patient : ");
        Patient patient = controller.findById(id);
        System.out.println(patient == null ? "Patient introuvable." : patient);
    }

    private static void searchByName(PatientController controller, Scanner scanner) {
        System.out.print("Nom ou partie du nom : ");
        List<Patient> patients = controller.findByNomLike(scanner.nextLine().trim());
        if (patients.isEmpty()) {
            System.out.println("Aucun resultat.");
        } else {
            patients.forEach(System.out::println);
        }
    }

    private static void addPatient(PatientController controller, Scanner scanner) {
        System.out.print("Nom : ");
        String nom = readName(scanner);
        int age = readAge(scanner);
        Patient saved = controller.save(new Patient(null, nom, age));
        System.out.println("[OK] Patient ajoute : " + saved);
    }

    private static void updatePatient(PatientController controller, Scanner scanner) {
        long id = readLong(scanner, "ID du patient a modifier : ");
        Patient existing = controller.findById(id);
        if (existing == null) {
            System.out.println("Patient introuvable.");
            return;
        }
        System.out.print("Nouveau nom [" + existing.getNom() + "] : ");
        String nom = scanner.nextLine().trim();
        if (nom.isEmpty()) {
            nom = existing.getNom();
        }
        System.out.print("Nouvel age [" + existing.getAge() + "] : ");
        String ageText = scanner.nextLine().trim();
        int age = ageText.isEmpty() ? existing.getAge() : parseAge(ageText);
        boolean updated = controller.update(new Patient(id, nom, age));
        System.out.println(updated ? "[OK] Patient modifie." : "Aucune modification effectuee.");
    }

    private static void deletePatient(PatientController controller, Scanner scanner) {
        long id = readLong(scanner, "ID du patient a supprimer : ");
        System.out.print("Confirmer la suppression (oui/non) : ");
        if (scanner.nextLine().trim().equalsIgnoreCase("oui")) {
            System.out.println(controller.delete(id)
                    ? "[OK] Patient supprime."
                    : "Patient introuvable.");
        } else {
            System.out.println("Suppression annulee.");
        }
    }

    private static String readName(Scanner scanner) {
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        return name;
    }

    private static long readLong(Scanner scanner, String prompt) {
        System.out.print(prompt);
        try {
            return Long.parseLong(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Veuillez saisir un identifiant numerique.");
        }
    }

    private static int readAge(Scanner scanner) {
        System.out.print("Age : ");
        return parseAge(scanner.nextLine().trim());
    }

    private static int parseAge(String value) {
        try {
            int age = Integer.parseInt(value);
            if (age < 0 || age > 130) {
                throw new NumberFormatException();
            }
            return age;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("L'age doit etre un nombre entre 0 et 130.");
        }
    }
}
