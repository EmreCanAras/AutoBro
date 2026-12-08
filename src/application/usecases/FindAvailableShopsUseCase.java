package application.usecases;

import application.ports.IShopRepository;
import domain.entities.Shop;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Use Case: Finds available shops based on the fault group and sort criteria.
 */
public class FindAvailableShopsUseCase {

    private final IShopRepository shopRepo;

    public FindAvailableShopsUseCase(IShopRepository shopRepo) {
        this.shopRepo = shopRepo;
    }

    // Sıralama seçenekleri için tip güvenli Enum
    public enum SortCriteria {
        PRICE_ASCENDING,
        RATING_DESCENDING
    }

    /**
     * @param faultGroup given fault group
     * @param sortBy sort criteria of the customer
     */
    public List<Shop> execute(String faultGroup, SortCriteria sortBy) {

        if (faultGroup == null || faultGroup.trim().isEmpty()) {
            throw new IllegalArgumentException("Fault group cannot be empty!");
        }

        List<Shop> allShops = shopRepo.findAllShops();

        // filter the shops
        List<Shop> availableShops = allShops.stream()
                .filter(shop -> !shop.getAvailableTechnicians(faultGroup).isEmpty())
                .collect(Collectors.toList());

        if (availableShops.isEmpty()) {
            throw new RuntimeException("Could not find any shop with available technicians for the given fault group.");
        }

        // sort
        sortShops(availableShops, sortBy);

        return availableShops;
    }

    private void sortShops(List<Shop> shops, SortCriteria criteria) {
        switch (criteria) {
            case PRICE_ASCENDING:
                shops.sort(Comparator.comparingDouble(Shop::getBasePriceMultiplier));
                break;
            case RATING_DESCENDING:
                // the highest rating will be on top
                shops.sort(Comparator.comparingDouble(Shop::getShopRating).reversed());
                break;
        }
    }
}