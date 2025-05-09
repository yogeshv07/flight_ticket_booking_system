package flight;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class AdminMainPage extends JFrame {

    public AdminMainPage() {
        // Frame setup with white background
        setTitle("🛫 Flight Admin Dashboard");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // Main panel with white background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JLabel titleLabel = new JLabel("🛫 Flight Administration Dashboard");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 51, 102));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        timeLabel.setForeground(new Color(70, 70, 70));
        updateTime(timeLabel);
        headerPanel.add(timeLabel, BorderLayout.EAST);

        Timer timer = new Timer(1000, e -> updateTime(timeLabel));
        timer.start();

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center panel with cards
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Create admin cards
        AdminCard cardCustomers = new AdminCard("👥", "Manage Customers",
                "View, add, edit customer accounts", new Color(100, 149, 237));
        AdminCard cardFlights = new AdminCard("✈️", "Manage Flights",
                "Schedule and update flight information", new Color(144, 238, 144));
        AdminCard cardReports = new AdminCard("📊", "Generate Reports",
                "Create system reports and analytics", new Color(255, 204, 153));

        // Add cards to center panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(cardCustomers, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        centerPanel.add(cardFlights, gbc);
        gbc.gridx = 2;
        gbc.gridy = 0;
        centerPanel.add(cardReports, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom panel for logout button - improved layout
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(20, 0, 40, 0));

        GridBagConstraints gbcBottom = new GridBagConstraints();
        gbcBottom.gridx = 0;
        gbcBottom.gridy = 0;
        gbcBottom.insets = new Insets(0, 0, 0, 0);

        JButton btnLogout = createModernButton("🚪 Logout", new Color(220, 53, 69), 180, 50);
        bottomPanel.add(btnLogout, gbcBottom);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Action Listeners with proper transitions
        cardCustomers.addActionListener(e -> navigateTo(new ManageCustomers()));
        cardFlights.addActionListener(e -> navigateTo(new ManageFlights()));
        cardReports.addActionListener(e -> navigateTo(new GenerateReports()));

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Confirm Logout",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                navigateTo(new AdminLogin());
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void navigateTo(JFrame nextFrame) {
        // Ensure the new frame has white background
        nextFrame.getContentPane().setBackground(Color.WHITE);

        // Create a white transition panel
        JPanel transitionPanel = new JPanel();
        transitionPanel.setBackground(Color.WHITE);
        transitionPanel.setSize(getSize());
        setGlassPane(transitionPanel);
        transitionPanel.setVisible(true);

        // Close current frame after a short delay
        Timer timer = new Timer(100, e -> {
            dispose();
            nextFrame.setVisible(true);
            ((Timer) e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void updateTime(JLabel timeLabel) {
        timeLabel.setText(new java.util.Date().toString());
    }

    private JButton createModernButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2.setColor(new Color(0, 0, 0, 20));
                g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 20, 20);

                // Button fill
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                super.paintComponent(g2);
                g2.dispose();
            }
        };

        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(width, height));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(255, 255, 255, 200));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(Color.WHITE);
            }
        });

        return button;
    }

    class AdminCard extends JPanel {
        private final Color baseColor;
        private final String emoji;
        private final String title;
        private final String description;

        public AdminCard(String emoji, String title, String description, Color baseColor) {
            this.emoji = emoji;
            this.title = title;
            this.description = description;
            this.baseColor = baseColor;

            setPreferredSize(new Dimension(300, 250));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(false);
            setBorder(new EmptyBorder(2, 2, 2, 2));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBorder(new LineBorder(baseColor.darker(), 2));
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBorder(new EmptyBorder(2, 2, 2, 2));
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Shadow
            g2d.setColor(new Color(0, 0, 0, 20));
            g2d.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 20, 20);

            // Card background
            g2d.setColor(baseColor);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            // Emoji
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
            FontMetrics fm = g2d.getFontMetrics();
            int emojiWidth = fm.stringWidth(emoji);
            g2d.setColor(Color.WHITE);
            g2d.drawString(emoji, (getWidth() - emojiWidth) / 2, 80);

            // Title
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 22));
            fm = g2d.getFontMetrics();
            int titleWidth = fm.stringWidth(title);
            g2d.setColor(Color.WHITE);
            g2d.drawString(title, (getWidth() - titleWidth) / 2, 140);

            // Description - Improved text wrapping and alignment
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2d.setColor(Color.WHITE);

            // Calculate text position
            int textX = 30;
            int textY = 160;
            int maxWidth = getWidth() - 60;
            int lineHeight = g2d.getFontMetrics().getHeight();

            // Split text into words
            String[] words = description.split(" ");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                // Test if adding the word would exceed the width
                if (g2d.getFontMetrics().stringWidth(currentLine + word) < maxWidth) {
                    currentLine.append(word).append(" ");
                } else {
                    // Draw the current line and move to next line
                    int lineWidth = g2d.getFontMetrics().stringWidth(currentLine.toString());
                    g2d.drawString(currentLine.toString(), (getWidth() - lineWidth) / 2, textY);
                    textY += lineHeight;
                    currentLine = new StringBuilder(word + " ");
                }
            }

            // Draw the last line
            if (!currentLine.toString().isEmpty()) {
                int lineWidth = g2d.getFontMetrics().stringWidth(currentLine.toString());
                g2d.drawString(currentLine.toString(), (getWidth() - lineWidth) / 2, textY);
            }
        }

        public void addActionListener(ActionListener listener) {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1) { // Only left click
                        listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, ""));
                    }
                }
            });
        }
    }
}