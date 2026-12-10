package model;

import exception.SCERSException;
import logic.EmergencyManager;

/* A member of the public that reports an incident or an emergency */
public class EmergencyReporter {
    private String name;
    private String phone;

    public EmergencyReporter(String name, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Reporter name should not be empty");
        }
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }
    public String getPhone() {
        return phone;
    }

    /* EmergencyManager reports an emergency and records it and gives it a unique incident ID */
    public Emergency reportEmergency(EmergencyManager manager, String type, Severity severity, int numberOfPatients, String description, Location location)
            throws SCERSException {
        return manager.createEmergency(this, type, severity, numberOfPatients, description, location);
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
