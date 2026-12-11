import gui.MainFrame;
import logic.AmbulanceDispatcher;
import logic.EmergencyManager;
import logic.HospitalSelector;
import logic.TransferService;
import model.Ambulance;
import model.Hospital;
import repository.AmbulanceRepository;
import repository.EmergencyRepository;
import repository.HospitalRepository;
import repository.PatientRepository;
import repository.TransferRepository;
import user.AmbulanceTeam;
import user.EmergencyOperator;
import user.HospitalStaff;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* Starts SmartRescue 2027: loads the data tier, builds the logic tier and opens the GUI */
public class Main {

    public static void main(String[] args) {
        try {
            // Data Tier
            AmbulanceRepository ambulanceRepository = new AmbulanceRepository("data/ambulances.csv");
            HospitalRepository hospitalRepository = new HospitalRepository("data/hospitals.csv");
            PatientRepository patientRepository = new PatientRepository("data/patients.csv");
            EmergencyRepository emergencyRepository = new EmergencyRepository("data/emergencies.csv", ambulanceRepository::findById, patientRepository::findByIncidentId);
            TransferRepository transferRepository = new TransferRepository("data/transfers.csv", emergencyRepository::findById, hospitalRepository::findById, patientRepository::findById);

            // Load Order
            ambulanceRepository.load();
            hospitalRepository.load();
            patientRepository.load();
            emergencyRepository.load();
            transferRepository.load();

            // Logic Tier
            AmbulanceDispatcher dispatcher = new AmbulanceDispatcher(ambulanceRepository);
            EmergencyManager emergencyManager = new EmergencyManager(emergencyRepository, patientRepository, dispatcher);
            HospitalSelector hospitalSelector = new HospitalSelector(hospitalRepository);
            TransferService transferService = new TransferService(transferRepository, hospitalSelector);

            // Users: 1 Operator, 1 team per Ambulance, 1 staff member per Hospital
            EmergencyOperator operator = new EmergencyOperator("U-001", "Operator", "07700 900001", "operator@smartrescue.city", "OP-01", "Day");
            List<AmbulanceTeam> teams = new ArrayList<>();
            for (Ambulance ambulance : ambulanceRepository.findAll()) {
                String id = ambulance.getAmbulanceID();
                teams.add(new AmbulanceTeam("U-" + id, "Crew of " + id, "", "", "T-" + id, "Paramedic crew", ambulance));
            }
            List<HospitalStaff> staff = new ArrayList<>();
            for (Hospital hospital : hospitalRepository.findAll()) {
                staff.add(new HospitalStaff("U-" + hospital.getHospitalID(), "Staff of " + hospital.getName(), "", "", hospital));
            }

            // Presentation Tier
            SwingUtilities.invokeLater(() -> new MainFrame(emergencyManager, dispatcher, hospitalSelector,
                    transferService, operator, teams, staff).setVisible(true));

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not load the data files:\n" + e.getMessage(),
                    "SmartRescue 2027", JOptionPane.ERROR_MESSAGE);
        }
    }
}