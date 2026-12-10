package gui;

import user.User;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;

/* The application window that shows the home screen, where each actor opens their own screen, and swaps between the screens with a CardLayout */
public class MainFrame extends JFrame {
    private static final String HOME = "home";
    private static final String ROLE = "role";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private BasePanel currentPanel;
    private User currentUser;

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

}