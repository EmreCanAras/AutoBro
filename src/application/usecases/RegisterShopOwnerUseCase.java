package application.usecases;

import application.ports.IShopOwnerRepository;
import application.ports.IShopRepository;
import domain.entities.Shop;
import domain.actors.ShopOwner;

public class RegisterShopOwnerUseCase {
    private final IShopOwnerRepository shopOwnerRepo;
    private final IShopRepository shopRepo;

    public RegisterShopOwnerUseCase(IShopOwnerRepository shopOwnerRepo, IShopRepository shopRepo) {
        this.shopOwnerRepo = shopOwnerRepo;
        this.shopRepo = shopRepo;
    }

    public ShopOwner execute(String ownerName, String shopName, String address, String email, String phoneNumber) {

        Shop newShop = new Shop(shopName, address, 1.0);
        shopRepo.save(newShop);


        ShopOwner newOwner = new ShopOwner(ownerName, email, phoneNumber, newShop.getId().toString());
        shopOwnerRepo.save(newOwner);

        return newOwner;
    }
}