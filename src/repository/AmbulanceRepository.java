package repository;

import model.Ambulance;
import model.AmbulanceStatus;
import java.util.List;

/* Stores ambulances in ambulances.csv */
public class AmbulanceRepository extends Repository<Ambulance> {
    public AmbulanceRepository(String filePath) {
        super(filePath);
    }

    /* Every available ambulance */
    public List<Ambulance> findAvailable() {
        return findWhere(Ambulance::isAvailable);
    }

    @Override
    protected String getId(Ambulance ambulance) {
        return ambulance.getAmbulanceID();
    }

    @Override
    protected String header() {
        return "ambulanceID,registrationNumber,status";
    }

    @Override
    protected Ambulance fromCsv(String[] f) {
        return new Ambulance(f[0], f[1], AmbulanceStatus.valueOf(f[2]));
    }

    @Override
    protected String[] toCsv(Ambulance a) {
        return new String[] {a.getAmbulanceID(), a.getRegistrationNumber(), a.getStatus().name()};
    }
}
