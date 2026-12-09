package repository;

import model.Ambulance;
import model.Emergency;
import model.EmergencyReporter;
import model.EmergencyStatus;
import model.Location;
import model.Patient;
import model.Severity;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

/* Stores emergencies in emergencies.csv */
public class EmergencyRepository extends Repository<Emergency> {
    private final Function<String, Ambulance> findAmbulance;
    private final Function<String, List<Patient>> findPatients;

    public EmergencyRepository(String filePath, Function<String, Ambulance> findAmbulance, Function<String, List<Patient>> findPatients) {
        super(filePath);
        this.findAmbulance = findAmbulance;
        this.findPatients = findPatients;
    }

    /* Every emergency with this status */
    public List<Emergency> findByStatus(EmergencyStatus status) {
        return findWhere(e -> e.getStatus() == status);
    }

    @Override
    protected String getId(Emergency emergency) {
        return emergency.getIncidentID();
    }

    @Override
    protected String header() {
        return "incidentID,dateTime,type,severity,numberOfPatients,description,status," + "address,latitude,longitude,reporterName,reporterPhone,ambulanceID";
    }

    @Override
    protected Emergency fromCsv(String[] f) {
        Location location = new Location(f[7], Double.parseDouble(f[8]), Double.parseDouble(f[9]));
        EmergencyReporter reporter = new EmergencyReporter(f[10], f[11]);
        Emergency emergency = new Emergency(f[0], LocalDateTime.parse(f[1]), f[2], Severity.valueOf(f[3]), Integer.parseInt(f[4]), f[5], EmergencyStatus.valueOf(f[6]), location, reporter);
        if (!f[12].isBlank()) {
            emergency.setAmbulance(findAmbulance.apply(f[12]));
        }
        for (Patient patient : findPatients.apply(emergency.getIncidentID())) {
            emergency.addPatient(patient);
        }
        return emergency;
    }

    @Override
    protected String[] toCsv(Emergency e) {
        Location l = e.getLocation();
        String ambulanceID = e.getAmbulance() == null ? "" : e.getAmbulance().getAmbulanceID();
        return new String[] {e.getIncidentID(), e.getDateTime().toString(), e.getType(), e.getSeverity().name(), String.valueOf(e.getNumberOfPatients()), e.getDescription(), e.getStatus().name(), l.getAddress(), String.valueOf(l.getLatitude()), String.valueOf(l.getLongitude()), e.getReporter().getName(), e.getReporter().getPhone(), ambulanceID};
    }
}