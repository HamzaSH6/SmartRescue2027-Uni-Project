package user;

import exception.SCERSException;
import logic.HospitalSelector;
import model.Hospital;
import model.MedicalSpecialty;
import java.util.List;

/* HospitalStaff: staff member that keeps a hospital's bed, capacity and specialty information up to date */
public class HospitalStaff extends User {
    private Hospital hospital;

    public HospitalStaff(String userID, String name, String phone, String email, Hospital hospital) {
        super(userID, name, phone, email);
        this.hospital = hospital;
    }

    public void updateHospitalInformation(HospitalSelector selector, int availableBeds, int emergencyCapacity, List<MedicalSpecialty> specialties) throws SCERSException {
        checkLoggedIn();
        hospital.updateInformation(availableBeds, emergencyCapacity, specialties);
        selector.saveHospital(hospital);
    }

    @Override
    public String getRole() {
        return "Hospital Staff";
    }

    public String getHospitalID() {
        return hospital.getHospitalID();
    }
    public Hospital getHospital() {
        return hospital;
    }
}