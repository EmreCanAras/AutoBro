package test;

import application.usecases.HireTechnicianUseCase;
import application.usecases.RegisterShopOwnerUseCase;
import domain.actors.ShopOwner;
import domain.actors.Technician;
import infrastructure.repositories.FileShopOwnerRepositoryImpl;
import infrastructure.repositories.FileShopRepositoryImpl;
import infrastructure.repositories.FileTechnicianRepositoryImpl;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Utility script to seed the AUTOBRO system with pre-defined shops and technicians.
 * It reads everything entirely from the text file for a clean, data-driven approach.
 */
public class ShopDataSeeder {

    public static void main(String[] args) {

        // 1. Initialize the required repositories
        FileShopOwnerRepositoryImpl shopOwnerRepo = new FileShopOwnerRepositoryImpl();
        FileShopRepositoryImpl shopRepo = new FileShopRepositoryImpl();
        FileTechnicianRepositoryImpl technicianRepo = new FileTechnicianRepositoryImpl();

        // 2. Initialize the Use Cases
        RegisterShopOwnerUseCase registerShopOwnerUseCase = new RegisterShopOwnerUseCase(shopOwnerRepo, shopRepo);
        HireTechnicianUseCase hireTechnicianUseCase = new HireTechnicianUseCase(shopOwnerRepo, shopRepo, technicianRepo);

        // 3. Define the path to your text file
        String filePath = "shops_data.txt"; 

        System.out.println("Starting Shop and Technician Data Seeder...");
        System.out.println("Reading from: " + filePath + "\n");

        int shopCount = 0;
        int techCount = 0;
        
        // State tracking variable to link technicians to the correct shop
        ShopOwner currentOwner = null;

        // 4. Read and process the text file line by line
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; // Skip empty lines
                }

                String[] parts = line.split(",");
                String recordType = parts[0].trim().toUpperCase();
                
                if (recordType.equals("SHOP") && parts.length == 6) {
                    // Expected format: SHOP, OwnerName, ShopName, Address, Email, Phone
                    String ownerName = parts[1].trim();
                    String shopName = parts[2].trim();
                    String address = parts[3].trim();
                    String email = parts[4].trim();
                    String phone = parts[5].trim();

                    try {
                        currentOwner = registerShopOwnerUseCase.execute(ownerName, shopName, address, email, phone);
                        
                        System.out.println("--------------------------------------------------");
                        System.out.println("[SUCCESS] Created Shop: " + shopName);
                        System.out.println("          -> Owner ID : " + currentOwner.getId().getValue());
                        System.out.println("          -> Shop ID  : " + currentOwner.getShopId());
                        System.out.println("          -> Technicians:");
                        shopCount++;
                    } catch (Exception e) {
                        System.err.println("[ERROR] Failed to register shop: " + shopName + ". Reason: " + e.getMessage());
                        currentOwner = null; // Reset on failure so we don't attach techs to a failed shop
                    }
                } 
                else if (recordType.equals("TECH") && parts.length == 3) {
                    // Expected format: TECH, TechnicianName, Expertise
                    if (currentOwner == null) {
                        System.err.println("[WARNING] Found TECH record but no valid Shop is active. Skipping.");
                        continue;
                    }

                    String techName = parts[1].trim();
                    String expertise = parts[2].trim();

                    try {
                        Technician newTech = hireTechnicianUseCase.execute(
                                currentOwner.getId().getValue(), 
                                currentOwner.getShopId(), 
                                techName, 
                                expertise
                        );
                        System.out.println("             + " + newTech.getName() + " (" + newTech.getExpertise() + ") - Tech ID: " + newTech.getId().getValue());
                        techCount++;
                    } catch (Exception e) {
                        System.err.println("[ERROR] Failed to hire technician: " + techName + ". Reason: " + e.getMessage());
                    }
                }
                else {
                    System.err.println("[WARNING] Invalid line format (Skipping): " + line);
                }
            }
            
            System.out.println("\n--------------------------------------------------");
            System.out.println("Seeding complete! Successfully added " + shopCount + " shops and " + techCount + " technicians.");

        } catch (IOException e) {
            System.err.println("[CRITICAL ERROR] Could not read the file: " + filePath);
            e.printStackTrace();
        }
    }
}