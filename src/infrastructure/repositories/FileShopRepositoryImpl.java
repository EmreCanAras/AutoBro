package infrastructure.repositories;

import application.ports.IShopRepository;
import application.ports.ITechnicianRepository;
import domain.entities.Shop;
import domain.actors.Technician;
import domain.valueobjects.ShopId;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FileShopRepositoryImpl extends AbstractFileRepository<Shop, String> implements IShopRepository {

    public FileShopRepositoryImpl() {
        super("database/shops.txt");
    }

    private final ITechnicianRepository technicianRepository = new FileTechnicianRepositoryImpl();

    @Override
    protected Shop mapToEntity(String line) {
        String[] parts = line.split(DELIMITER, -1);

        // List mapping logic: Reconstruct Technician placeholders
        List<Technician> technicians = new ArrayList<>();
        if (parts.length > 5 && !parts[5].isEmpty()) {
            String[] techIds = parts[5].split(",");

            for(String techId : techIds) {
                Technician technician = technicianRepository.findById(techId);
                if (technician != null) {
                    technicians.add(technician);
                }
            }
        }

        return new Shop(
                new ShopId(parts[0].replace("\uFEFF", "").trim()),
                parts[1],
                parts[2],
                Double.parseDouble(parts[3]),
                Double.parseDouble(parts[4]),
                technicians
        );
    }

    @Override
    protected String mapToText(Shop shop) {
        // Collect only the IDs of technicians to store as a comma-separated string
        String techIds = shop.getTechnicians().stream()
                .map(t -> t.getId().getValue())
                .collect(Collectors.joining(","));

        return String.join(DELIMITER,
                shop.getId().getValue(),
                shop.getName(),
                shop.getAddress(),
                String.valueOf(shop.getBasePriceMultiplier()),
                String.valueOf(shop.getShopRating()),
                techIds);
    }

    @Override
    protected String getIdOf(Shop shop) {
        return shop.getId().getValue();
    }

    @Override
    public List<Shop> findAllShops() {
        return findAll();
    }

    @Override
    public Shop findShopById(String rawId) {
        return findById(rawId);
    }
}