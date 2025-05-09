package flight;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class FeedbackForm extends JFrame {
    private JTextField nameField, emailField;
    private JComboBox<String> ageGroupBox;
    private JRadioButton[] ratingButtons;
    private JTextArea feedbackArea;
    private JCheckBox robotCheckBox;
    private Connection conn;
    private String customerId;
    private boolean isSubmitted = false;

    public FeedbackForm(String customerId) {
        this.customerId = customerId;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("✈️ Flight Booking - Feedback Form");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Main container with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(240, 248, 255); // AliceBlue
                Color color2 = new Color(230, 240, 255); // Lighter blue
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = createFormPanel();
        mainPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        connectToDatabase();
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Title Label
        JLabel titleLabel = new JLabel("✈️ Share Your Flight Experience");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Customer ID and Logout Panel
        JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        customerPanel.setOpaque(false);

        String displayText = (this.customerId != null && !this.customerId.isEmpty()) ?
                "Customer ID: " + this.customerId : "Guest User";
        JLabel customerLabel = new JLabel(displayText);
        customerLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        customerLabel.setForeground(new Color(70, 70, 70));

        if (this.customerId != null && !this.customerId.isEmpty()) {
            JButton logoutButton = new JButton("🚪 Logout");
            logoutButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            logoutButton.setForeground(Color.WHITE);
            logoutButton.setBackground(new Color(220, 53, 69));
            logoutButton.setFocusPainted(false);
            logoutButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
            logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            logoutButton.addActionListener(e -> logout());

            customerPanel.add(customerLabel);
            customerPanel.add(logoutButton);
        } else {
            customerPanel.add(customerLabel);
        }

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(customerPanel, BorderLayout.SOUTH);

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 220, 255)),
                new EmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI Emoji", Font.PLAIN, 18);
        Font fieldFont = new Font("Segoe UI Emoji", Font.PLAIN, 16);

        // Name Field
        addFormField(formPanel, gbc, 0, "👤 Full Name:", labelFont);
        nameField = createStyledTextField(fieldFont);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        // Email Field
        gbc.gridx = 0; gbc.gridy = 1;
        addFormField(formPanel, gbc, 1, "📧 Email Address:", labelFont);
        emailField = createStyledTextField(fieldFont);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        // Age Group
        gbc.gridx = 0; gbc.gridy = 2;
        addFormField(formPanel, gbc, 2, "🎂 Age Group:", labelFont);
        String[] ageGroups = {"Under 18", "18-24", "25-34", "35-44", "45-54", "55-64", "65+"};
        ageGroupBox = new JComboBox<>(ageGroups);
        styleComboBox(ageGroupBox, fieldFont);
        gbc.gridx = 1;
        formPanel.add(ageGroupBox, gbc);

        // Rating
        gbc.gridx = 0; gbc.gridy = 3;
        addFormField(formPanel, gbc, 3, "⭐ Flight Experience Rating:", labelFont);
        JPanel ratingPanel = createRatingPanel(fieldFont);
        gbc.gridx = 1;
        formPanel.add(ratingPanel, gbc);

        // Feedback
        gbc.gridx = 0; gbc.gridy = 4;
        addFormField(formPanel, gbc, 4, "💬 Additional Feedback:", labelFont);
        feedbackArea = createStyledTextArea(fieldFont);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(feedbackArea), gbc);

        // Robot Checkbox
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        robotCheckBox = new JCheckBox("🤖 I confirm this feedback is genuine and I'm not a robot");
        styleCheckBox(robotCheckBox, fieldFont);
        formPanel.add(robotCheckBox, gbc);

        return formPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        // Back Button
        JButton backButton = createStyledButton("⬅️ Back to Dashboard", new Color(100, 149, 237));
        backButton.addActionListener(e -> goBackToMainPage());

        // Reset Button
        JButton resetButton = createStyledButton("🔄 Clear Form", new Color(255, 165, 0));
        resetButton.addActionListener(e -> resetForm());

        // Submit Button
        JButton submitButton = createStyledButton("✅ Submit Feedback", new Color(50, 205, 50));
        submitButton.addActionListener(e -> submitFeedback());

        buttonPanel.add(backButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(submitButton);

        return buttonPanel;
    }

    private JPanel createRatingPanel(Font font) {
        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        ratingPanel.setOpaque(false);

        ratingButtons = new JRadioButton[5];
        ButtonGroup group = new ButtonGroup();
        String[] ratingLabels = {"😡 Poor", "😕 Fair", "😐 Average", "😊 Good", "😍 Excellent"};

        for (int i = 0; i < 5; i++) {
            ratingButtons[i] = new JRadioButton(ratingLabels[i]);
            ratingButtons[i].setFont(font);
            ratingButtons[i].setOpaque(false);
            ratingButtons[i].setFocusPainted(false);
            ratingButtons[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            group.add(ratingButtons[i]);
            ratingPanel.add(ratingButtons[i]);
        }

        return ratingPanel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, Font font) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(font);
        label.setForeground(new Color(0, 51, 102));
        panel.add(label, gbc);
    }

    private JTextField createStyledTextField(Font font) {
        JTextField textField = new JTextField(25);
        textField.setFont(font);
        textField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240)),
                new EmptyBorder(8, 10, 8, 10)
        ));
        textField.setBackground(Color.WHITE);
        return textField;
    }

    private JTextArea createStyledTextArea(Font font) {
        JTextArea textArea = new JTextArea(5, 25);
        textArea.setFont(font);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240)),
                new EmptyBorder(8, 10, 8, 10)
        ));
        textArea.setBackground(Color.WHITE);
        return textArea;
    }

    private void styleComboBox(JComboBox<String> comboBox, Font font) {
        comboBox.setFont(font);
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240)),
                new EmptyBorder(5, 10, 5, 10)
        ));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
    }

    private void styleCheckBox(JCheckBox checkBox, Font font) {
        checkBox.setFont(font);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
        checkBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(220, 45));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bgColor.darker(), 1),
                new EmptyBorder(5, 15, 5, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new UserLogin();
        }
    }

    private void goBackToMainPage() {
        if (!isSubmitted) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "You haven't submitted your feedback yet. Are you sure you want to leave?",
                    "Unsaved Feedback",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        this.dispose();
        if (customerId != null && !customerId.isEmpty()) {
            new MainPage(customerId);
        } else {
            new UserLogin();
        }
    }

    private void connectToDatabase() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
        } catch (SQLException e) {
            showErrorDialog("Database Connection Error", "❌ Could not connect to database.");
            e.printStackTrace();
        }
    }

    private boolean validateForm() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showErrorDialog("Validation Error", "⚠️ Please enter your name.");
            nameField.requestFocus();
            return false;
        }
        if (name.length() > 100) {
            showErrorDialog("Validation Error", "⚠️ Name must be 100 characters or less.");
            nameField.requestFocus();
            return false;
        }

        String email = emailField.getText().trim();
        if (email.isEmpty() || !isValidEmail(email)) {
            showErrorDialog("Validation Error", "⚠️ Please enter a valid email address.");
            emailField.requestFocus();
            return false;
        }
        if (email.length() > 100) {
            showErrorDialog("Validation Error", "⚠️ Email must be 100 characters or less.");
            emailField.requestFocus();
            return false;
        }

        if (customerId != null && customerId.length() > 10) {
            showErrorDialog("Validation Error", "⚠️ Customer ID is too long.");
            return false;
        }

        if (getSelectedRating() == -1) {
            showErrorDialog("Validation Error", "⚠️ Please rate your flight experience.");
            return false;
        }

        if (!robotCheckBox.isSelected()) {
            showErrorDialog("Validation Error", "❌ Please confirm you're not a robot.");
            robotCheckBox.requestFocus();
            return false;
        }

        return true;
    }
    private void showThankYouMessage() {
        JPanel thankYouPanel = new JPanel(new BorderLayout());
        thankYouPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel thankYouLabel = new JLabel("❤️ Thank You for Your Feedback! ❤️");
        thankYouLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        thankYouLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel messageLabel = new JLabel("We appreciate your time and valuable input.");
        messageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        thankYouPanel.add(thankYouLabel, BorderLayout.CENTER);
        thankYouPanel.add(messageLabel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(
                this,
                thankYouPanel,
                "Feedback Submitted",
                JOptionPane.PLAIN_MESSAGE
        );

        // Clear the form after showing thank you message
        resetForm();
    }

    private void submitFeedback() {
        if (!validateForm()) {
            return;
        }

        String sql = "INSERT INTO feedback (name, email, age_group, rating, feedback_text, submission_date, customer_id) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nameField.getText().trim());
            stmt.setString(2, emailField.getText().trim());
            stmt.setString(3, (String) ageGroupBox.getSelectedItem());
            stmt.setInt(4, getSelectedRating());

            String feedbackText = feedbackArea.getText().trim();
            if (feedbackText.isEmpty()) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, feedbackText);
            }

            if (customerId != null && !customerId.isEmpty()) {
                stmt.setString(6, customerId);
            } else {
                stmt.setNull(6, Types.VARCHAR);
            }

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating feedback failed, no rows affected.");
            }

            showThankYouMessage();
            isSubmitted = true;

        } catch (SQLException e) {
            handleDatabaseError(e);
        }
    }
    private void handleDatabaseError(SQLException e) {
        String errorMessage;
        switch (e.getErrorCode()) {
            case 1062:
                errorMessage = "This feedback appears to be a duplicate.";
                break;
            case 1406:
                errorMessage = "One or more fields exceed maximum length:\n" +
                        "- Name: 100 chars\n- Email: 100 chars\n- Customer ID: 10 chars";
                break;
            default:
                errorMessage = "Database error: " + e.getMessage();
        }
        showErrorDialog("Submission Error", errorMessage);
        e.printStackTrace();
    }

    private int getSelectedRating() {
        for (int i = 0; i < ratingButtons.length; i++) {
            if (ratingButtons[i].isSelected()) {
                return i + 1;
            }
        }
        return -1;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    private void resetForm() {
        nameField.setText("");
        emailField.setText("");
        ageGroupBox.setSelectedIndex(0);
        feedbackArea.setText("");
        for (JRadioButton btn : ratingButtons) {
            btn.setSelected(false);
        }
        robotCheckBox.setSelected(false);
    }

    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String currentUserId = "test123";
            new FeedbackForm(currentUserId);
        });
    }
}