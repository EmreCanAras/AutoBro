package domain.actors;


import domain.valueobjects.OwnerId;
import domain.valueobjects.ShopId;

public class ShopOwner {
    private final OwnerId id;
    private String name;
    private String email;
    private String phoneNumber;

    private final String shopId;

    public ShopOwner(String name, String email, String phoneNumber, String shopId) {
        id = new OwnerId();
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.shopId = shopId;
    }

    public ShopOwner(String id, String name, String email, String phoneNumber, String shopId) {
        this.id = new OwnerId(id);
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.shopId = shopId;
    }



    public boolean isAuthorizedFor(String targetShopId) {
        return this.shopId.equals(targetShopId);
    }


    public void updateContactInfo(String newEmail, String newPhone) {
        if (newEmail == null || !newEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid email format!");
        }
        this.email = newEmail;
        this.phoneNumber = newPhone;
    }


    public OwnerId getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getShopId() { return shopId; }

    @Override
    public String toString() {
        return "ShopOwner{" + "id=" + id.getValue() + ", name='" + name + '\'' + ", shopId='" + shopId + '\'' + '}';
    }


}