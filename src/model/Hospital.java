package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import exception.SCERSException;

public class Hospital {
    private String hospitalID;
    private String name;
    private int availableBeds;
    private int emergencyCapacity;
    private List<MedicalSpecialty> specialties;

    public Hospital(String hospitalID, String name, int availableBeds, int emergencyCapacity, List<MedicalSpecialty> specialties) {
        checkNotNegative(availableBeds, emergencyCapacity);
        this.hospitalID = hospitalID;
        this.name = name;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.specialties = new ArrayList<>(specialties);
    }

    public String getHospitalID() {
        return hospitalID;
    }
    public String getName() {
        return name;
    }
    public int getAvailableBeds() {
        return availableBeds;
    }
    public int getEmergencyCapacity() {
        return emergencyCapacity;
    }
    /* Read only view, so the list can only be changed through updateInformation() */
    public List<MedicalSpecialty> getSpecialties() {
        return Collections.unmodifiableList(specialties);
    }

    /* True if the hospital can take at least one more emergency patient */
    public boolean hasCapacity() {
        return hasCapacity(1);
    }

    /* True if the hospital has enough free beds and emergency capacity for number of patients */
    public boolean hasCapacity(int numberOfPatients) {
        return availableBeds >= numberOfPatients && emergencyCapacity >= numberOfPatients;
    }

    public boolean hasSpecialty(MedicalSpecialty specialty) {
        return specialties.contains(specialty);
    }

    /* Hospital staff update the bed, capacity and specialty information */
    public void updateInformation(int availableBeds, int emergencyCapacity, List<MedicalSpecialty> specialties) {
        checkNotNegative(availableBeds, emergencyCapacity);
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.specialties = new ArrayList<>(specialties);
    }

    /* Used when a transfer is confirmed then it reserves the beds and emergency slots for the patients */
    public void admitPatients(int numberOfPatients) throws SCERSException {
        if (!hasCapacity(numberOfPatients)) {
            throw new SCERSException(name + " does not have room for " + numberOfPatients + " patients");
        }
        availableBeds -= numberOfPatients;
        emergencyCapacity -= numberOfPatients;
    }

    private void checkNotNegative(int beds, int capacity) {
        if (beds < 0 || capacity < 0) {
            throw new IllegalArgumentException("Beds and capacity cannot be negative");
        }
    }

    @Override
    public String toString() {
        return name + " - beds: " + availableBeds + ", capacity: " + emergencyCapacity + ", " + specialties;
    }
}
