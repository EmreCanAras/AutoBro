package infrastructure.repositories;

import application.ports.IShopOwnerRepository;
import domain.actors.ShopOwner;
import domain.valueobjects.OwnerId;
import domain.valueobjects.ShopId;

public class FileShopOwnerRepositoryImpl extends AbstractFileRepository<ShopOwner, String> implements IShopOwnerRepository {

    public FileShopOwnerRepositoryImpl() {
        super("database/shop_owners.txt");
    }

    @Override
    protected ShopOwner mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);
        return new ShopOwner(
                parts[0],
                parts[1],
                parts[2],
                parts[3],
                (new ShopId(parts[4])).toString()
        );
    }

    @Override
    protected String mapToText(ShopOwner owner) {
        return String.join(DELIMITER,
                owner.getId().getValue(),
                owner.getName(),
                owner.getEmail(),
                owner.getPhoneNumber(),
                owner.getShopId()
        );
    }

    @Override
    protected String getIdOf(ShopOwner owner) {
        return owner.getId().getValue();
    }
}