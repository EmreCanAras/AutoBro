package test;
import interfaceadapters.presenters.ConsolePresenter;
import interfaceadapters.controllers.*;
import application.usecases.*;
import infrastructure.repositories.*;

/**
 * The Composition Root of the AUTOBRO application.
 * This is where all dependencies are instantiated and wired together.
 */
public class main {

    public static void main(String[] args) {

        // =========================================================================
        // 1. PRESENTERS (Arayüz Çıktı Formatlayıcıları)
        // =========================================================================
        ConsolePresenter presenter = new ConsolePresenter();

        // =========================================================================
        // 2. REPOSITORIES (Altyapı - Veri Tabanı Bağlantıları)
        // =========================================================================
        FileCustomerRepositoryImpl customerRepo = new FileCustomerRepositoryImpl();
        FileTechnicianRepositoryImpl technicianRepo = new FileTechnicianRepositoryImpl();
        FileVehicleRepositoryImpl vehicleRepo = new FileVehicleRepositoryImpl();
        FileShopRepositoryImpl shopRepo = new FileShopRepositoryImpl();
        FileShopOwnerRepositoryImpl shopOwnerRepo = new FileShopOwnerRepositoryImpl();
        FileRepairJobRepositoryImpl repairJobRepo = new FileRepairJobRepositoryImpl();
        FileInventoryRepositoryImpl inventoryRepo = new FileInventoryRepositoryImpl();
        FileAppointmentRepositoryImpl appointmentRepo = new FileAppointmentRepositoryImpl();
        FileInvoiceRepositoryImpl invoiceRepo = new FileInvoiceRepositoryImpl();


        // Sistemi ilk kez başlatırken eğer dükkan veya envanter boşsa, buraya mock veri ekleyebilirsin:
        // System.out.println("Sistem başlatılıyor, veritabanı kontrol ediliyor...");

        // =========================================================================
        // 3. USE CASES (Application - İş Kuralları Motorları)
        // =========================================================================

        // Müşteri Use Case'leri
        RegisterVehicleUseCase registerVehicleUseCase = new RegisterVehicleUseCase(vehicleRepo, customerRepo);
        FindAvailableShopsUseCase findAvailableShopsUseCase = new FindAvailableShopsUseCase(shopRepo);
        CreateAppointmentUseCase createAppointmentUseCase = new CreateAppointmentUseCase(appointmentRepo, shopRepo,customerRepo, vehicleRepo);
        RegisterCustomerUseCase registerCustomerUseCase = new RegisterCustomerUseCase(customerRepo);

        // Dükkan Sahibi Use Case'leri
        TrackActiveJobsUseCase trackActiveJobsUseCase = new TrackActiveJobsUseCase(repairJobRepo, shopOwnerRepo);
        AssignTechnicianUseCase assignTechnicianUseCase = new AssignTechnicianUseCase(repairJobRepo, technicianRepo, shopOwnerRepo);
        ManageInventoryUseCase manageInventoryUseCase = new ManageInventoryUseCase(inventoryRepo);
        HireTechnicianUseCase hireTechnicianUseCase = new HireTechnicianUseCase(shopOwnerRepo, shopRepo, technicianRepo);
        HandleTowDispatchUseCase handleTowDispatchUseCase = new HandleTowDispatchUseCase(appointmentRepo, shopOwnerRepo); // (Appointment Repo eklendiğinde açılır)
        ProcessTowRequestUseCase processTowRequestUseCase = new ProcessTowRequestUseCase(appointmentRepo, repairJobRepo);
        RegisterShopOwnerUseCase registerShopOwnerUseCase = new RegisterShopOwnerUseCase(shopOwnerRepo, shopRepo);
        CheckInStandardVehicleUseCase checkInStandardVehicleUseCase = new CheckInStandardVehicleUseCase(appointmentRepo, repairJobRepo);
        AddNewInventoryItemUseCase addNewInventoryItemUseCase = new AddNewInventoryItemUseCase(inventoryRepo);

        // Teknisyen Use Case'leri
        ProcessRepairJobUseCase processRepairJobUseCase = new ProcessRepairJobUseCase(repairJobRepo, inventoryRepo);
        CompleteJobAndGenerateInvoiceUseCase completeJobAndGenerateInvoiceUseCase = new CompleteJobAndGenerateInvoiceUseCase(repairJobRepo, invoiceRepo); // (Invoice Repo eklendiğinde açılır)

        // =========================================================================
        // 4. CONTROLLERS (Arayüz Girdileri - Aktör Menüleri)
        // =========================================================================
        CustomerCLIController customerController = new CustomerCLIController(
                presenter,
                findAvailableShopsUseCase,
                createAppointmentUseCase,
                registerVehicleUseCase,
                vehicleRepo,
                registerCustomerUseCase,
                customerRepo
        );

        ShopOwnerCLIController shopOwnerController = new ShopOwnerCLIController(
                presenter,
                trackActiveJobsUseCase,
                assignTechnicianUseCase,
                manageInventoryUseCase,
                handleTowDispatchUseCase,
                processTowRequestUseCase,
                hireTechnicianUseCase,
                addNewInventoryItemUseCase,
                repairJobRepo,
                technicianRepo,
                appointmentRepo,
                registerShopOwnerUseCase,
                checkInStandardVehicleUseCase,
                shopOwnerRepo
        );

        TechnicianCLIController technicianController = new TechnicianCLIController(
                presenter,
                processRepairJobUseCase,
                completeJobAndGenerateInvoiceUseCase,
                repairJobRepo,
                inventoryRepo,
                technicianRepo
        );

        // =========================================================================
        // 5. MAIN ROUTER & APP START (Ana Yönlendirici ve Uygulama Başlatma)
        // =========================================================================
        MainController mainController = new MainController(
                presenter,
                customerController,
                shopOwnerController,
                technicianController
        );

        // Ve sihir başlıyor... Sonsuz döngüyü tetikliyoruz!
        mainController.startApplication();
    }
}