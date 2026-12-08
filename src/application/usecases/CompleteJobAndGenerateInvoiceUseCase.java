package application.usecases;

import application.ports.IInvoiceRepository;
import application.ports.IRepairJobRepository;
import domain.entities.Invoice;
import domain.entities.RepairJob;
import domain.enums.RepairJobStatus;

/**
 * Use Case: Finalizes a repair job and generates the corresponding billing invoice.
 * Maps exactly to Sequence Diagram 2.3 in the architectural report.
 */
public class CompleteJobAndGenerateInvoiceUseCase {

    // Output Ports
    private final IRepairJobRepository repairJobRepo;
    private final IInvoiceRepository invoiceRepo;

    // Constructor Injection
    public CompleteJobAndGenerateInvoiceUseCase(IRepairJobRepository repairJobRepo, IInvoiceRepository invoiceRepo) {
        this.repairJobRepo = repairJobRepo;
        this.invoiceRepo = invoiceRepo;
    }

    /**
     * Executes the job completion and invoicing process.
     * * @param rawJobId The ID of the repair job to be completed
     * @return The newly generated Invoice entity
     */
    public Invoice execute(String rawJobId) {

        // 1. Fetch the RepairJob (Referential Integrity)
        RepairJob targetJob = repairJobRepo.findById(rawJobId);

        // Validation Failed (Not Found) - Sequence Diagram path
        if (targetJob == null) {
            throw new IllegalArgumentException("The specified repair job could not be found in the system.");
        }

        // Validation Failed (Already Completed or Invalid State) - Sequence Diagram path
        if (targetJob.getStatus() == RepairJobStatus.COMPLETED) {
            throw new IllegalStateException("Job cannot be completed: It is already marked as COMPLETED.");
        }
        if (targetJob.getStatus() == RepairJobStatus.CANCELLED) {
            throw new IllegalStateException("Job cannot be completed: It was CANCELLED.");
        }

        // 2. State Transition (Domain Logic inside the Entity)
        // This locks the job from further modifications (no more parts can be added)
        targetJob.completeJob();

        // 3. Calculate Total Cost
        // The RepairJob handles its own math (labor + parts + expertise report)
        double totalAmount = targetJob.calculateTotalCost();

        // 4. Generate the Invoice
        // The Invoice generates its own ID and captures the current timestamp
        Invoice generatedInvoice = new Invoice(targetJob.getId(), totalAmount);

        // 5. Persist the changes via Output Ports
        // Both the locked job and the new invoice must be saved securely
        boolean isJobSaved = repairJobRepo.save(targetJob);
        boolean isInvoiceSaved = invoiceRepo.save(generatedInvoice);

        if (!isJobSaved || !isInvoiceSaved) {
            throw new RuntimeException("A critical error occurred while saving the finalized job and invoice to the repository.");
        }

        // 6. Return the Invoice back to the Controller so it can be printed
        return generatedInvoice;
    }
}