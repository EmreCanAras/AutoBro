package application.ports;

import domain.entities.Shop;
import java.util.List;

public interface IShopRepository {
    boolean save(Shop shop);
    List<Shop> findAllShops();
    Shop findShopById(String rawShopId);
}
