

package flight;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RBookingConfirmation extends JFrame {
    private String pnr;
    private String outboundFlightId;
    private String returnFlightId;
    private double totalPrice;
    private int totalSeats;
    private String outboundDepartureTime;
    private String outboundArrivalTime;
    private String returnDepartureTime;
    private String returnArrivalTime;
    private String customerId;
    private String bookingDate;

    public RBookingConfirmation(String pnr, String customerId, String outboundFlightId, String returnFlightId,
                                double totalPrice, int totalSeats,
                                String outboundDepartureTime, String outboundArrivalTime,
                                String returnDepartureTime, String returnArrivalTime) {

        this.pnr = pnr;
        this.outboundFlightId = outboundFlightId;
        this.returnFlightId = returnFlightId;
        this.totalPrice = totalPrice;
        this.totalSeats = totalSeats;
        this.outboundDepartureTime = outboundDepartureTime;
        this.outboundArrivalTime = outboundArrivalTime;
        this.returnDepartureTime = returnDepartureTime;
        this.returnArrivalTime = returnArrivalTime;
        this.customerId = customerId;
        this.bookingDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        setTitle("🧾 Booking Confirmation");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE); // white background

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("Segoe UI Emoji", Font.BOLD, 26);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 26);

        addLabel("📌 PNR:", pnr, labelFont, valueFont, gbc, contentPanel);
        addLabel("✈️ Outbound Flight ID:", outboundFlightId, labelFont, valueFont, gbc, contentPanel);
        addLabel("✈️ Return Flight ID:", returnFlightId, labelFont, valueFont, gbc, contentPanel);
        addLabel("🧑 Customer ID:", customerId, labelFont, valueFont, gbc, contentPanel);
        addLabel("💲 Total Price:", "$" + totalPrice, labelFont, valueFont, gbc, contentPanel);
        addLabel("🪑 Seats Booked:", String.valueOf(totalSeats), labelFont, valueFont, gbc, contentPanel);
        addLabel("🕑 Outbound Departure Time:", outboundDepartureTime, labelFont, valueFont, gbc, contentPanel);
        addLabel("🕓 Outbound Arrival Time:", outboundArrivalTime, labelFont, valueFont, gbc, contentPanel);
        addLabel("🕑 Return Departure Time:", returnDepartureTime, labelFont, valueFont, gbc, contentPanel);
        addLabel("🕓 Return Arrival Time:", returnArrivalTime, labelFont, valueFont, gbc, contentPanel);
        addLabel("📅 Booking Date:", bookingDate, labelFont, valueFont, gbc, contentPanel);

        // Add Pay Button
        JButton payButton = new JButton("💳 Pay");
        payButton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        payButton.setBackground(new Color(70, 130, 180)); // Steel Blue
        payButton.setForeground(Color.WHITE);
        payButton.setPreferredSize(new Dimension(200, 60));
        gbc.gridwidth = 2;
        contentPanel.add(payButton, gbc);

        payButton.addActionListener(e -> {
            new PaymentPage(customerId, totalPrice, RBookingConfirmation.this).setVisible(true);
            setVisible(false);
        });

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        add(scrollPane);
        setVisible(true);
    }

    private void addLabel(String labelText, String valueText, Font labelFont, Font valueFont,
                          GridBagConstraints gbc, JPanel panel) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        panel.add(label, gbc);

        gbc.gridx++;
        JLabel value = new JLabel(valueText);
        value.setFont(valueFont);
        panel.add(value, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
    }
    public void confirmBookingAfterPayment() {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/flight", "root", "gopi2006")) {

            // Start transaction
            conn.setAutoCommit(false);

            try {
                // 1. Update booking status to Confirmed
                String updateQuery = "UPDATE bookings SET status = 'Confirmed' WHERE pnr = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setString(1, pnr);
                int updatedRows = updateStmt.executeUpdate();

                if (updatedRows == 0) {
                    throw new SQLException("No bookings found with PNR: " + pnr);
                }

                // 2. Commit transaction if everything succeeded
                conn.commit();

                JOptionPane.showMessageDialog(this,
                        "✅ Booking confirmed successfully!\nPNR: " + pnr,
                        "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (SQLException ex) {
                // Rollback if any error occurs
                conn.rollback();
                JOptionPane.showMessageDialog(this,
                        "❌ Error confirming booking:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "❌ Database connection error:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new RBookingConfirmation("PNR12345678", "CUST002", "F001", "F002", 2400.00, 2,
                "10:00 AM", "12:30 PM", "2:00 PM", "4:30 PM");
    }
}
