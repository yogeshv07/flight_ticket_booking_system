package flight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class UserLogin extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JLabel lblHeading;
    private Timer typingTimer;
    private int charIndex = 0;
    private String headingText = "User Login ✈️";
    private JPanel loginPanel;
    private Timer slideTimer;
    private int panelX;

    public UserLogin() {
        setTitle("User Login");

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        // Set background image
        String imagePath = "C:\\Users\\Gopinath\\OneDrive\\Desktop\\ss.jpg";
        BackgroundPanel backgroundPanel = new BackgroundPanel(imagePath, false);
        setContentPane(backgroundPanel);
        backgroundPanel.setLayout(null);

        // Create login panel
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(255, 255, 255, 230)); // Semi-transparent
        loginPanel.setBounds(-600, 150, 600, 500); // Start off-screen left
        backgroundPanel.add(loginPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        lblHeading = new JLabel("");
        lblHeading.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        lblHeading.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginPanel.add(lblHeading, gbc);
        animateTyping();

        JLabel lblUser = new JLabel("👤 Username:");
        lblUser.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        txtUsername = new JTextField(18);
        txtUsername.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        txtUsername.setToolTipText("Enter your username");
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        loginPanel.add(lblUser, gbc);
        gbc.gridx = 1;
        loginPanel.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("🔒 Password:");
        lblPass.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        txtPassword = new JPasswordField(18);
        txtPassword.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        txtPassword.setToolTipText("Enter your password");
        gbc.gridy = 2;
        gbc.gridx = 0;
        loginPanel.add(lblPass, gbc);
        gbc.gridx = 1;
        loginPanel.add(txtPassword, gbc);

        chkShowPassword = new JCheckBox("👁️ Show Password");
        chkShowPassword.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        chkShowPassword.setOpaque(false);
        chkShowPassword.setForeground(Color.BLACK);
        chkShowPassword.setToolTipText("Click to show or hide password");
        chkShowPassword.addActionListener(e -> togglePasswordVisibility());
        gbc.gridy = 3;
        gbc.gridx = 1;
        loginPanel.add(chkShowPassword, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        loginPanel.add(buttonPanel(), gbc);




        setVisible(true);
        animatePanelSlide();
    }




    private void animateTyping() {
        typingTimer = new Timer(100, e -> {
            if (charIndex < headingText.length()) {
                lblHeading.setText(lblHeading.getText() + headingText.charAt(charIndex));
                charIndex++;
            } else {
                typingTimer.stop();
            }
        });
        typingTimer.start();
    }

    private JPanel buttonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setOpaque(false);

        JButton btnLogin = createAnimatedButton("✅ Login");
        JButton btnRegister = createAnimatedButton("📝 Register");
        JButton btnAdmin = createAnimatedButton("🛠️ Admin");

        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> register());
        btnAdmin.addActionListener(e -> adminLogin());

        panel.add(btnLogin);
        panel.add(btnRegister);
        panel.add(btnAdmin);

        return panel;
    }

    private JButton createAnimatedButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(160, 45));
        button.setFocusPainted(false);
        button.setBackground(new Color(0, 102, 204));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(30, 144, 255));
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(new Color(0, 102, 204));
            }
        });

        return button;
    }

    private void login() {
        String name = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || password.isEmpty()) {
            showStyledMessage("❌ Username and Password cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = Database.getConnection()) {
            String query = "SELECT * FROM customers WHERE name=?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String dbPassword = rs.getString("password");  // Read password from database
                if (dbPassword != null && dbPassword.equals(password)) {  // Compare password
                    String customerId = rs.getString("customer_id");
                    showStyledMessage("✅ Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new MainPage(customerId);
                    dispose();
                } else {
                    showStyledMessage("❌ Invalid Password", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                showStyledMessage("❌ Username not found", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            showStyledMessage("❌ Login Failed. Try Again.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }



    private void register() {
        new UserRegistration(); // Open registration
        dispose();
    }

    private void adminLogin() {
        new AdminLogin(); // Open admin login
        dispose();
    }

    private void togglePasswordVisibility() {
        txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : '*');
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI Emoji", Font.BOLD, 20));
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI Emoji", Font.PLAIN, 16));
        UIManager.put("OptionPane.background", new Color(240, 248, 255));
        UIManager.put("Panel.background", new Color(240, 248, 255));
        UIManager.put("OptionPane.messageForeground", Color.DARK_GRAY);

        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    private void animatePanelSlide() {
        panelX = -600;
        int targetX = (getWidth() - 600) / 2;
        int speed = 10; // speed of movement

        slideTimer = new Timer(5, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (panelX < targetX) {
                    panelX += speed;
                    if (panelX > targetX) {
                        panelX = targetX;
                    }
                    loginPanel.setLocation(panelX, 150);
                } else {
                    slideTimer.stop();
                }
            }
        });
        slideTimer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(UserLogin::new);
    }
}
