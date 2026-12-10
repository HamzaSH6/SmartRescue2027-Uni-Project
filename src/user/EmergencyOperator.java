package user;

import exception.SCERSException;
import logic.AmbulanceDispatcher;
import logic.EmergencyManager;
import model.Ambulance;
import model.Emergency;
import model.EmergencyStatus;
import java.util.List;

/* EmergencyOperator: reviews and verifies emergencies, assigns ambulances and closes emergencies */
public class EmergencyOperator extends User {
    private String operatorID;
    private String shift;

    public EmergencyOperator(String userID, String name, String phone, String email, String operatorID, String shift) {
        super(userID, name, phone, email);
        this.operatorID = operatorID;
        this.shift = shift;
    }

    /* Newly reported emergencies waiting to be checked */
    public List<Emergency> reviewEmergency(EmergencyManager manager) throws SCERSException {
        checkLoggedIn();
        return manager.getEmergenciesByStatus(EmergencyStatus.REPORTED);
    }

    public void verifyEmergency(EmergencyManager manager, String incidentID) throws SCERSException {
        checkLoggedIn();
        manager.verifyEmergency(incidentID);
    }

    public Ambulance assignAmbulance(EmergencyManager manager, AmbulanceDispatcher dispatcher, String incidentID) throws SCERSException {
        checkLoggedIn();
        Emergency emergency = manager.findEmergency(incidentID);
        Ambulance ambulance = dispatcher.assignAmbulance(emergency);
        manager.saveEmergency(emergency);
        return ambulance;
    }

    public void closeEmergency(EmergencyManager manager, String incidentID) throws SCERSException {
        checkLoggedIn();
        manager.closeEmergency(incidentID);
    }

    @Override
    public String getRole() {
        return "Emergency Operator";
    }

    public String getOperatorID() {
        return operatorID;
    }
    public String getShift() {
        return shift;
    }
}