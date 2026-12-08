package interfaceadapters.controllers;

import interfaceadapters.presenters.ConsolePresenter;
import java.util.Scanner;

/**
 * Controller: The main entry point and router for the CLI application.
 * Handles both user authentication (Login) and registration (Sign Up) flows.
 */
public class MainController {

    private final ConsolePresenter presenter;
    private final Scanner scanner;

    // Sub-controllers for handling specific actor workflows
    private final CustomerCLIController customerController;
    private final ShopOwnerCLIController shopOwnerController;
    private final TechnicianCLIController technicianController;

    // Constructor Injection
    public MainController(ConsolePresenter presenter,
                          CustomerCLIController customerController,
                          ShopOwnerCLIController shopOwnerController,
                          TechnicianCLIController technicianController) {
        this.presenter = presenter;
        this.scanner = new Scanner(System.in);
        this.customerController = customerController;
        this.shopOwnerController = shopOwnerController;
        this.technicianController = technicianController;
    }

    /**
     * Starts the main infinite loop of the AUTOBRO application.
     */
    public void startApplication() {
        boolean isRunning = true;

        while (isRunning) {
            presenter.printHeader("AUTOBRO SYSTEM - WELCOME");
            presenter.printMenuOption(1, "Login to Existing Account");
            presenter.printMenuOption(2, "Sign Up (Create New Account)");
            presenter.printMenuOption(0, "Exit System");
            presenter.printPrompt("Please select an option");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleLoginFlow();
                    break;
                case "2":
                    handleSignUpFlow();
                    break;
                case "0":
                    presenter.displayInfoMessage("Exiting AUTOBRO system. Goodbye!");
                    isRunning = false;
                    break;
                default:
                    presenter.displayErrorMessage("Invalid choice. Please enter 1, 2, or 0.");
            }
        }
    }

    /**
     * Routes the user to the appropriate controller for Login.
     */
    private void handleLoginFlow() {
        presenter.printHeader("LOGIN OPTIONS");
        presenter.printMenuOption(1, "Login as Customer");
        presenter.printMenuOption(2, "Login as Shop Owner");
        presenter.printMenuOption(3, "Login as Technician");
        presenter.printMenuOption(9, "Go Back");
        presenter.printPrompt("Select your role");

        String roleChoice = scanner.nextLine().trim();

        switch (roleChoice) {
            case "1":
                customerController.startLoginMenu(scanner);
                break;
            case "2":
                shopOwnerController.startLoginMenu(scanner);
                break;
            case "3":
                technicianController.startLoginMenu(scanner);
                break;
            case "9":
                // Returns to the main menu automatically
                break;
            default:
                presenter.displayErrorMessage("Invalid role selection.");
        }
    }

    /**
     * Routes the user to the appropriate controller for Sign Up.
     * Note: Technicians are hired by Shop Owners, so they cannot sign up themselves.
     */
    private void handleSignUpFlow() {
        presenter.printHeader("SIGN UP OPTIONS");
        presenter.printMenuOption(1, "Register as a New Customer");
        presenter.printMenuOption(2, "Register a New Auto Shop");
        presenter.printMenuOption(9, "Go Back");
        presenter.printPrompt("Select account type");

        String regChoice = scanner.nextLine().trim();

        switch (regChoice) {
            case "1":
                customerController.startRegistrationFlow(scanner);
                break;
            case "2":
                shopOwnerController.startRegistrationFlow(scanner);
                break;
            case "9":
                // Returns to the main menu automatically
                break;
            default:
                presenter.displayErrorMessage("Invalid selection.");
        }
    }
}