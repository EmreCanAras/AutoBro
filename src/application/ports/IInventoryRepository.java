package application.ports;

import domain.entities.InventoryItem;

import java.util.List;

public interface IInventoryRepository {

    InventoryItem findById(String id);

    boolean save(InventoryItem part);

    List<InventoryItem> findAll();
}
