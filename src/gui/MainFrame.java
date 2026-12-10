package gui;

import logic.AmbulanceDispatcher;
import logic.EmergencyManager;
import logic.HospitalSelector;
import logic.TransferService;
import user.AmbulanceTeam;
import user.EmergencyOperator;
import user.HospitalStaff;
import user.User;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/* The application window that shows the home screen, where each actor opens their own screen, and swaps between the screens with a CardLayout */
public class MainFrame extends JFrame {
    private static final String HOME = "home";
    private static final String ROLE = "role";

    private final EmergencyManager emergencyManager;
    private final AmbulanceDispatcher dispatcher;
    private final HospitalSelector hospitalSelector;
    private final TransferService transferService;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private BasePanel currentPanel;
    private User currentUser;

    public MainFrame(EmergencyManager emergencyManager, AmbulanceDispatcher dispatcher, HospitalSelector hospitalSelector, TransferService transferService, EmergencyOperator operator, List<AmbulanceTeam> teams, List<HospitalStaff> staff) {
        super("SmartRescue 2027 - Smart City Emergency Response System");
        this.emergencyManager = emergencyManager;
        this.dispatcher = dispatcher;
        this.hospitalSelector = hospitalSelector;
        this.transferService = transferService;

        cards.add(createHomePanel(operator, teams, staff), HOME);
        add(cards);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
    }

    private JPanel createHomePanel(EmergencyOperator operator, List<AmbulanceTeam> teams, List<HospitalStaff> staff) {
        JPanel home = new JPanel(new GridBagLayout());
        home.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("SmartRescue 2027", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        home.add(title, c);
        c.gridy = 1;
        home.add(new JLabel("Choose who you are", SwingConstants.CENTER), c);
        c.gridwidth = 1;

        // Reporter Interface: no login needed
        JButton reportButton = new JButton("Report an emergency");
        reportButton.addActionListener(e -> open(new ReporterPanel(this), null));
        addRow(home, c, 2, new JLabel("Member of the public"), reportButton);

        // Operator Dashboard
        JButton operatorButton = new JButton("Open Operator Dashboard (" + operator.getName() + ")");
        operatorButton.addActionListener(e -> open(new OperatorDashboard(this, operator), operator));
        addRow(home, c, 3, new JLabel("Emergency operator"), operatorButton);

        // Ambulance Team App
        JComboBox<AmbulanceTeam> teamBox = new JComboBox<>(teams.toArray(new AmbulanceTeam[0]));
        JButton teamButton = new JButton("Open Ambulance Team App");
        teamButton.addActionListener(e -> {
            AmbulanceTeam team = (AmbulanceTeam) teamBox.getSelectedItem();
            if (team != null) {
                open(new AmbulanceTeamPanel(this, team), team);
            }
        });
        addRow(home, c, 4, teamBox, teamButton);

        // Hospital Portal
        JComboBox<HospitalStaff> staffBox = new JComboBox<>(staff.toArray(new HospitalStaff[0]));
        JButton staffButton = new JButton("Open Hospital Portal");
        staffButton.addActionListener(e -> {
            HospitalStaff member = (HospitalStaff) staffBox.getSelectedItem();
            if (member != null) {
                open(new HospitalPortalPanel(this, member), member);
            }
        });
        addRow(home, c, 5, staffBox, staffButton);
        return home;
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, Component left, Component right) {
        c.gridy = row;
        c.gridx = 0;
        panel.add(left, c);
        c.gridx = 1;
        panel.add(right, c);
    }

    /* Logs the user in and shows the right gui screen depending on their Role */
    private void open(BasePanel panel, User user) {
        if (currentPanel != null) {
            cards.remove(currentPanel);
        }
        currentPanel = panel;
        currentUser = user;
        if (user != null) {
            user.login();
        }
        cards.add(panel, ROLE);
        panel.refresh();
        cardLayout.show(cards, ROLE);
    }

    /* Logs the current user out and returns to the home screen gui */
    public void goHome() {
        if (currentUser != null) {
            currentUser.logout();
            currentUser = null;
        }
        cardLayout.show(cards, HOME);
    }

    public EmergencyManager getEmergencyManager() {
        return emergencyManager;
    }

    public AmbulanceDispatcher getDispatcher() {
        return dispatcher;
    }

    public HospitalSelector getHospitalSelector() {
        return hospitalSelector;
    }

    public TransferService getTransferService() {
        return transferService;
    }
}