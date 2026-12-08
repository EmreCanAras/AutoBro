package interfaceadapters.controllers;

import interfaceadapters.presenters.ConsolePresenter;
import application.usecases.*;
import application.ports.IRepairJobRepository;
import application.ports.ITechnicianRepository;
import application.ports.IAppointmentRepository;
import application.ports.IInventoryRepository;
import domain.entities.RepairJob;
import domain.actors.Technician;
import domain.entities.Appointment;
import domain.entities.InventoryItem;
import domain.enums.RepairJobStatus;
import domain.enums.AppointmentStatus;

import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import application.ports.IShopOwnerRepository;

/**
 * Controller: Handles all CLI interactions for the Shop Owner actor.
 * Features a modern "List & Pick" UX, preventing the need to type raw UUIDs.
 */
public class ShopOwnerCLIController {

    private final ConsolePresenter presenter;

    // Use Cases
    private final TrackActiveJobsUseCase trackActiveJobsUseCase;
    private final AssignTechnicianUseCase assignTechnicianUseCase;
    private final ManageInventoryUseCase manageInventoryUseCase;
    private final HandleTowDispatchUseCase handleTowDispatchUseCase;
    private final ProcessTowRequestUseCase processTowRequestUseCase;
    private final HireTechnicianUseCase hireTechnicianUseCase;
    private final AddNewInventoryItemUseCase addNewInventoryItemUseCase;

    // Repositories injected specifically to fetch lists for the UI selection
    private final IRepairJobRepository repairJobRepo;
    private final IShopOwnerRepository shopOwnerRepo;
    private final ITechnicianRepository technicianRepo;
    private final IAppointmentRepository appointmentRepo;
    private final RegisterShopOwnerUseCase  registerShopOwnerUseCase;
    
    private final CheckInStandardVehicleUseCase checkInStandardVehicleUseCase;

    public ShopOwnerCLIController(ConsolePresenter presenter,
                                  TrackActiveJobsUseCase trackActiveJobsUseCase,
                                  AssignTechnicianUseCase assignTechnicianUseCase,
                                  ManageInventoryUseCase manageInventoryUseCase,
                                  HandleTowDispatchUseCase handleTowDispatchUseCase,
                                  ProcessTowRequestUseCase processTowRequestUseCase,
                                  HireTechnicianUseCase hireTechnicianUseCase,
                                  AddNewInventoryItemUseCase addNewInventoryItemUseCase,
                                  IRepairJobRepository repairJobRepo,
                                  ITechnicianRepository technicianRepo,
                                  IAppointmentRepository appointmentRepo,
                                  RegisterShopOwnerUseCase registerShopOwnerUseCase,
                                  CheckInStandardVehicleUseCase checkInStandardVehicleUseCase,
                                  IShopOwnerRepository shopOwnerRepo) 
    {
        this.presenter = presenter;
        this.trackActiveJobsUseCase = trackActiveJobsUseCase;
        this.assignTechnicianUseCase = assignTechnicianUseCase;
        this.manageInventoryUseCase = manageInventoryUseCase;
        this.handleTowDispatchUseCase = handleTowDispatchUseCase;
        this.processTowRequestUseCase = processTowRequestUseCase;
        this.hireTechnicianUseCase = hireTechnicianUseCase;
        this.addNewInventoryItemUseCase = addNewInventoryItemUseCase;
        this.repairJobRepo = repairJobRepo;
        this.technicianRepo = technicianRepo;
        this.appointmentRepo = appointmentRepo;
        this.registerShopOwnerUseCase = registerShopOwnerUseCase;
        this.checkInStandardVehicleUseCase = checkInStandardVehicleUseCase;
        this.shopOwnerRepo = shopOwnerRepo;
        
    }

    public void startLoginMenu(Scanner scanner) {
        presenter.printHeader("SHOP OWNER LOGIN");
        presenter.printPrompt("Enter your Shop Owner ID (e.g., own_1234)");
        String ownerId = scanner.nextLine().trim();

        
        domain.actors.ShopOwner owner = shopOwnerRepo.findById(ownerId);
        if (owner == null) {
            presenter.displayErrorMessage("Login failed: Shop Owner not found in the system!");
            return; 
        }

        presenter.printPrompt("Enter your Shop ID (e.g., shp_5678)");
        String shopId = scanner.nextLine().trim();

       
        if (!owner.isAuthorizedFor(shopId)) {
            presenter.displayErrorMessage("Login failed: You are not authorized for this Shop ID!");
            return;
        }

        presenter.displaySuccessMessage("Login successful! Welcome to the AutoBro ERP System, " + owner.getName() + ".");
        showOwnerDashboard(scanner, ownerId, shopId);
    }


    public void startRegistrationFlow(Scanner scanner) {
        presenter.printHeader("NEW SHOP REGISTRATION");
        presenter.printPrompt("Enter your full name");
        String name = scanner.nextLine().trim();

        presenter.printPrompt("Enter your Shop Name");
        String shopName = scanner.nextLine().trim();

        presenter.printPrompt("Enter your Shop adress");
        String address = scanner.nextLine().trim();

        presenter.printPrompt("Enter your bussiness Email");
        String email = scanner.nextLine().trim();

        presenter.printPrompt("Enter your bussiness Phone Number");
        String phone = scanner.nextLine().trim();

        try {
            domain.actors.ShopOwner newOwner = registerShopOwnerUseCase.execute(name, shopName, address, email, phone);

            presenter.displaySuccessMessage("Shop created successfully!");
            presenter.displayInfoMessage("IMPORTANT: Your Owner ID is: " + newOwner.getId().getValue());
            presenter.displayInfoMessage("IMPORTANT: Your Shop ID is: " + newOwner.getShopId());
            presenter.displayInfoMessage("Please write these down. You need BOTH to log in.");
        } catch (Exception e) {
            presenter.displayErrorMessage(e.getMessage());
        }
    }

    private void showOwnerDashboard(Scanner scanner, String ownerId, String shopId) {
        boolean isDashboardActive = true;

        while (isDashboardActive) {
            presenter.printHeader("SHOP DASHBOARD - ERP MENU");
            presenter.printMenuOption(1, "Track Active Repair Jobs");
            presenter.printMenuOption(2, "Assign Technician to a Pending Job");
            presenter.printMenuOption(3, "Manage Inventory (Restock Parts)");
            presenter.printMenuOption(4, "View & Approve Tow Requests (Crash Scenarios)");
            presenter.printMenuOption(5, "Accept Arrived Tow Vehicle (Start Repair Job)");
            presenter.printMenuOption(6, "Hire/Add a New Technician to the Shop");
            presenter.printMenuOption(7, "Check-in Scheduled Appointments (Standard)");
            presenter.printMenuOption(0, "Log Out and Return to Main Menu");
            presenter.printPrompt("Select an action");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        handleTrackJobs(ownerId, shopId);
                        break;
                    case "2":
                        handleAssignTechnician(scanner, ownerId, shopId);
                        break;
                    case "3":
                        handleInventoryManagement(scanner);
                        break;
                    case "4":
                        handleTowDispatch(scanner, ownerId, shopId);
                        break;
                    case "5":
                        handleTowArrival(scanner, shopId);
                        break;
                    case "6":
                        handleHireTechnician(scanner, ownerId, shopId);
                        break;
                    case "7":
                        handleCheckInStandardAppointment(scanner, shopId);
                        break;
                    case "0":
                        presenter.displayInfoMessage("Logging out of Shop Dashboard...");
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

    private void handleTrackJobs(String ownerId, String shopId) {
        presenter.printHeader("ACTIVE REPAIR JOBS");
        List<RepairJob> activeJobs = trackActiveJobsUseCase.execute(ownerId, shopId);

        if (activeJobs.isEmpty()) {
            presenter.displayInfoMessage("No active repair jobs in your shop at the moment.");
            return;
        }

        for (RepairJob job : activeJobs) {
            System.out.printf("  - Job ID: %s | Vehicle: %s | Status: %s | Tech: %s\n",
                    job.getId().getValue(), job.getVehicleId().getValue(),
                    job.getStatus(), (job.getTechnicianId() != null ? job.getTechnicianId() : "Unassigned"));
        }
    }

    private void handleAssignTechnician(Scanner scanner, String ownerId, String shopId) {
        presenter.printHeader("ASSIGN TECHNICIAN TO JOB");

        // 1. Fetch & Select PENDING Jobs
        List<RepairJob> pendingJobs = repairJobRepo.findByShopId(shopId).stream()
                .filter(job -> job.getStatus() == RepairJobStatus.PENDING)
                .collect(Collectors.toList());

        if (pendingJobs.isEmpty()) {
            presenter.displayInfoMessage("There are no pending jobs waiting for a technician.");
            return;
        }

        presenter.displayInfoMessage("Step 1: Select a Pending Job:");
        for (int i = 0; i < pendingJobs.size(); i++) {
            System.out.printf("  [%d] Job ID: %s (Vehicle: %s | Reported Fault: %s)\n", (i + 1), pendingJobs.get(i).getId().getValue(),
                    pendingJobs.get(i).getVehicleId().getValue(), pendingJobs.get(i).getCustomerComplaint());
        }
        presenter.printPrompt("Enter the number");
        int jobIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedJobId = pendingJobs.get(jobIndex).getId().getValue();

        // 2. Fetch & Select AVAILABLE Technicians
        List<Technician> availableTechs = technicianRepo.findByShopId(shopId).stream()
                .filter(Technician::isAvailable)
                .collect(Collectors.toList());

        if (availableTechs.isEmpty()) {
            presenter.displayErrorMessage("No technicians are currently available in your shop!");
            return;
        }

        presenter.displayInfoMessage("\nStep 2: Select an Available Technician:");
        for (int i = 0; i < availableTechs.size(); i++) {
            System.out.printf("  [%d] %s (Expertise: %s)\n", (i + 1), availableTechs.get(i).getName(), availableTechs.get(i).getExpertise());
        }
        presenter.printPrompt("Enter the number");
        int techIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedTechId = availableTechs.get(techIndex).getId().getValue();

        // 3. Execute Assignment
        assignTechnicianUseCase.execute(ownerId, selectedJobId, selectedTechId);
        presenter.displaySuccessMessage("Technician successfully assigned to the repair job!");
    }

    private void handleTowDispatch(Scanner scanner, String ownerId, String shopId) {
        presenter.printHeader("APPROVE TOW REQUESTS");

        // Find SCHEDULED crash appointments
        List<Appointment> crashRequests = appointmentRepo.findByDate(java.time.LocalDateTime.now()).stream() // Simplified fetching
                .filter(appt -> appt.getShopId().getValue().equals(shopId) && appt.isCrashScenario() && appt.getStatus() == AppointmentStatus.SCHEDULED)
                .collect(Collectors.toList());

        if (crashRequests.isEmpty()) {
            presenter.displayInfoMessage("No pending tow truck requests at the moment.");
            return;
        }

        presenter.displayInfoMessage("Select a Crash Request to Dispatch Tow Truck:");
        for (int i = 0; i < crashRequests.size(); i++) {
            System.out.printf("  [%d] Vehicle: %s | Date: %s\n", (i + 1), crashRequests.get(i).getVehicleId().getValue(), crashRequests.get(i).getScheduledDate());
        }
        presenter.printPrompt("Enter the number");
        int apptIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedApptId = crashRequests.get(apptIndex).getId().getValue();

        handleTowDispatchUseCase.execute(ownerId, selectedApptId);
        presenter.displaySuccessMessage("Tow truck dispatched! Appointment confirmed.");
    }

    private void handleTowArrival(Scanner scanner, String shopId) {
        presenter.printHeader("ACCEPT ARRIVED TOW VEHICLE");

        // Find CONFIRMED crash appointments
        List<Appointment> arrivedVehicles = appointmentRepo.findByDate(java.time.LocalDateTime.now()).stream()
                .filter(appt -> appt.getShopId().getValue().equals(shopId) && appt.isCrashScenario() && appt.getStatus() == AppointmentStatus.CONFIRMED)
                .collect(Collectors.toList());

        if (arrivedVehicles.isEmpty()) {
            presenter.displayInfoMessage("No confirmed tow vehicles are waiting to be accepted.");
            return;
        }

        presenter.displayInfoMessage("Select the arrived vehicle:");
        for (int i = 0; i < arrivedVehicles.size(); i++) {
            System.out.printf("  [%d] Vehicle: %s\n", (i + 1), arrivedVehicles.get(i).getVehicleId().getValue());
        }
        presenter.printPrompt("Enter the number");
        int apptIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedApptId = arrivedVehicles.get(apptIndex).getId().getValue();

        presenter.printPrompt("Enter the Tow Truck Fee calculated by the driver ($)");
        double fee = Double.parseDouble(scanner.nextLine().trim());

        presenter.printPrompt("Enter visual damage details for the Expertise Report");
        String damageDetails = scanner.nextLine().trim();

        processTowRequestUseCase.execute(selectedApptId, fee, damageDetails);
        presenter.displaySuccessMessage("Vehicle accepted! A new Repair Job and Expertise Report have been created.");
    }

    private void handleHireTechnician(Scanner scanner, String ownerId, String shopId) {
        presenter.printHeader("HIRE NEW TECHNICIAN");
        presenter.printPrompt("Enter Technician Name");
        String techName = scanner.nextLine().trim();

        presenter.printPrompt("Enter Technician Expertise Area (e.g., Engine, Brakes)");
        String expertise = scanner.nextLine().trim();

        hireTechnicianUseCase.execute(ownerId, shopId, techName, expertise);
        presenter.displaySuccessMessage("Technician " + techName + " has been officially hired and added to the shop!");
    }

    private void handleInventoryManagement(Scanner scanner) {
            presenter.printHeader("INVENTORY MANAGEMENT");
            presenter.printPrompt("1. Add a Completely New Part");
            presenter.printPrompt("2. Restock/Update Existing Part");
            presenter.printPrompt("Select an option");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                // --- YENİ PARÇA EKLEME AKIŞI ---
                presenter.printPrompt("Enter the new part name (e.g., Spark Plug)");
                String name = scanner.nextLine().trim();

                presenter.printPrompt("Enter initial stock quantity");
                int quantity = Integer.parseInt(scanner.nextLine().trim());

                presenter.printPrompt("Enter the critical level of the part. If the part stock decreases above critical level, you will be notified.");
                int criticalLevel = Integer.parseInt(scanner.nextLine().trim());

                presenter.printPrompt("Enter unit price (e.g., 150.50)");
                double price = Double.parseDouble(scanner.nextLine().trim());

                try {
                    domain.entities.InventoryItem newItem = addNewInventoryItemUseCase.execute(name, quantity, criticalLevel,price);
                    presenter.displaySuccessMessage("New part added successfully! ID: " + newItem.getId().getValue());
                } catch (Exception e) {
                    presenter.displayErrorMessage("Failed to add part: " + e.getMessage());
                }

            } else if (choice.equals("2")) {
                presenter.printHeader("RESTOCK INVENTORY");
                // For brevity: Usually you'd list the inventory here.
                presenter.printPrompt("Enter the Inventory Item ID to restock (e.g., inv_1234)");
                String itemId = scanner.nextLine().trim();

                presenter.printPrompt("Enter the amount received from supplier");
                int amount = Integer.parseInt(scanner.nextLine().trim());

                manageInventoryUseCase.execute(itemId, amount);
                presenter.displaySuccessMessage("Inventory successfully updated!");

            } else {
                presenter.displayErrorMessage("Invalid option. Returning to dashboard.");
            }
    }

    private void handleCheckInStandardAppointment(Scanner scanner, String shopId) {
        presenter.printHeader("DAILY APPOINTMENTS (STANDARD)");

        // Sadece bu dükkana ait, SCHEDULED durumundaki ve Kaza OLMAYAN randevuları filtrele
        List<domain.entities.Appointment> dailyAppts = appointmentRepo.findAll().stream()
                .filter(a -> a.getShopId().getValue().equals(shopId))
                .filter(a -> !a.isCrashScenario())
                .filter(a -> a.getStatus() == domain.enums.AppointmentStatus.SCHEDULED)
                .collect(java.util.stream.Collectors.toList());

        if (dailyAppts.isEmpty()) {
            presenter.displayInfoMessage("No scheduled appointments waiting for check-in today.");
            return;
        }

        presenter.displayInfoMessage("Select an appointment to check-in the vehicle:");
        for (int i = 0; i < dailyAppts.size(); i++) {
            System.out.printf("  [%d] Date: %s | Vehicle: %s\n",
                    (i + 1),
                    dailyAppts.get(i).getScheduledDate().toString(),
                    dailyAppts.get(i).getVehicleId().getValue());
        }
        presenter.printPrompt("Enter the number");
        int apptIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String selectedApptId = dailyAppts.get(apptIndex).getId().getValue();

        // Main'den enjekte edeceğimiz UseCase'i çağırıyoruz
        checkInStandardVehicleUseCase.execute(selectedApptId);
        presenter.displaySuccessMessage("Vehicle checked in! A new PENDING Repair Job has been created for the technicians.");
    }
}