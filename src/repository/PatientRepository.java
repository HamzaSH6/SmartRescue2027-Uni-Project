package repository;

import model.MedicalSpecialty;
import model.Patient;
import java.util.List;

/* Stores patients in patients.csv */
public class PatientRepository extends Repository<Patient> {

    public PatientRepository(String filePath) {
        super(filePath);
    }

    /* Every patient belongs to one emergency */
    public List<Patient> findByIncidentId(String incidentID) {
        return findWhere(p -> p.getIncidentID().equals(incidentID));
    }

    @Override
    protected String getId(Patient patient) {
        return patient.getPatientID();
    }

    @Override
    protected String header() {
        return "patientID,incidentID,name,age,condition,requiredSpecialty";
    }

    @Override
    protected Patient fromCsv(String[] f) {
        return new Patient(f[0], f[1], f[2], Integer.parseInt(f[3]), f[4], MedicalSpecialty.valueOf(f[5]));
    }

    @Override
    protected String[] toCsv(Patient p) {
        return new String[] {p.getPatientID(), p.getIncidentID(), p.getName(), String.valueOf(p.getAge()), p.getCondition(), p.getRequiredSpecialty().name()};
    }
}