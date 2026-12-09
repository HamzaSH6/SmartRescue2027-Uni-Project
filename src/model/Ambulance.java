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


}
