package logic;

import exception.SCERSException;
import model.Emergency;
import model.EmergencyStatus;
import model.Hospital;
import model.HospitalTransfer;
import repository.TransferRepository;
import java.io.IOException;
import java.util.List;

/* Patient Transfer subsystem: takes a patient that is in an emergency to the chosen hospital */
public class TransferService {
    private final TransferRepository transferRepository;
    private final HospitalSelector hospitalSelector;

    public TransferService(TransferRepository transferRepository, HospitalSelector hospitalSelector) {
        this.transferRepository = transferRepository;
        this.hospitalSelector = hospitalSelector;
    }

    /* Creates the transfer for all the patients that are in an emergency and confirms it */
    public HospitalTransfer transferPatients(Emergency emergency, Hospital hospital) throws SCERSException {
        if (emergency.getStatus() != EmergencyStatus.ON_SCENE) {
            throw new SCERSException("Patients can only be transferred while the ambulance is on scene");
        }
        if (!transferRepository.findByIncidentId(emergency.getIncidentID()).isEmpty()) {
            throw new SCERSException("The patients of " + emergency.getIncidentID() + " were already transferred");
        }
        if (!hospitalSelector.checkHospitalAvailability(hospital, emergency.getPatients().size())) {
            throw new SCERSException(hospital.getName() + " no longer has room for these patients");
        }
        String transferID = transferRepository.nextId("TR-");
        HospitalTransfer transfer = new HospitalTransfer(transferID, emergency, hospital, emergency.getPatients());
        confirmTransfer(transfer);
        return transfer;
    }

    /* The hospital takes the patients and the bed quantity is updated and the transfers are saved */
    public void confirmTransfer(HospitalTransfer transfer) throws SCERSException {
        transfer.confirmTransfer();
        hospitalSelector.saveHospital(transfer.getHospital());
        try {
            transferRepository.save(transfer);
        } catch (IOException e) {
            throw new SCERSException("Could not save the transfer: " + e.getMessage(), e);
        }
    }

    public List<HospitalTransfer> getTransfersFor(String incidentID) {
        return transferRepository.findByIncidentId(incidentID);
    }
}