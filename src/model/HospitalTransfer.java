package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import exception.SCERSException;

/* Records Patient Transfer from emergency to a Hospital */
public class HospitalTransfer {
    private String transferID;
    private LocalDateTime transferDateTime;
    private Emergency emergency;
    private Hospital hospital;
    private List<Patient> patients;

    public HospitalTransfer(String transferID, Emergency emergency, Hospital hospital, List<Patient> patients) {
        if (patients == null || patients.isEmpty()) {
            throw new IllegalArgumentException("A transfer must carry at least one patient");
        }
        this.transferID = transferID;
        this.emergency = emergency;
        this.hospital = hospital;
        this.patients = new ArrayList<>(patients);
    }

    /* Used when loading a saved Transfer */
    public HospitalTransfer(String transferID, LocalDateTime transferDateTime, Emergency emergency, Hospital hospital, List<Patient> patients) {
        this(transferID, emergency, hospital, patients);
        this.transferDateTime = transferDateTime;
    }

    /* Means the patients have arrived and the hospital takes them and the time is recorded */
    public void confirmTransfer() throws SCERSException {
        if (isConfirmed()) {
            throw new SCERSException("Transfer " + transferID + " is already confirmed");
        }
        hospital.admitPatients(patients.size());
        transferDateTime = LocalDateTime.now();
    }

    public boolean isConfirmed() {
        return transferDateTime != null;
    }

    public String getTransferID() {
        return transferID;
    }
    public LocalDateTime getTransferDateTime() {
        return transferDateTime;
    }
    public Emergency getEmergency() {
        return emergency;
    }
    public Hospital getHospital() {
        return hospital;
    }
    public List<Patient> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    @Override
    public String toString() {
        return transferID + ": " + patients.size() + " patient(s) from " + emergency.getIncidentID() + " to " + hospital.getName();
    }
}
