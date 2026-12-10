package gui;

import exception.SCERSException;
import model.Emergency;
import model.EmergencyReporter;
import model.Location;
import model.Severity;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/* Reporter Interface: a member of the public reports an emergency */
public class ReporterPanel extends BasePanel {
    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);
    private final JTextField latitudeField = new JTextField(8);
    private final JTextField longitudeField = new JTextField(8);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {"Road accident", "Fire", "Medical emergency", "Fall", "Other"});
    private final JComboBox<Severity> severityBox = new JComboBox<>(Severity.values());
    private final JSpinner patientsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextArea descriptionArea = new JTextArea(4, 20);

    public ReporterPanel(MainFrame frame) {
        super(frame, "Report an Emergency");
        typeBox.setEditable(true); // Reporter can type own emergency type
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        int row = 0;
        addField(form, c, row++, "Your name *", nameField);
        addField(form, c, row++, "Phone number *", phoneField);
        addField(form, c, row++, "Location address *", addressField);
        JPanel coordinates = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        coordinates.add(new JLabel("Lat "));
        coordinates.add(latitudeField);
        coordinates.add(new JLabel("  Lon "));
        coordinates.add(longitudeField);
        addField(form, c, row++, "Coordinates (optional)", coordinates);
        addField(form, c, row++, "Type of emergency *", typeBox);
        addField(form, c, row++, "Severity *", severityBox);
        addField(form, c, row++, "Number of injured people *", patientsSpinner);
        addField(form, c, row++, "What happened?", new JScrollPane(descriptionArea));

        JButton submitButton = new JButton("Report emergency");
        submitButton.addActionListener(e -> submit());
        c.gridx = 1;
        c.gridy = row;
        form.add(submitButton, c);

        add(form, BorderLayout.CENTER);
    }

    private void addField(JPanel form, GridBagConstraints c, int row, String label, Component field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    private void submit() {
        runAction(() -> {
            String name = requireText(nameField, "Your name");
            String phone = requireText(phoneField, "Phone number");
            if (!phone.matches("[0-9+ ]{6,15}")) {
                throw new SCERSException("Phone number must be 6 to 15 digits");
            }
            String address = requireText(addressField, "Location address");
            double latitude = readDouble(latitudeField, "Latitude", -90, 90);
            double longitude = readDouble(longitudeField, "Longitude", -180, 180);
            String type = requireText(String.valueOf(typeBox.getSelectedItem()), "Type of emergency");
            Severity severity = (Severity) severityBox.getSelectedItem();
            int patients = (Integer) patientsSpinner.getValue();
            String description = descriptionArea.getText().trim();

            EmergencyReporter reporter = new EmergencyReporter(name, phone);
            Emergency emergency = reporter.reportEmergency(frame.getEmergencyManager(), type, severity, patients, description, new Location(address, latitude, longitude));
            showInfo("Thank you. Your emergency has been reported.\nIncident ID: " + emergency.getIncidentID());
            clearForm();
        });
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        latitudeField.setText("");
        longitudeField.setText("");
        typeBox.setSelectedIndex(0);
        severityBox.setSelectedIndex(0);
        patientsSpinner.setValue(1);
        descriptionArea.setText("");
    }

    @Override
    public void refresh() {
    }
}