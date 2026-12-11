package gui;

import exception.SCERSException;
import model.Hospital;
import model.MedicalSpecialty;
import user.HospitalStaff;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/* Hospital Portal: hospital staff keep beds, emergency capacity and specialties up to date */
public class HospitalPortalPanel extends BasePanel {
    private final HospitalStaff staff;
    private final JSpinner bedsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5000, 1));
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
    private final Map<MedicalSpecialty, JCheckBox> specialtyBoxes = new EnumMap<>(MedicalSpecialty.class);

    public HospitalPortalPanel(MainFrame frame, HospitalStaff staff) {
        super(frame, "Hospital Portal - " + staff.getHospital().getName());
        this.staff = staff;

        JPanel specialtiesPanel = new JPanel(new GridLayout(0, 2));
        for (MedicalSpecialty specialty : MedicalSpecialty.values()) {
            JCheckBox box = new JCheckBox(specialty.name());
            specialtyBoxes.put(specialty, box);
            specialtiesPanel.add(box);
        }

        JButton saveButton = new JButton("Save changes");
        saveButton.addActionListener(e -> runAction(this::save));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Available beds"), c);
        c.gridx = 1;
        form.add(bedsSpinner, c);
        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Emergency capacity"), c);
        c.gridx = 1;
        form.add(capacitySpinner, c);
        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("Medical specialties"), c);
        c.gridx = 1;
        form.add(specialtiesPanel, c);
        c.gridy = 3;
        form.add(saveButton, c);

        add(form, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Hospital hospital = staff.getHospital();
        bedsSpinner.setValue(hospital.getAvailableBeds());
        capacitySpinner.setValue(hospital.getEmergencyCapacity());
        for (Map.Entry<MedicalSpecialty, JCheckBox> entry : specialtyBoxes.entrySet()) {
            entry.getValue().setSelected(hospital.hasSpecialty(entry.getKey()));
        }
    }

    private void save() throws SCERSException {
        List<MedicalSpecialty> chosen = new ArrayList<>();
        for (Map.Entry<MedicalSpecialty, JCheckBox> entry : specialtyBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                chosen.add(entry.getKey());
            }
        }
        if (chosen.isEmpty()) {
            throw new SCERSException("Choose at least one medical specialty");
        }
        staff.updateHospitalInformation(frame.getHospitalSelector(), (Integer) bedsSpinner.getValue(),
                (Integer) capacitySpinner.getValue(), chosen);
        showInfo("Hospital information saved.");
    }
}