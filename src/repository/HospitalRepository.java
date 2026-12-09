package repository;

import model.Hospital;
import model.MedicalSpecialty;
import java.util.ArrayList;
import java.util.List;

/* Stores hospitals in hospitals.csv */
public class HospitalRepository extends Repository<Hospital> {

    public HospitalRepository(String filePath) {
        super(filePath);
    }

    /* Every hospital that offers this specialty */
    public List<Hospital> findBySpecialty(MedicalSpecialty specialty) {
        return findWhere(h -> h.hasSpecialty(specialty));
    }

    @Override
    protected String getId(Hospital hospital) {
        return hospital.getHospitalID();
    }

    @Override
    protected String header() {
        return "hospitalID,name,availableBeds,emergencyCapacity,specialties";
    }

    @Override
    protected Hospital fromCsv(String[] f) {
        List<MedicalSpecialty> specialties = new ArrayList<>();
        for (String s : f[4].split(";")) {
            if (!s.isBlank()) {
                specialties.add(MedicalSpecialty.valueOf(s.trim()));
            }
        }
        return new Hospital(f[0], f[1], Integer.parseInt(f[2]), Integer.parseInt(f[3]), specialties);
    }

    @Override
    protected String[] toCsv(Hospital h) {
        List<String> names = new ArrayList<>();
        for (MedicalSpecialty s : h.getSpecialties()) {
            names.add(s.name());
        }
        return new String[] {h.getHospitalID(), h.getName(), String.valueOf(h.getAvailableBeds()), String.valueOf(h.getEmergencyCapacity()), String.join(";", names)};
    }
}