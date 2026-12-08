package application.ports;
import domain.entities.Review;
import domain.valueobjects.ShopId;

import java.util.HashMap;

public interface IReviewRepository {
    boolean save(Review review);
    HashMap<String,Review> findReviewsByShop(ShopId shopID);
}
