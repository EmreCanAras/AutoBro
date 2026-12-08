package interfaceadapters.controllers;

import interfaceadapters.presenters.ConsolePresenter;
import application.usecases.ProcessRepairJobUseCase;
import application.usecases.CompleteJobAndGenerateInvoiceUseCase;
import application.ports.IRepairJobRepository;
import application.ports.IInventoryRepository;
import domain.entities.RepairJob;
import domain.entities.InventoryItem;
import domain.entities.Invoice;
import domain.enums.RepairJobStatus;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import application.ports.ITechnicianRepository;

/**
 * Controller: Handles all CLI interactions for the Technician actor.
 * Focuses on practical shop-floor operations: diagnosing, using parts, and finishing jobs.
 */
public class TechnicianCLIController {

    private final ConsolePresenter presenter;

    // Core Use Cases
    private final ProcessRepairJobUseCase processRepairJobUseCase;
    private final CompleteJobAndGenerateInvoiceUseCase completeJobAndGenerateInvoiceUseCase;
    private final ITechnicianRepository technicianRepo;

    // Repositories for "List & Pick" UX
    private final IRepairJobRepository repairJobRepo;
    private final IInventoryRepository inventoryRepo;

    public TechnicianCLIController(ConsolePresenter presenter,
            ProcessRepairJobUseCase processRepairJobUseCase,
            CompleteJobAndGenerateInvoiceUseCase completeJobAndGenerateInvoiceUseCase,
            IRepairJobRepository repairJobRepo,
            IInventoryRepository inventoryRepo,
            application.ports.ITechnicianRepository technicianRepo) { 
			this.presenter = presenter;
			this.processRepairJobUseCase = processRepairJobUseCase;
			this.completeJobAndGenerateInvoiceUseCase = completeJobAndGenerateInvoiceUseCase;
			this.repairJobRepo = repairJobRepo;
			this.inventoryRepo = inventoryRepo;
			this.technicianRepo = technicianRepo;
}

    /**
     * Entry point for an existing Technician logging in.
     */
    public void startLoginMenu(Scanner scanner) {
        presenter.printHeader("TECHNICIAN LOGIN");
        presenter.printPrompt("Enter your Technician ID (e.g., tech_1234)");
        String techId = scanner.nextLine().trim();

        domain.actors.Technician technician = technicianRepo.findById(techId);
        if (technician == null) {
            presenter.displayErrorMessage("Login failed: Technician not found in the system!");
            return; 
        }

        presenter.displaySuccessMessage("Login successful! Welcome to the shop floor, " + technician.getName() + ".");
        
       
        showTechnicianDashboard(scanner, techId);
    }

    /**
     * The Main Dashboard for the Technician.
     */
    private void showTechnicianDashboard(Scanner scanner, String techId) {
        boolean isDashboardActive = true;

        while (isDashboardActive) {
            presenter.printHeader("TECHNICIAN DASHBOARD - WORKSHOP MENU");
            presenter.printMenuOption(1, "View My Assigned Active Jobs");
            presenter.printMenuOption(2, "Work on a Job (Update Status & Add Parts)");
            presenter.printMenuOption(3, "Complete a Job & Generate Invoice");
            presenter.printMenuOption(0, "Log Out and Return to Main Menu");
            presenter.printPrompt("Select an action");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        handleViewMyJobs(techId);
                        break;
                    case "2":
                        handleWorkOnJob(scanner, techId);
                        break;
                    case "3":
                        handleCompleteJob(scanner, techId);
                        break;
                    case "0":
                        presenter.displayInfoMessage("Washing hands... Logging out of the workshop.");
                        isDashboardActive = false;
                        break;
                    default:
                        presenter.displayErrorMessage("Invalid selection. Please try again.");
                }
            } catch (Exception e) {
                presenter.displayErrorMessage(e.getMessage());
            }
        }
    }

    // --- Action Handlers (List & Pick Logic) ---

    private void handleViewMyJobs(String techId) {
        presenter.printHeader("MY ASSIGNED JOBS");
        List<RepairJob> myJobs = getActiveJobsForTechnician(techId);

        if (myJobs.isEmpty()) {
            presenter.displayInfoMessage("You have no active jobs assigned to you right now. Time for a coffee break!");
            return;
        }

        for (RepairJob job : myJobs) {
            System.out.printf("  - Job ID: %s | Vehicle: %s | Status: %s\n",
                    job.getId().getValue(), job.getVehicleId().getValue(), job.getStatus());
        }
    }

    private void handleWorkOnJob(Scanner scanner, String techId) {
        presenter.printHeader("WORK ON A REPAIR JOB");

        List<RepairJob> myJobs = getActiveJobsForTechnician(techId);
        if (myJobs.isEmpty()) {
            presenter.displayInfoMessage("No active jobs available to work on.");
            return;
        }

        presenter.displayInfoMessage("Step 1: Select the job you are working on:");
        for (int i = 0; i < myJobs.size(); i++) {
            System.out.printf("  [%d] Vehicle: %s (Status: %s)\n", (i + 1), myJobs.get(i).getVehicleId().getValue(), myJobs.get(i).getStatus());
        }
        presenter.printPrompt("Enter the number");
        int jobIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedJobId = myJobs.get(jobIndex).getId().getValue();

        presenter.printPrompt("Step 2: Do you need to use a spare part from the inventory? (Y/N)");
        String needsPart = scanner.nextLine().trim().toUpperCase();

        if (needsPart.equals("Y")) {
            // Assume we fetch all inventory items for simplicity in CLI
            List<InventoryItem> allParts = inventoryRepo.findAll();

            if (allParts.isEmpty()) {
                presenter.displayErrorMessage("The inventory is completely empty!");
                return;
            }

            presenter.displayInfoMessage("Select a part to use:");
            for (int i = 0; i < allParts.size(); i++) {
                System.out.printf("  [%d] %s (Stock: %d | Price: $%.2f)\n",
                        (i + 1), allParts.get(i).getName(), allParts.get(i).getStockQuantity(), allParts.get(i).getUnitPrice());
            }
            presenter.printPrompt("Enter the part number");
            int partIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            String selectedPartId = allParts.get(partIndex).getId().getValue();

            presenter.printPrompt("Enter the quantity used");
            int quantity = Integer.parseInt(scanner.nextLine().trim());

            // Execute Use Case with parts
            processRepairJobUseCase.execute(selectedJobId, selectedPartId, quantity);
            presenter.displaySuccessMessage("Job updated and parts deducted from inventory successfully!");

        } else {
            // Execute Use Case without parts
            processRepairJobUseCase.execute(selectedJobId, null, 0);
            presenter.displaySuccessMessage("Job status updated successfully (No parts used).");
        }
    }

    private void handleCompleteJob(Scanner scanner, String techId) {
        presenter.printHeader("COMPLETE JOB & GENERATE INVOICE");

        List<RepairJob> myJobs = getActiveJobsForTechnician(techId);
        if (myJobs.isEmpty()) {
            presenter.displayInfoMessage("No active jobs to complete.");
            return;
        }

        presenter.displayInfoMessage("Select the job you have finished:");
        for (int i = 0; i < myJobs.size(); i++) {
            System.out.printf("  [%d] Vehicle: %s\n", (i + 1), myJobs.get(i).getVehicleId().getValue());
        }
        presenter.printPrompt("Enter the number");
        int jobIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedJobId = myJobs.get(jobIndex).getId().getValue();

        // 1. Execute the Use Case to finalize the job and create the Invoice
        Invoice generatedInvoice = completeJobAndGenerateInvoiceUseCase.execute(selectedJobId);

        // 2. Display the beautifully formatted invoice via the Domain method
        presenter.displaySuccessMessage("Repair Job successfully marked as COMPLETED!");
        System.out.println("\n" + generatedInvoice.printInvoiceDetails());
    }

    // --- Helper Method ---

    /**
     * Filters the repository to only return active jobs assigned to THIS specific technician.
     */
    private List<RepairJob> getActiveJobsForTechnician(String techId) {
        // Assume IRepairJobRepository has a findAll() or findByTechnicianId() method.
        // For CLI logic flexibility, we filter it here:
        return repairJobRepo.findAll().stream()
                .filter(job -> techId.equals(job.getTechnicianId()))
                .filter(job -> job.getStatus() != RepairJobStatus.COMPLETED && job.getStatus() != RepairJobStatus.CANCELLED)
                .collect(Collectors.toList());
    }
}