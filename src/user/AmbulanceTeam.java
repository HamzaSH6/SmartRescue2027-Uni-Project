package user;

import exception.SCERSException;
import logic.EmergencyManager;
import logic.HospitalSelector;
import logic.TransferService;
import model.Ambulance;
import model.Emergency;
import model.EmergencyStatus;
import model.Hospital;
import model.HospitalTransfer;
import model.MedicalSpecialty;
import model.Patient;
import java.util.List;

/* AmbulanceTeam: the crew of one ambulance, goes to the emergency and takes patients to hospital */
public class AmbulanceTeam extends User {
    private String teamID;
    private String role;
    private Ambulance ambulance;

    public AmbulanceTeam(String userID, String name, String phone, String email, String teamID, String role, Ambulance ambulance) {
        super(userID, name, phone, email);
        this.teamID = teamID;
        this.role = role;
        this.ambulance = ambulance;
    }

    /* The emergency this ambulance team is currently at or going to */
    public Emergency viewEmergencyDetails(EmergencyManager manager) throws SCERSException {
        checkLoggedIn();
        for (Emergency emergency : manager.getAllEmergencies()) {
            boolean ours = emergency.getAmbulance() != null && emergency.getAmbulance().getAmbulanceID().equals(ambulance.getAmbulanceID());
            boolean active = emergency.getStatus() != EmergencyStatus.RESOLVED && emergency.getStatus() != EmergencyStatus.CLOSED;
            if (ours && active) {
                return emergency;
            }
        }
        return null;
    }

    /* Travelling to and arriving to the emergency */
    public void updateEmergencyStatus(EmergencyManager manager, String incidentID, EmergencyStatus newStatus) throws SCERSException {
        checkLoggedIn();
        manager.updateStatus(incidentID, newStatus);
    }

    /* Records a patient's details after the team gives assistance on scene */
    public void provideAssistance(EmergencyManager manager, Patient patient, String name, int age, String condition, MedicalSpecialty requiredSpecialty) throws SCERSException {
        checkLoggedIn();
        manager.updatePatient(patient, name, age, condition, requiredSpecialty);
    }

    /* The best hospital that is suitable for the patient's emergency */
    public List<Hospital> selectHospital(HospitalSelector selector, Emergency emergency) throws SCERSException {
        checkLoggedIn();
        return selector.identifySuitableHospital(emergency);
    }

    public HospitalTransfer transferPatients(TransferService service, Emergency emergency, Hospital hospital) throws SCERSException {
        checkLoggedIn();
        return service.transferPatients(emergency, hospital);
    }

    public void resolveEmergency(EmergencyManager manager, String incidentID) throws SCERSException {
        checkLoggedIn();
        manager.resolveEmergency(incidentID);
    }

    @Override
    public String getRole() {
        return "Ambulance Team";
    }

    public String getTeamID() {
        return teamID;
    }
    public String getTeamRole() {
        return role;
    }
    public Ambulance getAmbulance() {
        return ambulance;
    }
}