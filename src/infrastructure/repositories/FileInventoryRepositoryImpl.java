package infrastructure.repositories;

import application.ports.IInventoryRepository;
import domain.entities.InventoryItem;
import domain.valueobjects.InventoryItemId;

public class FileInventoryRepositoryImpl extends AbstractFileRepository<InventoryItem, String> implements IInventoryRepository {

    public FileInventoryRepositoryImpl() {
        super("database/inventory.txt");
    }

    @Override
    protected InventoryItem mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);
        return new InventoryItem(
                new InventoryItemId(parts[0]),
                parts[1],
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]),
                Double.parseDouble(parts[4])
        );
    }

    @Override
    protected String mapToText(InventoryItem item) {
        return String.join(DELIMITER,
                item.getId().getValue(),
                item.getName(),
                String.valueOf(item.getStockQuantity()),
                String.valueOf(item.getCriticalLevel()),
                String.valueOf(item.getUnitPrice()))
                ;
    }

    @Override
    protected String getIdOf(InventoryItem item) {
        return item.getId().getValue();
    }

}