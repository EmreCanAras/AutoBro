package interfaceadapters.controllers;

import application.usecases.RegisterCustomerUseCase;
import interfaceadapters.presenters.ConsolePresenter;
import application.usecases.FindAvailableShopsUseCase;
import application.usecases.CreateAppointmentUseCase;
import application.usecases.RegisterVehicleUseCase;
// Note: We assume IVehicleRepository is injected or there's a GetCustomerVehiclesUseCase to fetch the list.
import domain.entities.Shop;
import domain.entities.Vehicle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import application.ports.ICustomerRepository;

public class CustomerCLIController {

    private final ConsolePresenter presenter;
    private final FindAvailableShopsUseCase findAvailableShopsUseCase;
    private final CreateAppointmentUseCase createAppointmentUseCase;
    private final RegisterVehicleUseCase registerVehicleUseCase;
    private final RegisterCustomerUseCase registerCustomerUseCase;
    private final ICustomerRepository customerRepo;

    // A mock method for the sake of the CLI logic to fetch user's vehicles.
    // In a real setup, this would be a GetCustomerVehiclesUseCase interacting with IVehicleRepository.
    private final application.ports.IVehicleRepository vehicleRepo;

    public CustomerCLIController(ConsolePresenter presenter,
            FindAvailableShopsUseCase findAvailableShopsUseCase,
            CreateAppointmentUseCase createAppointmentUseCase,
            RegisterVehicleUseCase registerVehicleUseCase,
            application.ports.IVehicleRepository vehicleRepo,
            RegisterCustomerUseCase registerCustomerUseCase,
            application.ports.ICustomerRepository customerRepo) { 
    	
		this.presenter = presenter;
		this.findAvailableShopsUseCase = findAvailableShopsUseCase;
		this.createAppointmentUseCase = createAppointmentUseCase;
		this.registerVehicleUseCase = registerVehicleUseCase;
		this.vehicleRepo = vehicleRepo;
		this.registerCustomerUseCase = registerCustomerUseCase;
		this.customerRepo = customerRepo;
}

    public void startLoginMenu(Scanner scanner) {
        presenter.printHeader("CUSTOMER LOGIN");
        presenter.printPrompt("Enter your Customer ID (e.g., cmr_1234)");
        String customerId = scanner.nextLine().trim();

        domain.actors.Customer customer = customerRepo.findById(customerId);
        if (customer == null) {
            presenter.displayErrorMessage("Login failed: Customer not found in the system!");
            return; 
        }

        presenter.displaySuccessMessage("Login successful! Welcome back, " + customer.getName() + ".");
        
        
        showCustomerDashboard(scanner, customerId);
    }


    public void startRegistrationFlow(Scanner scanner) {
        presenter.printHeader("NEW CUSTOMER REGISTRATION");
        presenter.printPrompt("Enter your full name");
        String name = scanner.nextLine().trim();

        presenter.printPrompt("Enter your phone number");
        String phone = scanner.nextLine().trim();

        presenter.printPrompt("Enter your email address");
        String email = scanner.nextLine().trim();

        try {
            domain.actors.Customer newCust = registerCustomerUseCase.execute(name, phone, email);

            // We should give the generated unique ID to the customer to use as login key
            presenter.displaySuccessMessage("Registration successful!");
            presenter.displayInfoMessage("IMPORTANT: Your Login ID is: " + newCust.getId().getValue());
            presenter.displayInfoMessage("Please write this ID down to log in.");
        } catch (Exception e) {
            presenter.displayErrorMessage(e.getMessage());
        }
    }

    private void showCustomerDashboard(Scanner scanner, String customerId) {
        boolean isDashboardActive = true;

        while (isDashboardActive) {
            presenter.printHeader("CUSTOMER DASHBOARD");
            presenter.printMenuOption(1, "Register a New Vehicle");  // YENİ EKLENDİ!
            presenter.printMenuOption(2, "Find a Shop and Book an Appointment");
            presenter.printMenuOption(3, "EMERGENCY: Request Tow Truck (Crash Scenario)");
            presenter.printMenuOption(0, "Log Out and Return to Main Menu");
            presenter.printPrompt("Select an action");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        handleRegisterVehicle(scanner, customerId);
                        break;
                    case "2":
                        handleFindAndBookFlow(scanner, customerId);
                        break;
                    case "3":
                        handleEmergencyTowRequest(scanner, customerId);
                        break;
                    case "0":
                        isDashboardActive = false;
                        break;
                    default:
                        presenter.displayErrorMessage("Invalid selection.");
                }

            } catch (Exception e) {
                
                e.printStackTrace();
                presenter.displayErrorMessage(e.getMessage());
            }
        }
    }


    private void handleRegisterVehicle(Scanner scanner, String customerId) {
        presenter.printHeader("REGISTER NEW VEHICLE");
        presenter.printPrompt("Enter the License Plate (e.g., 35 ABC 123)");
        String plate = scanner.nextLine().trim();

        presenter.printPrompt("Enter the Brand/Model (e.g., Ford Focus)");
        String brand = scanner.nextLine().trim();

     
        domain.entities.Vehicle newVehicle = registerVehicleUseCase.execute(customerId, plate, brand);
        
        presenter.displaySuccessMessage("Vehicle registered successfully! You can now use it for bookings.");
        
        presenter.displayInfoMessage("IMPORTANT: Your Vehicle ID is: " + newVehicle.getId().getValue());
    }

    //
    private void handleFindAndBookFlow(Scanner scanner, String customerId) {
        presenter.printHeader("FIND SHOP & BOOK APPOINTMENT");


        presenter.printPrompt("Step 1: Enter the fault type needed (e.g., Engine, Brakes)");
        String faultGroup = scanner.nextLine().trim();
        presenter.printPrompt("Enter a detailed description of the problem (e.g., Loud noises, Wheels shaking)");
        String complaint = scanner.nextLine().trim();
        List<Shop> availableShops = findAvailableShopsUseCase.execute(faultGroup, FindAvailableShopsUseCase.SortCriteria.PRICE_ASCENDING);

        if (availableShops.isEmpty()) {
            presenter.displayInfoMessage("No shops currently have available technicians for: " + faultGroup);
            return;
        }

        presenter.displaySuccessMessage("Found " + availableShops.size() + " available shop(s):");
        for (Shop shop : availableShops) {
            System.out.printf("  - Shop ID: %s | Name: %s | Rating: %.1f\n",
                    shop.getId().getValue(), shop.getName(), shop.getShopRating());
        }

        presenter.printPrompt("\nStep 2: Enter the Shop ID you want to book (or type 'cancel')");
        String shopId = scanner.nextLine().trim();
        if (shopId.equalsIgnoreCase("cancel")) return;

        // Customer selects car
        List<Vehicle> myVehicles = vehicleRepo.findByCustomerId(customerId);
        if (myVehicles.isEmpty()) {
            presenter.displayErrorMessage("You have no registered vehicles! Please register a vehicle from the main menu first.");
            return;
        }

        presenter.displayInfoMessage("Step 3: Select your vehicle:");
        for (int i = 0; i < myVehicles.size(); i++) {
            System.out.printf("  [%d] %s - %s\n", (i + 1), myVehicles.get(i).getPlate(), myVehicles.get(i).getBrand());
        }
        presenter.printPrompt("Enter the number of the vehicle");

        int vehicleIndex;
        try {
            vehicleIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (vehicleIndex < 0 || vehicleIndex >= myVehicles.size()) throw new Exception();
        } catch (Exception e) {
            presenter.displayErrorMessage("Invalid selection. Booking cancelled.");
            return;
        }

        // take the vehicle ID of the selected vehicle
        String selectedVehicleId = myVehicles.get(vehicleIndex).getId().getValue();

        presenter.printPrompt("Step 4: Enter Date and Time (Format: YYYY-MM-DD HH:MM)");
        String dateString = scanner.nextLine().trim();
        LocalDateTime appointmentDate = parseDateSafely(dateString);
        if (appointmentDate == null) return;

        createAppointmentUseCase.execute(customerId, shopId, selectedVehicleId, complaint, appointmentDate, false);
        presenter.displaySuccessMessage("Appointment successfully booked!");
    }

    /**
     * Direct flow for emergency situations.
     * Skips the search phase for faster dispatch.
     */
    private void handleEmergencyTowRequest(Scanner scanner, String customerId) {
        presenter.printHeader("EMERGENCY TOW REQUEST");
        presenter.displayInfoMessage("Please provide details for immediate tow dispatch.");

        presenter.printPrompt("Enter a brief description of the problem.");
        String description = scanner.nextLine().trim();

        presenter.printPrompt("Enter your Vehicle ID (e.g., veh_1234)");
        String vehicleId = scanner.nextLine().trim();

        presenter.printPrompt("Enter the target Shop ID to tow to (e.g., shp_5678)");
        String shopId = scanner.nextLine().trim();

        presenter.printPrompt("Enter Current Date and Time (Format: YYYY-MM-DD HH:MM)");
        String dateString = scanner.nextLine().trim();

        LocalDateTime crashDate = parseDateSafely(dateString);
        if (crashDate == null) return; // Date was invalid

        // Execute the booking Use Case (isCrash = true)
        createAppointmentUseCase.execute(customerId, shopId, vehicleId, description, crashDate, true);
        presenter.displaySuccessMessage("Emergency tow request sent! A truck will be dispatched shortly.");
    }

    /**
     * Helper method to centralize the date parsing logic and try-catch block.
     * @return LocalDateTime if valid, null if invalid.
     */
    private LocalDateTime parseDateSafely(String dateString) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return LocalDateTime.parse(dateString, formatter);
        } catch (DateTimeParseException e) {
            presenter.displayErrorMessage("Invalid date format. Please use exactly YYYY-MM-DD HH:MM.");
            return null;
        }
    }
}