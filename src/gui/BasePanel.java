package gui;

import exception.SCERSException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;

/* Parent class of the four role gui screens. Holds tha base template of all the gui screens: the title bar with a Back button, error and info messages, input checks and read only tables */
public abstract class BasePanel extends JPanel {
    protected final MainFrame frame;

    protected interface UserAction {
        void run() throws SCERSException;
    }

    protected BasePanel(MainFrame frame, String title) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
        JButton backButton = new JButton("Back to home");
        backButton.addActionListener(e -> frame.goHome());

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.add(titleLabel, BorderLayout.WEST);
        titleBar.add(backButton, BorderLayout.EAST);
        add(titleBar, BorderLayout.NORTH);
    }

    /* Reloads the screen, is called when the screen is opened and after every action */
    public abstract void refresh();

    /* Runs the action of a button, any problem or error is shown as a message instead of crashing */
    protected void runAction(UserAction action) {
        try {
            action.run();
        } catch (SCERSException | IllegalArgumentException e) {
            showError(e.getMessage());
        }
        refresh();
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Problem", JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "SmartRescue 2027", JOptionPane.INFORMATION_MESSAGE);
    }

    // input checks

    protected String requireText(String text, String fieldName) throws SCERSException {
        if (text == null || text.trim().isEmpty()) {
            throw new SCERSException(fieldName + " is required");
        }
        return text.trim();
    }

    protected String requireText(JTextField field, String fieldName) throws SCERSException {
        return requireText(field.getText(), fieldName);
    }

    protected int readInt(String text, String fieldName, int min, int max) throws SCERSException {
        try {
            int value = Integer.parseInt(requireText(text, fieldName));
            if (value < min || value > max) {
                throw new SCERSException(fieldName + " must be between " + min + " and " + max);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new SCERSException(fieldName + " must be a whole number");
        }
    }

    /* An optional decimal number, an empty field counts as 0 */
    protected double readDouble(JTextField field, String fieldName, double min, double max) throws SCERSException {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        try {
            double value = Double.parseDouble(text);
            if (value < min || value > max) {
                throw new SCERSException(fieldName + " must be between " + min + " and " + max);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new SCERSException(fieldName + " must be a number");
        }
    }

    // Tables

    /* A read only table model */
    protected DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    protected JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    /* The value in the first column of the selected row */
    protected String selectedId(JTable table, String what) throws SCERSException {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new SCERSException("Please select " + what + " first");
        }
        return table.getValueAt(row, 0).toString();
    }
}