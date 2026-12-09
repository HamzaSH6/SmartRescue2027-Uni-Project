package model;

/* The Ambulance that can be assigned to an Emergency */
public class Ambulance {
    private String ambulanceID;
    private String registrationNumber;
    private AmbulanceStatus status;

    /* New ambulances start with status AVAILABLE by default */
    public Ambulance(String ambulanceID, String registrationNumber) {
        this(ambulanceID, registrationNumber, AmbulanceStatus.AVAILABLE);
    }

    /* Used for loading saved Ambulances */
    public Ambulance(String ambulanceID, String registrationNumber, AmbulanceStatus status) {
        this.ambulanceID = ambulanceID;
        this.registrationNumber = registrationNumber;
        this.status = status;
    }

    public String getAmbulanceID() {
        return ambulanceID;
    }
    public String getRegistrationNumber() {
        return registrationNumber;
    }
    public AmbulanceStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == AmbulanceStatus.AVAILABLE;
    }

    /* Sends available Ambulance to an emergency */
    public void dispatch() {
        if (!isAvailable()) {
            throw new IllegalStateException("Ambulance " + ambulanceID + " is not available");
        }
        status = AmbulanceStatus.DISPATCHED;
    }

    /* Ambulance arrived at the hospital with the patient */
    public void markAtHospital() {
        if (status != AmbulanceStatus.DISPATCHED) {
            throw new IllegalStateException("Ambulance " + ambulanceID + " is not on a job");
        }
        status = AmbulanceStatus.AT_HOSPITAL;
    }

    /* Ambulance job is done and it is available and can be assigned again */
    public void release() {
        status = AmbulanceStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return ambulanceID + " [" + registrationNumber + "] - " + status;
    }
}
