package gui;

import exception.SCERSException;
import model.Ambulance;
import model.Emergency;
import model.EmergencyStatus;
import model.HospitalTransfer;
import model.Patient;
import user.EmergencyOperator;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

/* Operator Dashboard: reviews, verifies and closes emergencies and assigns ambulances */
public class OperatorDashboard extends BasePanel {
    static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String ALL = "All emergencies";

    private final EmergencyOperator operator;
    private final JComboBox<Object> filterBox = new JComboBox<>();
    private final DefaultTableModel tableModel = createTableModel("Incident ID", "Reported", "Type", "Severity", "Patients", "Status", "Location", "Ambulance");
    private final JTable table = createTable(tableModel);
    private final JLabel ambulancesLabel = new JLabel();

    public OperatorDashboard(MainFrame frame, EmergencyOperator operator) {
        super(frame, "Operator Dashboard - " + operator.getName());
        this.operator = operator;

        filterBox.addItem(ALL);
        for (EmergencyStatus status : EmergencyStatus.values()) {
            filterBox.addItem(status);
        }
        filterBox.addActionListener(e -> refresh());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Show:"));
        top.add(filterBox);
        top.add(ambulancesLabel);

        JButton verifyButton = new JButton("Verify");
        verifyButton.addActionListener(e -> runAction(() -> operator.verifyEmergency(frame.getEmergencyManager(), selectedId(table, "an emergency"))));

        JButton assignButton = new JButton("Assign ambulance");
        assignButton.addActionListener(e -> runAction(() -> {
            Ambulance ambulance = operator.assignAmbulance(frame.getEmergencyManager(), frame.getDispatcher(), selectedId(table, "an emergency"));
            showInfo("Ambulance " + ambulance.getAmbulanceID() + " assigned.");
        }));

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> runAction(() -> operator.closeEmergency(frame.getEmergencyManager(), selectedId(table, "an emergency"))));

        JButton detailsButton = new JButton("View details");
        detailsButton.addActionListener(e -> runAction(this::showDetails));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(verifyButton);
        buttons.add(assignButton);
        buttons.add(closeButton);
        buttons.add(detailsButton);
        buttons.add(refreshButton);

        JPanel content = new JPanel(new BorderLayout());
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Object filter = filterBox.getSelectedItem();
        List<Emergency> emergencies;
        try {
            if (filter == EmergencyStatus.REPORTED) {
                emergencies = operator.reviewEmergency(frame.getEmergencyManager()); // Review Emergency use case
            } else if (filter instanceof EmergencyStatus) {
                emergencies = frame.getEmergencyManager().getEmergenciesByStatus((EmergencyStatus) filter);
            } else {
                emergencies = frame.getEmergencyManager().getAllEmergencies();
            }
        } catch (SCERSException e) {
            showError(e.getMessage());
            return;
        }

        tableModel.setRowCount(0);
        for (Emergency e : emergencies) {
            String ambulance = e.getAmbulance() == null ? "-" : e.getAmbulance().getAmbulanceID();
            tableModel.addRow(new Object[] {e.getIncidentID(), e.getDateTime().format(TIME_FORMAT), e.getType(),
                    e.getSeverity(), e.getNumberOfPatients(), e.getStatus(), e.getLocation().getAddress(), ambulance});
        }
        ambulancesLabel.setText("   Free ambulances: " + frame.getDispatcher().checkAvailability().size());
    }

    private void showDetails() throws SCERSException {
        Emergency e = frame.getEmergencyManager().findEmergency(selectedId(table, "an emergency"));
        StringBuilder text = new StringBuilder();
        text.append("Incident ID: ").append(e.getIncidentID()).append('\n');
        text.append("Reported: ").append(e.getDateTime().format(TIME_FORMAT)).append('\n');
        text.append("Reporter: ").append(e.getReporter()).append('\n');
        text.append("Location: ").append(e.getLocation()).append('\n');
        text.append("Type: ").append(e.getType()).append("   Severity: ").append(e.getSeverity()).append('\n');
        text.append("Status: ").append(e.getStatus()).append('\n');
        text.append("Description: ").append(e.getDescription()).append("\n\nPatients:\n");
        for (Patient p : e.getPatients()) {
            text.append("  ").append(p).append('\n');
        }
        for (HospitalTransfer t : frame.getTransferService().getTransfersFor(e.getIncidentID())) {
            text.append("\nTransferred to ").append(t.getHospital().getName());
            if (t.getTransferDateTime() != null) {
                text.append(" at ").append(t.getTransferDateTime().format(TIME_FORMAT));
            }
        }
        JTextArea area = new JTextArea(text.toString(), 14, 50);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Emergency details", JOptionPane.PLAIN_MESSAGE);
    }
}