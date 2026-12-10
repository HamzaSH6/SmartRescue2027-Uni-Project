package logic;

import exception.SCERSException;
import model.Emergency;
import model.Hospital;
import model.MedicalSpecialty;
import model.Patient;
import repository.HospitalRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/* Hospital Selection subsystem: finds hospitals that can take the patients that are in an emergency */
public class HospitalSelector {
    private final HospitalRepository hospitalRepository;

    public HospitalSelector(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    /* True if the hospital has room for the number of patients */
    public boolean checkHospitalAvailability(Hospital hospital, int numberOfPatients) {
        return hospital.hasCapacity(numberOfPatients);
    }

    /* Hospitals that offer every specialty the patients need and have room for all of them, with the most extra beds */
    public List<Hospital> identifySuitableHospital(Emergency emergency) throws SCERSException {
        Set<MedicalSpecialty> needed = new LinkedHashSet<>();
        for (Patient patient : emergency.getPatients()) {
            needed.add(patient.getRequiredSpecialty());
        }
        int numberOfPatients = emergency.getPatients().size();

        List<Hospital> suitable = new ArrayList<>();
        for (Hospital hospital : hospitalRepository.findAll()) {
            if (hospital.getSpecialties().containsAll(needed) && checkHospitalAvailability(hospital, numberOfPatients)) {
                suitable.add(hospital);
            }
        }
        if (suitable.isEmpty()) {
            throw new SCERSException("No hospital has room for " + numberOfPatients + " patient(s) with " + needed);
        }
        suitable.sort(Comparator.comparingInt(Hospital::getAvailableBeds).reversed());
        return suitable;
    }

    /* Returns the hospital the ambulance team chose */
    public Hospital selectHospital(String hospitalID) throws SCERSException {
        Hospital hospital = hospitalRepository.findById(hospitalID);
        if (hospital == null) {
            throw new SCERSException("No hospital found with ID " + hospitalID);
        }
        return hospital;
    }

    public List<Hospital> getAllHospitals() {
        return hospitalRepository.findAll();
    }

    /* Searches by specialty */
    public List<Hospital> findBySpecialty(MedicalSpecialty specialty) {
        return hospitalRepository.findBySpecialty(specialty);
    }

    public void saveHospital(Hospital hospital) throws SCERSException {
        try {
            hospitalRepository.update(hospital);
        } catch (IOException e) {
            throw new SCERSException("Could not save hospital data: " + e.getMessage(), e);
        }
    }
}