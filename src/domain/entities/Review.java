package domain.entities;
import java.util.Date;

public class Review {
    private String customerID;
    private String shopID;
    private String reviewText;
    private double rating;
    private Date date;

    public Review(String customerID, String shopID, String reviewText, double rating, Date date){
        this.customerID = customerID;
        this.shopID = shopID;
        this.reviewText = reviewText;
        this.rating = rating;
        this.date = date;
    }
}
