package domain.entities;

import domain.valueobjects.InvoiceId;
import domain.valueobjects.RepairJobId;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entity: Represents the final billing document for a completed RepairJob.
 * Encapsulates payment status and formatting logic for the CLI presentation.
 */
public class Invoice {

    // Core Identifiers (Immutable)
    private final InvoiceId id;
    private final RepairJobId repairJobId; // Strict link to the completed job

    // Financial & Time Details
    private final double totalAmount;
    private final LocalDateTime issueDate;

    // State Tracking
    private boolean isPaid;

    /**
     * Constructor for creating a BRAND NEW Invoice.
     * Maps to <<create>> new Invoice(jobId, totalAmount) from Sequence Diagram 2.3. [cite: 219, 220, 233]
     */
    public Invoice(RepairJobId repairJobId, double totalAmount) {
        if (repairJobId == null) {
            throw new IllegalArgumentException("An invoice must be linked to a valid RepairJob ID.");
        }
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Invoice total amount cannot be negative.");
        }

        this.id = new InvoiceId(); // Auto-generation at birth
        this.repairJobId = repairJobId;
        this.totalAmount = totalAmount;
        this.issueDate = LocalDateTime.now(); // Officially issued right now
        this.isPaid = false; // Initially unpaid
    }

    /**
     * Constructor for RECONSTRUCTING an Invoice from the database/file.
     */
    public Invoice(InvoiceId id, RepairJobId repairJobId, double totalAmount, LocalDateTime issueDate, boolean isPaid) {
        this.id = id;
        this.repairJobId = repairJobId;
        this.totalAmount = totalAmount;
        this.issueDate = issueDate;
        this.isPaid = isPaid;
    }

    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Marks the invoice as fully paid by the customer.
     */
    public void markAsPaid() {
        if (this.isPaid) {
            throw new IllegalStateException("This invoice has already been paid.");
        }
        this.isPaid = true;
    }

    /**
     * Generates a formatted string representing the invoice details.
     * This keeps the formatting logic inside the domain, ready for the CLI Presenter.
     * * @return A formatted invoice receipt as a String.
     */
    public String printInvoiceDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("             AUTOBRO INVOICE            \n");
        sb.append("========================================\n");
        sb.append(String.format("Invoice ID   : %s\n", id.getValue()));
        sb.append(String.format("Repair Job ID: %s\n", repairJobId.getValue()));
        sb.append(String.format("Issue Date   : %s\n", issueDate.format(formatter)));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL AMOUNT : $%.2f\n", totalAmount));
        sb.append(String.format("STATUS       : %s\n", isPaid ? "PAID" : "UNPAID"));
        sb.append("========================================\n");

        return sb.toString();
    }

    // --- GETTERS ---

    public InvoiceId getId() { return id; }
    public RepairJobId getRepairJobId() { return repairJobId; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public boolean isPaid() { return isPaid; }
}