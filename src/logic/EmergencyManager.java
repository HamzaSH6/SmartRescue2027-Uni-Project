package logic;

import exception.SCERSException;
import model.Emergency;
import model.EmergencyReporter;
import model.EmergencyStatus;
import model.Location;
import model.MedicalSpecialty;
import model.Patient;
import model.Severity;
import repository.EmergencyRepository;
import repository.PatientRepository;
import java.io.IOException;
import java.util.List;

/* Emergency Management subsystem: records emergencies and moves them through their statuses */
public class EmergencyManager {
    private final EmergencyRepository emergencyRepository;
    private final PatientRepository patientRepository;
    private final AmbulanceDispatcher dispatcher;

    public EmergencyManager(EmergencyRepository emergencyRepository, PatientRepository patientRepository, AmbulanceDispatcher dispatcher) {
        this.emergencyRepository = emergencyRepository;
        this.patientRepository = patientRepository;
        this.dispatcher = dispatcher;
    }

    /* Records a new emergency with a unique incident ID and one patient record per injured person */
    public Emergency createEmergency(EmergencyReporter reporter, String type, Severity severity, int numberOfPatients, String description, Location location)
            throws SCERSException {
        String incidentID = generateIncidentID();
        Emergency emergency = new Emergency(incidentID, type, severity, numberOfPatients, description, location, reporter);
        try {
            for (int i = 1; i <= numberOfPatients; i++) {
                Patient patient = new Patient(incidentID + "-P" + i, incidentID);
                emergency.addPatient(patient);
                patientRepository.save(patient);
            }
            emergencyRepository.save(emergency);
        } catch (IOException e) {
            throw new SCERSException("Could not save the emergency: " + e.getMessage(), e);
        }
        return emergency;
    }

    /* Next unique incident ID */
    public String generateIncidentID() {
        return emergencyRepository.nextId("INC-");
    }

    public void verifyEmergency(String incidentID) throws SCERSException {
        Emergency emergency = findEmergency(incidentID);
        emergency.verify();
        saveEmergency(emergency);
    }

    public void updateStatus(String incidentID, EmergencyStatus newStatus) throws SCERSException {
        Emergency emergency = findEmergency(incidentID);
        emergency.updateStatus(newStatus);
        saveEmergency(emergency);
    }

    public void resolveEmergency(String incidentID) throws SCERSException {
        Emergency emergency = findEmergency(incidentID);
        emergency.resolve();
        saveEmergency(emergency);
    }

    /* Closes a resolved emergency and makes its ambulance available for the next job */
    public void closeEmergency(String incidentID) throws SCERSException {
        Emergency emergency = findEmergency(incidentID);
        emergency.close();
        if (emergency.getAmbulance() != null) {
            dispatcher.releaseAmbulance(emergency.getAmbulance());
        }
        saveEmergency(emergency);
    }

    /* The ambulance team records a patient's details after assessing them on scene */
    public void updatePatient(Patient patient, String name, int age, String condition, MedicalSpecialty requiredSpecialty) throws SCERSException {
        Emergency emergency = findEmergency(patient.getIncidentID());
        if (emergency.getStatus() != EmergencyStatus.ON_SCENE) {
            throw new SCERSException("Patient details can only be updated while the ambulance is on scene");
        }
        patient.updateDetails(name, age, condition, requiredSpecialty);
        try {
            patientRepository.update(patient);
        } catch (IOException e) {
            throw new SCERSException("Could not save the patient: " + e.getMessage(), e);
        }
    }

    public Emergency findEmergency(String incidentID) throws SCERSException {
        Emergency emergency = emergencyRepository.findById(incidentID);
        if (emergency == null) {
            throw new SCERSException("No emergency found with ID " + incidentID);
        }
        return emergency;
    }

    public List<Emergency> getAllEmergencies() {
        return emergencyRepository.findAll();
    }

    public List<Emergency> getEmergenciesByStatus(EmergencyStatus status) {
        return emergencyRepository.findByStatus(status);
    }

    public void saveEmergency(Emergency emergency) throws SCERSException {
        try {
            emergencyRepository.update(emergency);
        } catch (IOException e) {
            throw new SCERSException("Could not save the emergency: " + e.getMessage(), e);
        }
    }
}