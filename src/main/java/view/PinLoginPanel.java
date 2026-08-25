package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.function.Consumer;

import model.Staff;
import service.AuthService;

public class PinLoginPanel extends JPanel {

    private final AuthService authService = new AuthService();
    private final Consumer<Staff> onSuccess;

    private final StringBuilder pinBuffer = new StringBuilder();
    private final JLabel[] dots = new JLabel[4];
    private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);

    public PinLoginPanel(Consumer<Staff> onSuccess) {
        this.onSuccess = onSuccess;

        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Enter PIN");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel dotsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        for (int i = 0; i < 4; i++) {
            dots[i] = new JLabel("○");
            dots[i].setFont(dots[i].getFont().deriveFont(28f));
            dotsPanel.add(dots[i]);
        }

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel keypad = buildKeypad();

        center.add(title);
        center.add(Box.createVerticalStrut(15));
        center.add(dotsPanel);
        center.add(errorLabel);
        center.add(Box.createVerticalStrut(10));
        center.add(keypad);

        add(center);
    }

    private JPanel buildKeypad() {
        JPanel keypad = new JPanel(new GridLayout(4, 3, 8, 8));
        keypad.setMaximumSize(new Dimension(220, 280));

        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", ""};
        for (String key : keys) {
            if (key.isEmpty()) {
                keypad.add(new JLabel());
                continue;
            }
            JButton btn = new JButton(key);
            btn.setFont(btn.getFont().deriveFont(18f));
            if (key.equals("⌫")) {
                btn.addActionListener(this::handleBackspace);
            } else {
                btn.addActionListener(e -> handleDigit(key));
            }
            keypad.add(btn);
        }
        return keypad;
    }

    private void handleDigit(String digit) {
        if (pinBuffer.length() >= 4) return;
        pinBuffer.append(digit);
        updateDots();

        if (pinBuffer.length() == 4) {
            attemptLogin();
        }
    }

    private void handleBackspace(ActionEvent e) {
        if (pinBuffer.length() > 0) {
            pinBuffer.deleteCharAt(pinBuffer.length() - 1);
            updateDots();
        }
    }

    private void updateDots() {
        for (int i = 0; i < 4; i++) {
            dots[i].setText(i < pinBuffer.length() ? "●" : "○");
        }
    }

    private void attemptLogin() {
        String pin = pinBuffer.toString();
        try {
            Staff staff = authService.authenticate(pin);
            if (staff != null) {
                errorLabel.setText(" ");
                onSuccess.accept(staff);
            } else {
                showError("Wrong PIN, try again");
            }
        } catch (SQLException e) {
            showError("Login failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        pinBuffer.setLength(0);
        updateDots();
    }
}