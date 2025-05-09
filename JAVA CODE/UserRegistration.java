package flight;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Calendar;
import java.util.regex.*;
import com.toedter.calendar.JDateChooser;

public class UserRegistration extends JFrame {
    private JTextField txtCustomerId, txtName, txtNic, txtPassport, txtAddress, txtContact, txtGmail;
    private JPasswordField txtPassword, txtConfirmPassword;
    private JDateChooser dobChooser;
    private JRadioButton rbMale, rbFemale, rbOther;
    private ButtonGroup genderGroup;

    public UserRegistration() {
        setTitle("📝 User Registration");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Background Panel
        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\Gopinath\\OneDrive\\Desktop\\ss.jpg", true);
        backgroundPanel.setLayout(new GridBagLayout());
        setContentPane(backgroundPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ==================== HEADING PANEL ====================
        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setOpaque(false);
        headingPanel.setBorder(new EmptyBorder(20, 0, 30, 0));

        // Main heading label
        JLabel headingLabel = new JLabel("✈️  USER REGISTRATION", SwingConstants.CENTER);
        headingLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 36));
        headingLabel.setForeground(new Color(25, 25, 112));

        // Subheading
        JLabel subHeading = new JLabel("Create your account to book flights", SwingConstants.CENTER);
        subHeading.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        subHeading.setForeground(new Color(70, 130, 180));

        // Underline
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setForeground(new Color(100, 149, 237));
        separator.setPreferredSize(new Dimension(700, 3));

        // Add components to heading panel
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(headingLabel);
        textPanel.add(subHeading);

        headingPanel.add(textPanel, BorderLayout.CENTER);
        headingPanel.add(separator, BorderLayout.SOUTH);

        // Add heading to main panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        backgroundPanel.add(headingPanel, gbc);
        gbc.gridwidth = 1;

        Font labelFont = new Font("Segoe UI Emoji", Font.BOLD, 18);
        Font textFont = new Font("Segoe UI Emoji", Font.PLAIN, 16);

        // Customer ID
        addComponent(new JLabel("🆔 Customer ID:"), gbc, 0, 1, labelFont, backgroundPanel);
        txtCustomerId = new JTextField(generateCustomerId());
        txtCustomerId.setEditable(false);
        addComponent(txtCustomerId, gbc, 1, 1, textFont, backgroundPanel);

        // Name
        addComponent(new JLabel("👤 Full Name:"), gbc, 0, 2, labelFont, backgroundPanel);
        txtName = new JTextField();
        addComponent(txtName, gbc, 1, 2, textFont, backgroundPanel);

        // NIC
        addComponent(new JLabel("🪪 NIC No:"), gbc, 0, 3, labelFont, backgroundPanel);
        txtNic = new JTextField();
        addComponent(txtNic, gbc, 1, 3, textFont, backgroundPanel);

        // Passport
        addComponent(new JLabel("🛂 Passport ID:"), gbc, 0, 4, labelFont, backgroundPanel);
        txtPassport = new JTextField();
        addComponent(txtPassport, gbc, 1, 4, textFont, backgroundPanel);

        // Address
        addComponent(new JLabel("🏠 Address:"), gbc, 0, 5, labelFont, backgroundPanel);
        txtAddress = new JTextField();
        addComponent(txtAddress, gbc, 1, 5, textFont, backgroundPanel);

        // DOB
        addComponent(new JLabel("📅 Date of Birth:"), gbc, 0, 6, labelFont, backgroundPanel);
        dobChooser = new JDateChooser();
        dobChooser.setDateFormatString("yyyy-MM-dd");
        dobChooser.setFont(textFont);
        dobChooser.setPreferredSize(new Dimension(200, 30));
        addComponent(dobChooser, gbc, 1, 6, textFont, backgroundPanel);

        // Gender - Fixed implementation
        addComponent(new JLabel("🚻 Gender:"), gbc, 0, 7, labelFont, backgroundPanel);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        genderPanel.setOpaque(false);

        // Initialize radio buttons
        rbMale = new JRadioButton("👨 Male");
        rbFemale = new JRadioButton("👩 Female");
        rbOther = new JRadioButton("⚧️ Other");

        // Style radio buttons
        styleRadioButton(rbMale);
        styleRadioButton(rbFemale);
        styleRadioButton(rbOther);

        // Create button group and add radio buttons
        genderGroup = new ButtonGroup();
        genderGroup.add(rbMale);
        genderGroup.add(rbFemale);
        genderGroup.add(rbOther);

        // Add to panel
        genderPanel.add(rbMale);
        genderPanel.add(rbFemale);
        genderPanel.add(rbOther);

        addComponent(genderPanel, gbc, 1, 7, textFont, backgroundPanel);

        // Contact
        addComponent(new JLabel("📞 Contact No:"), gbc, 0, 8, labelFont, backgroundPanel);
        txtContact = new JTextField();
        addComponent(txtContact, gbc, 1, 8, textFont, backgroundPanel);

        // Gmail
        addComponent(new JLabel("📧 Email ID:"), gbc, 0, 9, labelFont, backgroundPanel);
        txtGmail = new JTextField();
        addComponent(txtGmail, gbc, 1, 9, textFont, backgroundPanel);

        // Password
        addComponent(new JLabel("🔒 Password:"), gbc, 0, 10, labelFont, backgroundPanel);
        txtPassword = new JPasswordField();
        addComponent(txtPassword, gbc, 1, 10, textFont, backgroundPanel);

        // Confirm Password
        addComponent(new JLabel("🔐 Confirm Password:"), gbc, 0, 11, labelFont, backgroundPanel);
        txtConfirmPassword = new JPasswordField();
        addComponent(txtConfirmPassword, gbc, 1, 11, textFont, backgroundPanel);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);

        JButton btnAdd = createStyledButton("✅ Register", new Color(46, 139, 87));
        JButton btnCancel = createStyledButton("❌ Cancel", new Color(220, 20, 60));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnCancel);

        gbc.gridx = 0;
        gbc.gridy = 12;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        backgroundPanel.add(buttonPanel, gbc);
        gbc.gridwidth = 1;

        // Button actions
        btnAdd.addActionListener(e -> addCustomer());
        btnCancel.addActionListener(e -> {
            dispose();
            new UserLogin();
        });

        // Add keyboard shortcut for ESC to close window
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new UserLogin();
            }
        });

        setVisible(true);
    }

    private void styleRadioButton(JRadioButton radio) {
        radio.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        radio.setBackground(new Color(240, 248, 255));
        radio.setOpaque(false);
        radio.setFocusPainted(false);
        radio.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(200, 45));
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 50), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void addComponent(Component component, GridBagConstraints gbc, int x, int y, Font font, JPanel panel) {
        if (component instanceof JLabel || component instanceof JTextField ||
                component instanceof JDateChooser || component instanceof JPasswordField) {
            component.setFont(font);
        }
        gbc.gridx = x;
        gbc.gridy = y;
        panel.add(component, gbc);
    }

    private String generateCustomerId() {
        int randomNum = (int) (Math.random() * 9000) + 1000;
        return "CS" + randomNum;
    }

    private void addCustomer() {
        if (!validateAllFields()) {
            return;
        }

        // Get selected gender
        String gender = "";
        if (rbMale.isSelected()) {
            gender = "Male";
        } else if (rbFemale.isSelected()) {
            gender = "Female";
        } else if (rbOther.isSelected()) {
            gender = "Other";
        }

        java.util.Date selectedDate = dobChooser.getDate();
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO customers (customer_id, name, nic_no, passport_id, address, dob, gender, contact_no, gmail_id, password, confirm_password) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

            stmt.setString(1, txtCustomerId.getText());
            stmt.setString(2, txtName.getText());
            stmt.setString(3, txtNic.getText());
            stmt.setString(4, txtPassport.getText());
            stmt.setString(5, txtAddress.getText());
            stmt.setDate(6, new java.sql.Date(selectedDate.getTime()));
            stmt.setString(7, gender);
            stmt.setString(8, txtContact.getText());
            stmt.setString(9, txtGmail.getText());
            stmt.setString(10, new String(txtPassword.getPassword()));
            stmt.setString(11, new String(txtConfirmPassword.getPassword()));
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "🎉 Registration Successful!\nYour account has been created.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new UserLogin();

        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "⚠️ This email or NIC is already registered!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private boolean validateAllFields() {
        // Name validation
        if (txtName.getText().trim().isEmpty()) {
            showError("Name cannot be empty", txtName);
            return false;
        }
        if (!txtName.getText().matches("[a-zA-Z ]+")) {
            showError("Name should contain only letters and spaces", txtName);
            return false;
        }

        // NIC validation
        String nic = txtNic.getText().trim();
        if (nic.isEmpty()) {
            showError("NIC cannot be empty", txtNic);
            return false;
        }
        if (!(nic.matches("^[0-9]{9}[vVxX]$") || nic.matches("^[0-9]{12}$"))) {
            showError("Invalid NIC format. Use either:\n• Old format: 123456789V\n• New format: 123456789012", txtNic);
            return false;
        }

        // Passport validation
        String passport = txtPassport.getText().trim();
        if (!passport.isEmpty() && !passport.matches("^[A-Za-z][0-9]{7}$")) {
            showError("Passport should be 1 letter followed by 7 digits", txtPassport);
            return false;
        }

        // Address validation
        if (txtAddress.getText().trim().isEmpty()) {
            showError("Address cannot be empty", txtAddress);
            return false;
        }

        // Date of Birth validation
        if (dobChooser.getDate() == null) {
            showError("Please select Date of Birth", dobChooser);
            return false;
        }
        Calendar dob = Calendar.getInstance();
        dob.setTime(dobChooser.getDate());
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        if (today.get(Calendar.MONTH) < dob.get(Calendar.MONTH) ||
                (today.get(Calendar.MONTH) == dob.get(Calendar.MONTH) &&
                        today.get(Calendar.DAY_OF_MONTH) < dob.get(Calendar.DAY_OF_MONTH))) {
            age--;
        }
        if (age < 18) {
            showError("You must be at least 18 years old", dobChooser);
            return false;
        }

        // Gender validation - fixed implementation
        if (!rbMale.isSelected() && !rbFemale.isSelected() && !rbOther.isSelected()) {
            showError("Please select your gender", rbMale);
            return false;
        }

        // Contact number validation
        String contact = txtContact.getText().trim();
        if (contact.isEmpty()) {
            showError("Contact number cannot be empty", txtContact);
            return false;
        }
        if (!contact.matches("^(\\+91[\\-\\s]?)?[0]?(91)?[6789]\\d{9}$")) {
            showError("Invalid phone number format. Valid formats:\n• 9876543210\n• 09876543210\n• 919876543210\n• +919876543210\n• +91-9876543210", txtContact);
            return false;
        }

        // Email validation
        String email = txtGmail.getText().trim();
        if (!validateGmail(email)) {
            return false;
        }

        // Password validation
        String password = new String(txtPassword.getPassword());
        if (password.isEmpty()) {
            showError("Password cannot be empty", txtPassword);
            return false;
        }
        if (password.length() < 8) {
            showError("Password must be at least 8 characters", txtPassword);
            return false;
        }
        if (!password.matches(".*[A-Z].*")) {
            showError("Password must contain at least one uppercase letter", txtPassword);
            return false;
        }
        if (!password.matches(".*[a-z].*")) {
            showError("Password must contain at least one lowercase letter", txtPassword);
            return false;
        }
        if (!password.matches(".*[0-9].*")) {
            showError("Password must contain at least one digit", txtPassword);
            return false;
        }
        if (!password.matches(".*[@#$%^&+=].*")) {
            showError("Password must contain at least one special character (@#$%^&+=)", txtPassword);
            return false;
        }

        // Confirm password
        if (!password.equals(new String(txtConfirmPassword.getPassword()))) {
            showError("Passwords do not match", txtConfirmPassword);
            return false;
        }

        return true;
    }

    private boolean validateGmail(String email) {
        if (email.isEmpty()) {
            showError("Email cannot be empty", txtGmail);
            return false;
        }

        String emailRegex = "^[a-zA-Z0-9]+(?:[._%+-][a-zA-Z0-9]+)*@gmail\\.com$";
        Pattern pattern = Pattern.compile(emailRegex, Pattern.CASE_INSENSITIVE);

        if (email.length() > 254) {
            showError("Email is too long (max 254 characters)", txtGmail);
            return false;
        }

        if (email.toLowerCase().matches(".*@g(mai|mal|mil|mial|gmil)\\.com$")) {
            showError("Did you mean @gmail.com?", txtGmail);
            return false;
        }

        if (email.contains("..") || email.startsWith(".") || email.endsWith(".") ||
                email.contains("@.") || email.contains(".@")) {
            showError("Invalid email format", txtGmail);
            return false;
        }

        String[] parts = email.split("@");
        if (parts.length != 2) {
            showError("Email must contain exactly one @ symbol", txtGmail);
            return false;
        }

        String localPart = parts[0];
        String domain = parts[1];

        if (localPart.length() < 6 || localPart.length() > 64) {
            showError("Email username must be 6-64 characters", txtGmail);
            return false;
        }

        if (!domain.equalsIgnoreCase("gmail.com")) {
            showError("Only @gmail.com addresses are accepted", txtGmail);
            return false;
        }

        Matcher matcher = pattern.matcher(email);
        if (!matcher.matches()) {
            showError("Invalid Gmail format. Valid format: username@gmail.com\n" +
                    "Username can contain letters, numbers, and . _ % + -\n" +
                    "Cannot start/end with special characters", txtGmail);
            return false;
        }

        return true;
    }

    private void showError(String message, Component component) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
        component.requestFocusInWindow();
        if (component instanceof JTextComponent) {
            ((JTextComponent) component).selectAll();
        }
    }
}