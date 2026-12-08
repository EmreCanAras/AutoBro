package infrastructure.repositories;

import application.ports.ITechnicianRepository;
import domain.actors.Technician;
import domain.valueobjects.ShopId;
import domain.valueobjects.TechnicianId;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FileTechnicianRepositoryImpl extends AbstractFileRepository<Technician, String> implements ITechnicianRepository {

    public FileTechnicianRepositoryImpl() {
        super("database/technicians.txt");
    }

    @Override
    protected Technician mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);
        return new Technician(
                new TechnicianId(parts[0]),
                parts[1],
                parts[2],
                new ShopId(parts[3]),
                Boolean.parseBoolean(parts[4])
        );
    }

    @Override
    protected String mapToText(Technician t) {
        return String.join(DELIMITER,
                t.getId().getValue(),
                t.getName(),
                t.getExpertise(),
                t.getShopId().getValue(),
                String.valueOf(t.isAvailable()));
    }

    @Override
    protected String getIdOf(Technician t) {
        return t.getId().getValue();
    }


    @Override
    public List<Technician> findByShopId(String rawShopId) {
        List<Technician> technicians = findAll();
        List<Technician> result = new ArrayList<>();
        for(Technician t : technicians) {
            if(t.getShopId().getValue().equals(rawShopId)) {
                result.add(t);
            }
        }
        return result;
    }
}