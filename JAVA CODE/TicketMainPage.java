

package flight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TicketMainPage extends JFrame {
    private JButton oneWayBtn, roundTripBtn, btnBack;
    private String customerId;

    // Constructor that receives customerId as parameter
    public TicketMainPage(String customerId) {
        this.customerId = customerId; // Store customerId to pass to other classes

        setTitle("🎫 Ticket Booking Main Page");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // Center panel to hold the buttons
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);

        // GridBagConstraints for button layout
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font font = new Font("Segoe UI Emoji", Font.BOLD, 26);

        // Buttons for One Way and Round Trip bookings
        oneWayBtn = new JButton("🛫 One Way Flight Booking");
        roundTripBtn = new JButton("🔁 Round Trip Flight Booking");

        // Style the buttons
        styleButton(oneWayBtn, new Color(173, 216, 230), new Color(135, 206, 235));
        styleButton(roundTripBtn, new Color(144, 238, 144), new Color(60, 179, 113));

        // Set font for the buttons
        oneWayBtn.setFont(font);
        roundTripBtn.setFont(font);

        // Add buttons to the center panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(oneWayBtn, gbc);

        gbc.gridy = 1;
        centerPanel.add(roundTripBtn, gbc);

        // Add center panel to the frame
        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel with "Back" button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.WHITE);

        btnBack = new JButton("⏪ Back");
        btnBack.setBackground(Color.LIGHT_GRAY);
        btnBack.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        btnBack.setFocusPainted(false);
        btnBack.setPreferredSize(new Dimension(150, 50));

        // Back button action to go back to the MainPage
        btnBack.addActionListener(e -> {
            new MainPage(customerId);  // Pass customerId when going back
            dispose(); // Dispose current window
        });

        bottomPanel.add(btnBack);
        add(bottomPanel, BorderLayout.SOUTH);

        // Action listeners for the buttons to open booking pages
        oneWayBtn.addActionListener(e -> {
            // Here you should pass the flight details to the OneWayFlightBooking constructor
            String customerID = "F001";  // Example outbound flight ID
            // Example price for first class

            new OneWayFlightBooking(customerId);  // Pass all details
            dispose(); // Close the current window
        });

        roundTripBtn.addActionListener(e -> {


            new RoundTripFlightBooking(customerId); // Pass all details
            dispose(); // Close the current window
        });

        // Make the frame visible
        setVisible(true);
    }

    // Helper function to style the buttons
    private void styleButton(JButton button, Color normalColor, Color hoverColor) {
        button.setBackground(normalColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        // Change button background on mouse hover
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(normalColor);
            }
        });
    }
}
