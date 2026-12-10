package repository;

import model.Emergency;
import model.Hospital;
import model.HospitalTransfer;
import model.Patient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/* Stores hospital transfers in transfers.csv */
public class TransferRepository extends Repository<HospitalTransfer> {
    private final Function<String, Emergency> findEmergency;
    private final Function<String, Hospital> findHospital;
    private final Function<String, Patient> findPatient;

    public TransferRepository(String filePath, Function<String, Emergency> findEmergency, Function<String, Hospital> findHospital, Function<String, Patient> findPatient) {
        super(filePath);
        this.findEmergency = findEmergency;
        this.findHospital = findHospital;
        this.findPatient = findPatient;
    }

    /* The transfers made for one emergency */
    public List<HospitalTransfer> findByIncidentId(String incidentID) {
        return findWhere(t -> t.getEmergency().getIncidentID().equals(incidentID));
    }

    @Override
    protected String getId(HospitalTransfer transfer) {
        return transfer.getTransferID();
    }

    @Override
    protected String header() {
        return "transferID,incidentID,hospitalID,transferDateTime,patientIDs";
    }

    @Override
    protected HospitalTransfer fromCsv(String[] f) {
        Emergency emergency = findEmergency.apply(f[1]);
        Hospital hospital = findHospital.apply(f[2]);
        if (emergency == null || hospital == null) {
            throw new IllegalArgumentException("unknown emergency or hospital");
        }
        List<Patient> patients = new ArrayList<>();
        for (String patientID : f[4].split(";")) {
            Patient patient = findPatient.apply(patientID);
            if (patient != null) {
                patients.add(patient);
            }
        }
        LocalDateTime time = f[3].isBlank() ? null : LocalDateTime.parse(f[3]);
        return new HospitalTransfer(f[0], time, emergency, hospital, patients);
    }

    @Override
    protected String[] toCsv(HospitalTransfer t) {
        List<String> patientIDs = new ArrayList<>();
        for (Patient p : t.getPatients()) {
            patientIDs.add(p.getPatientID());
        }
        String time = t.getTransferDateTime() == null ? "" : t.getTransferDateTime().toString();
        return new String[] {t.getTransferID(), t.getEmergency().getIncidentID(), t.getHospital().getHospitalID(), time, String.join(";", patientIDs)};
    }
}