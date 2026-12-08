package interfaceadapters.presenters;

import domain.entities.RepairJob;

/**
 * Presenter: Responsible for formatting and rendering output to the console.
 * Keeps formatting logic completely out of the Controllers and Use Cases.
 */
public class ConsolePresenter {

    public void displaySuccessMessage(String message) {
        System.out.println("\n[SUCCESS] " + message);
    }

    public void displayErrorMessage(String message) {
        System.err.println("\n[ERROR] " + message);
    }

    public void displayInfoMessage(String message) {
        System.out.println("[INFO] " + message);
    }

    public void printHeader(String title) {
        System.out.println("\n==================================================");
        System.out.println("          " + title.toUpperCase());
        System.out.println("==================================================");
    }

    public void printMenuOption(int number, String description) {
        System.out.printf("  %d. %s\n", number, description);
    }

    public void printPrompt(String promptMessage) {
        System.out.print(promptMessage + ": ");
    }

    public void printARepairJob(RepairJob job){
        System.out.println("Job ID: " + job.getId() + " | Vehicle ID: " + job.getVehicleId() + " | Status: " + job.getStatus() + " | "
        + " | Technician ID: " + job.getTechnicianId() + " |");
    }
}