package flight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import flight.BackgroundPanel;


public class AdminLogin extends JFrame {
    private JTextField txtAdmin;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JLabel lblHeading;
    private Timer typingTimer;
    private int charIndex = 0;
    private String headingText = "Admin Login 🛠️";
    private JPanel loginPanel;

    public AdminLogin() {
        setTitle("Admin Login");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        String imagePath = "C:\\Users\\Gopinath\\OneDrive\\Desktop\\ss.jpg";
        BackgroundPanel backgroundPanel = new BackgroundPanel(imagePath, false);

        setContentPane(backgroundPanel);
        backgroundPanel.setLayout(null);

        // Login panel on top of background
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(255, 255, 255, 230)); // Semi-transparent white
        loginPanel.setBounds(-600, 100, 600, 500); // Start off-screen left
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

        JLabel lblUser = new JLabel("🧑‍💼 Admin Name:");
        lblUser.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        txtAdmin = new JTextField(18);
        txtAdmin.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        txtAdmin.setToolTipText("Enter Admin Username");
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        loginPanel.add(lblUser, gbc);
        gbc.gridx = 1;
        loginPanel.add(txtAdmin, gbc);

        JLabel lblPass = new JLabel("🔐 Password:");
        lblPass.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        txtPassword = new JPasswordField(18);
        txtPassword.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        txtPassword.setToolTipText("Enter Admin Password");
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
        SwingUtilities.invokeLater(this::animatePanelSlide);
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
        btnLogin.setToolTipText("Click to Login as Admin");
        JButton btnBack = createAnimatedButton("⬅️ Back");
        btnBack.setToolTipText("Go back to user login");

        btnLogin.addActionListener(e -> login());
        btnBack.addActionListener(e -> goBack());

        panel.add(btnLogin);
        panel.add(btnBack);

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
        String admin = txtAdmin.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (admin.isEmpty() || password.isEmpty()) {
            showStyledMessage("❌ Admin name and Password cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = Database.getConnection()) {
            String query = "SELECT COUNT(*) FROM admins WHERE username=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, admin);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next() && rs.getInt(1) == 1) {
                showStyledMessage("✅ Admin Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                new AdminMainPage(); // Replace with your Admin main page class
                dispose();
            } else {
                showStyledMessage("❌ Invalid Admin Name or Password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            showStyledMessage("❌ Login Failed. Try Again.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void goBack() {
        new UserLogin(); // Replace with your User login class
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
        int startX = -600;
        int finalX = (getWidth() - 600) / 2;
        int duration = 1000;
        int delay = 10;

        Timer timer = new Timer(delay, null);
        long startTime = System.currentTimeMillis();

        timer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            double progress = Math.min(1.0, (double) elapsed / duration);
            double ease = 1 - Math.pow(1 - progress, 3);

            int currentX = (int) (startX + (finalX - startX) * ease);
            loginPanel.setLocation(currentX, 100);

            if (progress >= 1.0) {
                timer.stop();
            }
        });

        timer.start();
    }
}


