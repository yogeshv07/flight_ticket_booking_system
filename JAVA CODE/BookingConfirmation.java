package flight;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BookingConfirmation extends JFrame {
    private String pnr;
    private String flightId;
    private double totalPrice;
    private int adults;
    private int children;
    private int infants;
    private String departureTime;
    private String arrivalTime;
    private String customerId;
    private int totalSeats;

    public BookingConfirmation(String pnr, String customerId, String flightId,
                               double totalPrice, int adults, int children, int infants,
                               String departureTime, String arrivalTime) {
        this.pnr = pnr;
        this.flightId = flightId;
        this.totalPrice = totalPrice;
        this.adults = adults;
        this.children = children;
        this.infants = infants;
        this.totalSeats = adults + children + infants;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.customerId = customerId;

        setTitle("🧾 Booking Confirmation");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(245, 250, 255));
        setLayout(new BorderLayout());

        // Top Header Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(70, 130, 180));
        JLabel header = new JLabel("Booking Confirmation");
        header.setFont(new Font("Segoe UI", Font.BOLD, 40));
        header.setForeground(Color.WHITE);
        topPanel.add(header);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel with GridBagLayout
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(245, 250, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 40, 20, 40);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("Segoe UI Emoji", Font.BOLD, 26);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 26);

        String bookingDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        addLabel("📌 PNR:", pnr, labelFont, valueFont, centerPanel, gbc);
        addLabel("✈️ Flight ID:", flightId, labelFont, valueFont, centerPanel, gbc);
        addLabel("🧑 Customer ID:", customerId, labelFont, valueFont, centerPanel, gbc);
        addLabel("💲 Total Price:", String.format("$%.2f", totalPrice), labelFont, valueFont, centerPanel, gbc);
        addLabel("👨 Adults:", String.valueOf(adults), labelFont, valueFont, centerPanel, gbc);
        addLabel("🧒 Children:", String.valueOf(children), labelFont, valueFont, centerPanel, gbc);
        addLabel("👶 Infants:", String.valueOf(infants), labelFont, valueFont, centerPanel, gbc);
        addLabel("🪑 Total Seats:", String.valueOf(totalSeats), labelFont, valueFont, centerPanel, gbc);
        addLabel("🕑 Departure Time:", departureTime, labelFont, valueFont, centerPanel, gbc);
        addLabel("🕓 Arrival Time:", arrivalTime, labelFont, valueFont, centerPanel, gbc);
        addLabel("📅 Booking Date:", bookingDate, labelFont, valueFont, centerPanel, gbc);

        // Pay Button
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(40, 20, 60, 20); // extra bottom space

        JButton payButton = new JButton("💳 Pay");
        payButton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
        payButton.setBackground(new Color(0, 120, 215));
        payButton.setForeground(Color.WHITE);
        payButton.setPreferredSize(new Dimension(220, 65));
        payButton.setFocusPainted(false);
        payButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        centerPanel.add(payButton, gbc);

        payButton.addActionListener(e -> {
            new PaymentPage(customerId, totalPrice, BookingConfirmation.this).setVisible(true);
            setVisible(false);
        });

        // ScrollPane wrapper
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    public void confirmBookingAfterPayment() {
        boolean saved = storeBookingDetails();
        if (saved) {
            JOptionPane.showMessageDialog(this, "✅ Booking confirmed successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Booking could not be saved. Please try again.");
            setVisible(true);
        }
    }

    private boolean storeBookingDetails() {
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/flight", "root", "gopi2006")) {

            con.setAutoCommit(false); // Start transaction

            try {
                String query = "INSERT INTO bookings (pnr, customer_id, flight_id, " +
                        "seat_number, status, total_price, booking_date, passenger_type) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement stmt = con.prepareStatement(query);

                // Add adult passengers
                for (int i = 0; i < adults; i++) {
                    addPassengerToBatch(stmt, "ADULT", i);
                }

                // Add child passengers
                for (int i = 0; i < children; i++) {
                    addPassengerToBatch(stmt, "CHILD", adults + i);
                }

                // Add infant passengers
                for (int i = 0; i < infants; i++) {
                    addPassengerToBatch(stmt, "INFANT", adults + children + i);
                }

                int[] results = stmt.executeBatch();
                for (int result : results) {
                    if (result == Statement.EXECUTE_FAILED) {
                        con.rollback();
                        JOptionPane.showMessageDialog(this,
                                "Failed to insert one or more passenger records",
                                "Database Error",
                                JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException ex) {
                con.rollback();
                JOptionPane.showMessageDialog(this,
                        "Error saving booking: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                return false;
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not connect to database: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            return false;
        }
    }

    private void addPassengerToBatch(PreparedStatement stmt, String passengerType, int index)
            throws SQLException {
        stmt.setString(1, pnr);
        stmt.setString(2, customerId);
        stmt.setString(3, flightId);
        stmt.setString(4, generateSeatNumber(index));
        stmt.setString(5, "CONFIRMED");
        stmt.setDouble(6, calculatePassengerPrice(passengerType));
        stmt.setDate(7, new java.sql.Date(System.currentTimeMillis())); // Using Date instead of Timestamp
        stmt.setString(8, passengerType);
        stmt.addBatch();
    }

    private double calculatePassengerPrice(String passengerType) {
        double basePrice = totalPrice / totalSeats;
        switch (passengerType) {
            case "ADULT": return basePrice;
            case "CHILD": return basePrice * 0.75;
            case "INFANT": return basePrice * 0.1;
            default: return basePrice;
        }
    }

    private String generateSeatNumber(int index) {
        int row = (index / 6) + 1;
        char seat = (char) ('A' + (index % 6));
        return row + String.valueOf(seat);
    }

    private void addLabel(String labelText, String valueText, Font labelFont,
                          Font valueFont, JPanel panel, GridBagConstraints gbc) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setForeground(new Color(50, 50, 50));
        panel.add(label, gbc);

        gbc.gridx++;
        JLabel value = new JLabel(valueText);
        value.setFont(valueFont);
        value.setForeground(new Color(30, 30, 30));
        panel.add(value, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
    }

    public static void main(String[] args) {
        new BookingConfirmation("PNR12345678", "CUST002", "F001",
                1200.00, 2, 1, 0, "10:00 AM", "12:30 PM");
    }
}
