package gui;

import exception.SCERSException;
import model.Emergency;
import model.EmergencyStatus;
import model.Hospital;
import model.HospitalTransfer;
import model.MedicalSpecialty;
import model.Patient;
import user.AmbulanceTeam;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/* Ambulance Team App: the crew updates the status, assess patients and transfers them to hospital */
public class AmbulanceTeamPanel extends BasePanel {
    private final AmbulanceTeam team;
    private Emergency current;
    private List<Hospital> suggested = new ArrayList<>(); // hospitals found

    private final JTextArea detailsArea = new JTextArea(5, 60);
    private final DefaultTableModel patientModel = createTableModel("Patient ID", "Name", "Age", "Condition", "Needs");
    private final JTable patientTable = createTable(patientModel);
    private final DefaultTableModel hospitalModel = createTableModel("Hospital ID", "Name", "Free beds", "Emergency capacity", "Specialties");
    private final JTable hospitalTable = createTable(hospitalModel);

    public AmbulanceTeamPanel(MainFrame frame, AmbulanceTeam team) {
        super(frame, "Ambulance Team App - " + team.getAmbulance().getAmbulanceID());
        this.team = team;
        detailsArea.setEditable(false);

        JButton respondingButton = new JButton("Responding");
        respondingButton.addActionListener(e -> runAction(() -> changeStatus(EmergencyStatus.RESPONDING)));
        JButton onSceneButton = new JButton("On scene");
        onSceneButton.addActionListener(e -> runAction(() -> changeStatus(EmergencyStatus.ON_SCENE)));
        JButton patientButton = new JButton("Update patient");
        patientButton.addActionListener(e -> runAction(this::updatePatient));
        JButton findButton = new JButton("Find hospitals");
        findButton.addActionListener(e -> runAction(() ->
                suggested = team.selectHospital(frame.getHospitalSelector(), requireEmergency())));
        JButton transferButton = new JButton("Transfer to selected hospital");
        transferButton.addActionListener(e -> runAction(this::transfer));
        JButton resolveButton = new JButton("Resolve");
        resolveButton.addActionListener(e -> runAction(() -> {
            team.resolveEmergency(frame.getEmergencyManager(), requireEmergency().getIncidentID());
            suggested.clear();
            showInfo("Emergency marked as Resolved.");
        }));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(respondingButton);
        buttons.add(onSceneButton);
        buttons.add(patientButton);
        buttons.add(findButton);
        buttons.add(transferButton);
        buttons.add(resolveButton);

        JScrollPane patientScroll = new JScrollPane(patientTable);
        patientScroll.setBorder(BorderFactory.createTitledBorder("Patients"));
        JScrollPane hospitalScroll = new JScrollPane(hospitalTable);
        hospitalScroll.setBorder(BorderFactory.createTitledBorder("Suitable hospitals (most free beds first)"));
        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 8));
        tables.add(patientScroll);
        tables.add(hospitalScroll);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.add(new JScrollPane(detailsArea), BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            current = team.viewEmergencyDetails(frame.getEmergencyManager());
        } catch (SCERSException e) {
            current = null;
            showError(e.getMessage());
        }
        patientModel.setRowCount(0);
        hospitalModel.setRowCount(0);
        if (current == null) {
            detailsArea.setText("No active emergency. Ambulance status: " + team.getAmbulance().getStatus());
            return;
        }
        detailsArea.setText("Incident " + current.getIncidentID() + "  -  status: " + current.getStatus()
                + "\nLocation: " + current.getLocation()
                + "\nType: " + current.getType() + "   Severity: " + current.getSeverity()
                + "\nDescription: " + current.getDescription());
        for (Patient p : current.getPatients()) {
            patientModel.addRow(new Object[] {p.getPatientID(), p.getName(), p.getAge(), p.getCondition(), p.getRequiredSpecialty()});
        }
        for (Hospital h : suggested) {
            hospitalModel.addRow(new Object[] {h.getHospitalID(), h.getName(), h.getAvailableBeds(), h.getEmergencyCapacity(), h.getSpecialties()});
        }
    }

    private Emergency requireEmergency() throws SCERSException {
        if (current == null) {
            throw new SCERSException("This ambulance has no active emergency");
        }
        return current;
    }

    private void changeStatus(EmergencyStatus status) throws SCERSException {
        team.updateEmergencyStatus(frame.getEmergencyManager(), requireEmergency().getIncidentID(), status);
    }

    /* Shows a small form to record the selected patient details */
    private void updatePatient() throws SCERSException {
        Emergency emergency = requireEmergency();
        if (emergency.getStatus() != EmergencyStatus.ON_SCENE) {
            throw new SCERSException("Patient details can only be updated while the ambulance is on scene");
        }
        if (!frame.getTransferService().getTransfersFor(emergency.getIncidentID()).isEmpty()) {
            throw new SCERSException("The patients have already been transferred and can no longer be edited");
        }
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            throw new SCERSException("Please select a patient first");
        }
        Patient patient = emergency.getPatients().get(row);

        JTextField nameField = new JTextField(patient.getName(), 15);
        JTextField ageField = new JTextField(String.valueOf(patient.getAge()), 5);
        JTextField conditionField = new JTextField(patient.getCondition(), 15);
        JComboBox<MedicalSpecialty> specialtyBox = new JComboBox<>(MedicalSpecialty.values());
        specialtyBox.setSelectedItem(patient.getRequiredSpecialty());

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Age"));
        form.add(ageField);
        form.add(new JLabel("Condition"));
        form.add(conditionField);
        form.add(new JLabel("Needs specialty"));
        form.add(specialtyBox);

        int choice = JOptionPane.showConfirmDialog(this, form, "Patient " + patient.getPatientID(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.OK_OPTION) {
            team.provideAssistance(frame.getEmergencyManager(), patient, requireText(nameField, "Name"), readInt(ageField.getText(), "Age", 0, 120), requireText(conditionField, "Condition"), (MedicalSpecialty) specialtyBox.getSelectedItem());
            suggested.clear();
        }
    }

    private void transfer() throws SCERSException {
        Emergency emergency = requireEmergency();
        Hospital hospital = frame.getHospitalSelector().selectHospital(selectedId(hospitalTable, "a hospital"));
        HospitalTransfer transfer = team.transferPatients(frame.getTransferService(), emergency, hospital);
        suggested.clear();
        showInfo("Transfer " + transfer.getTransferID() + " confirmed: " + transfer.getPatients().size()
                + " patient(s) admitted to " + hospital.getName() + ".\nYou can now mark the emergency Resolved.");
    }
}