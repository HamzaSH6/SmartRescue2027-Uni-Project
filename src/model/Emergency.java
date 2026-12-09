package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import exception.SCERSException;

/* An Emergency Incident that is composed of a location and one or more Patients and is reported by an EmergencyReporter */
public class Emergency {
    private String incidentID;
    private LocalDateTime dateTime;
    private String type;
    private Severity severity;
    private int numberOfPatients;
    private String description;
    private EmergencyStatus status;
    private Location location;
    private List<Patient> patients = new ArrayList<>();
    private EmergencyReporter reporter;
    private Ambulance ambulance;

    /* Creates a newly reported emergency, time is now and status is REPORTED */
    public Emergency(String incidentID, String type, Severity severity, int numberOfPatients, String description, Location location, EmergencyReporter reporter) {
        this(incidentID, LocalDateTime.now(), type, severity, numberOfPatients, description, EmergencyStatus.REPORTED, location, reporter);
    }

    /* Used when loading a saved emergency */
    public Emergency(String incidentID, LocalDateTime dateTime, String type, Severity severity, int numberOfPatients, String description, EmergencyStatus status, Location location, EmergencyReporter reporter) {
        if (numberOfPatients < 1) {
            throw new IllegalArgumentException("An emergency must have at least one patient");
        }
        this.incidentID = incidentID;
        this.dateTime = dateTime;
        this.type = type;
        this.severity = severity;
        this.numberOfPatients = numberOfPatients;
        this.description = description;
        this.status = status;
        this.location = location;
        this.reporter = reporter;
    }

    /* The operator verifies the report */
    public void verify() throws SCERSException {
        updateStatus(EmergencyStatus.VERIFIED);
    }

    /* The operator assigns an ambulance to a verified emergency */
    public void assignAmbulance(Ambulance ambulance) throws SCERSException {
        if (status != EmergencyStatus.VERIFIED) {
            throw new SCERSException("Only a verified emergency can have an ambulance assigned");
        }
        if (this.ambulance != null) {
            throw new SCERSException("Emergency " + incidentID + " already has an ambulance");
        }
        ambulance.dispatch();
        this.ambulance = ambulance;
    }

    /* Moves the emergency to the next status */
    public void updateStatus(EmergencyStatus newStatus) throws SCERSException {
        if (!status.canMoveTo(newStatus)) {
            throw new SCERSException("Cannot move emergency " + incidentID + " from " + status + " to " + newStatus);
        }
        if (newStatus == EmergencyStatus.RESPONDING && ambulance == null) {
            throw new SCERSException("Emergency " + incidentID + " has no ambulance assigned yet");
        }
        this.status = newStatus;
    }

    /* The ambulance team marks the emergency Resolved after the patients are transferred */
    public void resolve() throws SCERSException {
        updateStatus(EmergencyStatus.RESOLVED);
    }

    /* The operator closes a resolved emergency */
    public void close() throws SCERSException {
        updateStatus(EmergencyStatus.CLOSED);
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    /* Read only view, so patients can only be added through addPatient() */
    public List<Patient> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    /* Used when loading from file, to reconnect the saved ambulance without dispatching it again */
    public void setAmbulance(Ambulance ambulance) {
        this.ambulance = ambulance;
    }

    public String getIncidentID() {
        return incidentID;
    }
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    public String getType() {
        return type;
    }
    public Severity getSeverity() {
        return severity;
    }
    public int getNumberOfPatients() {
        return numberOfPatients;
    }
    public String getDescription() {
        return description;
    }
    public EmergencyStatus getStatus() {
        return status;
    }
    public Location getLocation() {
        return location;
    }
    public EmergencyReporter getReporter() {
        return reporter;
    }
    public Ambulance getAmbulance() {
        return ambulance;
    }

    @Override
    public String toString() {
        return incidentID + " | " + type + " | " + severity + " | " + status + " | " + location.getAddress();
    }
}
