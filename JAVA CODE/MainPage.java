

package flight;

import javax.swing.*;
import java.awt.*;

public class MainPage extends JFrame {

    private final String[] labels = {
            "🎫 Book Ticket",
            "❌ Ticket Cancellation",
            "🔍 View Ticket Details",
            "💼 Wallet",
            "🧾 Generate Ticket"
    };

    private final Color[] colors = {
            new Color(144, 238, 144),
            new Color(255, 160, 122),
            new Color(173, 216, 230),
            new Color(255, 255, 153),
            new Color(220, 208, 255)
    };

    private final AnimatedButton[] animatedButtons = new AnimatedButton[labels.length];
    private final JButton btnLogout = new JButton("🚪 Logout");
    private final String customerId;

    public MainPage(String customerId) {
        this.customerId = customerId;

        setTitle("🏠 Main Menu");
        setUndecorated(false);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(null);
        getContentPane().setBackground(new Color(250, 250, 250));

        // Header Panel with customer info and logout button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(230, 240, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        headerPanel.setBounds(0, 0, getWidth(), 60);

        // Customer Label
        JLabel lblCustomer = new JLabel("👤 Welcome, Customer ID: " + customerId);
        lblCustomer.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        lblCustomer.setForeground(new Color(33, 37, 41));
        headerPanel.add(lblCustomer, BorderLayout.WEST);

        // Logout Button
        btnLogout.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btnLogout.setBackground(new Color(220, 53, 69));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logout());
        headerPanel.add(btnLogout, BorderLayout.EAST);

        add(headerPanel);

        // Create and style main buttons
        for (int i = 0; i < labels.length; i++) {
            animatedButtons[i] = new AnimatedButton(labels[i], colors[i]);
            animatedButtons[i].setSize(400, 80);
            animatedButtons[i].setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
            add(animatedButtons[i]);

            final int index = i;
            animatedButtons[i].addActionListener(e -> {
                switch (index) {
                    case 0:
                        new TicketMainPage(customerId);
                        dispose();
                        break;
                    case 1:
                        new CancelTicketPage(customerId);
                        dispose();
                        break;
                    case 2:
                        new ViewTicketDetails(customerId);
                        dispose();
                        break;
                    case 3:
                        new Wallet(customerId);
                        dispose();
                        break;
                    case 4:
                        new BookingBillGenerator(customerId, this);
                        dispose();
                        break;
                }
            });
        }



        // Center all components after display
        SwingUtilities.invokeLater(() -> {
            int centerX = getWidth() / 2 - 200;
            int startY = getHeight() / 4;

            for (int i = 0; i < animatedButtons.length; i++) {
                animatedButtons[i].setLocation(centerX, startY + i * 100);
            }

            headerPanel.setSize(getWidth(), 60);
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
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
            dispose();
            new UserLogin(); // Return to login page
        }
    }

    private void goBack() {
        dispose();
        new UserLogin();
    }

    // Custom Animated Button
    class AnimatedButton extends JButton {
        private final Color baseColor;

        public AnimatedButton(String text, Color color) {
            super(text);
            this.baseColor = color;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setForeground(Color.DARK_GRAY);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Shadow
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 30, 30);

            // Gradient background
            GradientPaint gradient = new GradientPaint(0, 0, baseColor.brighter(), getWidth(), getHeight(), baseColor.darker());
            g2.setPaint(gradient);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

            super.paintComponent(g2);
            g2.dispose();
        }
    }
}

