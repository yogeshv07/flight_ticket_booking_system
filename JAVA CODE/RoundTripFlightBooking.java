package flight;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.List;

import com.toedter.calendar.JDateChooser;

public class RoundTripFlightBooking extends JFrame {
    private JComboBox<String> cmbSource, cmbDestination, cmbClass;
    private JTextField txtAdults, txtChildren, txtInfants, txtCustomerId;
    private JTable tableOutbound, tableReturn;
    private DefaultTableModel modelOutbound, modelReturn;
    private JDateChooser dateOutbound, dateReturn;
    private boolean isBooked = false;
    static final int MAX_PASSENGERS = 4;
    private static final int MAX_INFANTS_PER_ADULT = 1;
    private String loggedInCustomerId;

    public RoundTripFlightBooking(String customerId) {
        this.loggedInCustomerId = customerId;
        setTitle("Round Trip Flight Booking");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Color lightBlue = new Color(173, 216, 230);
        Color white = Color.WHITE;
        Font labelFont = new Font("Arial", Font.PLAIN, 16);
        Font headerFont = new Font("Arial", Font.BOLD, 15);

        // --- Top Panel ---
        JPanel panelTop = new JPanel(new GridLayout(3, 4, 10, 10));
        panelTop.setBorder(BorderFactory.createTitledBorder("Search Round Trip Flights"));
        panelTop.setBackground(white);

        String[] locations = {"New York", "Los Angeles", "Chicago", "Houston", "Miami", "London", "Paris", "Dubai", "Tokyo", "Sydney"};
        cmbSource = new JComboBox<>(locations);
        cmbDestination = new JComboBox<>(locations);

        dateOutbound = new JDateChooser();
        dateReturn = new JDateChooser();
        dateOutbound.setDateFormatString("yyyy-MM-dd");
        dateReturn.setDateFormatString("yyyy-MM-dd");

        Calendar calendar = Calendar.getInstance();
        dateOutbound.setMinSelectableDate(calendar.getTime());
        calendar.add(Calendar.MONTH, 3);
        dateOutbound.setMaxSelectableDate(calendar.getTime());
        dateReturn.setMinSelectableDate(new Date());
        dateReturn.setMaxSelectableDate(calendar.getTime());

        JButton btnSearch = new JButton("Search");
        JButton btnBack = new JButton("Back");
        styleButton(btnSearch, lightBlue);
        styleButton(btnBack, lightBlue);

        panelTop.add(label("Source:", labelFont));
        panelTop.add(cmbSource);
        panelTop.add(label("Destination:", labelFont));
        panelTop.add(cmbDestination);
        panelTop.add(label("Outbound Date:", labelFont));
        panelTop.add(dateOutbound);
        panelTop.add(label("Return Date:", labelFont));
        panelTop.add(dateReturn);
        panelTop.add(btnSearch);
        panelTop.add(btnBack);

        add(panelTop, BorderLayout.NORTH);

        // --- Center Tables ---
        JPanel panelTables = new JPanel(new GridLayout(2, 1));
        panelTables.setBackground(white);

        modelOutbound = new DefaultTableModel();
        tableOutbound = new JTable(modelOutbound);
        styleTable(tableOutbound, headerFont);
        JScrollPane scrollOutbound = new JScrollPane(tableOutbound);
        scrollOutbound.setBorder(BorderFactory.createTitledBorder("Outbound Flights"));

        modelReturn = new DefaultTableModel();
        tableReturn = new JTable(modelReturn);
        styleTable(tableReturn, headerFont);
        JScrollPane scrollReturn = new JScrollPane(tableReturn);
        scrollReturn.setBorder(BorderFactory.createTitledBorder("Return Flights"));

        for (DefaultTableModel model : List.of(modelOutbound, modelReturn)) {
            model.addColumn("Flight ID");
            model.addColumn("Flight Name");
            model.addColumn("Source");
            model.addColumn("Destination");
            model.addColumn("Date");
            model.addColumn("Departure Time");
            model.addColumn("Arrival Time");
            model.addColumn("Seats");
            model.addColumn("Economy Price");
            model.addColumn("First Price");
            model.addColumn("Business Price");
        }

        panelTables.add(scrollOutbound);
        panelTables.add(scrollReturn);
        add(panelTables, BorderLayout.CENTER);

        // --- Bottom Booking Panel ---
        JPanel panelBottom = new JPanel(new BorderLayout());
        panelBottom.setBorder(BorderFactory.createTitledBorder("Book Round Trip"));
        panelBottom.setBackground(white);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(white);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCustomerId = new JTextField(10);
        txtCustomerId.setEditable(false);
        txtAdults = new JTextField(10);
        txtChildren = new JTextField(10);
        txtInfants = new JTextField(10);
        cmbClass = new JComboBox<>(new String[]{"Economy", "First", "Business"});

        int y = 0;

        gbc.gridy = y;
        gbc.gridx = 0;
        formPanel.add(label("Customer ID:", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCustomerId, gbc);
        gbc.gridx = 2;
        formPanel.add(label("Class:", labelFont), gbc);
        gbc.gridx = 3;
        formPanel.add(cmbClass, gbc);

        y++;
        gbc.gridy = y;
        gbc.gridx = 0;
        formPanel.add(label("Adults (18+):", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtAdults, gbc);
        gbc.gridx = 2;
        formPanel.add(label("Children (2-17):", labelFont), gbc);
        gbc.gridx = 3;
        formPanel.add(txtChildren, gbc);

        y++;
        gbc.gridy = y;
        gbc.gridx = 0;
        formPanel.add(label("Infants (<2):", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtInfants, gbc);
        gbc.gridx = 2;
        formPanel.add(new JLabel(""), gbc);
        gbc.gridx = 3;
        formPanel.add(new JLabel(""), gbc);

        panelBottom.add(formPanel, BorderLayout.CENTER);

        JButton btnBook = new JButton("Book");
        styleButton(btnBook, lightBlue);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(white);
        buttonPanel.add(btnBook);
        panelBottom.add(buttonPanel, BorderLayout.SOUTH);

        add(panelBottom, BorderLayout.SOUTH);

        // --- Actions ---
        btnSearch.addActionListener(e -> searchFlights());
        btnBook.addActionListener(e -> bookFlights());
        btnBack.addActionListener(e -> {
            new TicketMainPage(loggedInCustomerId);
            dispose();
        });
        txtCustomerId.setText(customerId);

        setVisible(true);
    }

    private JLabel label(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private void styleButton(JButton button, Color bg) {
        button.setBackground(bg);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
    }

    private void styleTable(JTable table, Font headerFont) {
        table.setRowHeight(25);
        JTableHeader header = table.getTableHeader();
        header.setFont(headerFont);
        header.setBackground(new Color(200, 220, 240));
        header.setForeground(Color.BLACK);
    }

    private Connection connectDatabase() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
    }

    private void searchFlights() {
        modelOutbound.setRowCount(0);
        modelReturn.setRowCount(0);
        String source = cmbSource.getSelectedItem().toString();
        String destination = cmbDestination.getSelectedItem().toString();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        try {
            String date1 = sdf.format(dateOutbound.getDate());
            String date2 = sdf.format(dateReturn.getDate());

            if (source.equals(destination)) {
                JOptionPane.showMessageDialog(this, "Source and Destination cannot be the same!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = connectDatabase()) {
                PreparedStatement stmt1 = conn.prepareStatement("SELECT * FROM Flights WHERE source=? AND destination=? AND date=?");
                stmt1.setString(1, source);
                stmt1.setString(2, destination);
                stmt1.setString(3, date1);
                ResultSet rs1 = stmt1.executeQuery();
                while (rs1.next()) {
                    modelOutbound.addRow(new Object[]{
                            rs1.getString("flight_id"), rs1.getString("flight_name"), rs1.getString("source"),
                            rs1.getString("destination"), rs1.getDate("date"), rs1.getTime("departure_time"),
                            rs1.getTime("arrival_time"), rs1.getInt("seats"),
                            rs1.getDouble("economy_price"), rs1.getDouble("first_price"), rs1.getDouble("business_price")
                    });
                }

                PreparedStatement stmt2 = conn.prepareStatement("SELECT * FROM Flights WHERE source=? AND destination=? AND date=?");
                stmt2.setString(1, destination);
                stmt2.setString(2, source);
                stmt2.setString(3, date2);
                ResultSet rs2 = stmt2.executeQuery();
                while (rs2.next()) {
                    modelReturn.addRow(new Object[]{
                            rs2.getString("flight_id"), rs2.getString("flight_name"), rs2.getString("source"),
                            rs2.getString("destination"), rs2.getDate("date"), rs2.getTime("departure_time"),
                            rs2.getTime("arrival_time"), rs2.getInt("seats"),
                            rs2.getDouble("economy_price"), rs2.getDouble("first_price"), rs2.getDouble("business_price")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Flight search failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidPassengerCombination(int adults, int children, int infants) {
        // Rule 1: At least one adult required
        if (adults < 1) {
            JOptionPane.showMessageDialog(this,
                    "At least one adult passenger is required for booking.",
                    "Invalid Passenger Combination", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Rule 2: Maximum 4 passengers per booking
        if (adults + children + infants > MAX_PASSENGERS) {
            JOptionPane.showMessageDialog(this,
                    "Maximum " + MAX_PASSENGERS + " passengers allowed per booking.",
                    "Invalid Passenger Combination", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Rule 3: Strict 1 infant per adult rule
        if (infants > adults * MAX_INFANTS_PER_ADULT) {
            JOptionPane.showMessageDialog(this,
                    "You can only have " + MAX_INFANTS_PER_ADULT + " infant per adult.\n" +
                            "Number of infants (" + infants + ") exceeds allowed for " + adults + " adults.",
                    "Invalid Infant Count", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean isValidCustomerId(String customerId) throws SQLException {
        try (Connection conn = connectDatabase()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM customers WHERE customer_id = ?");
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    private void bookFlights() {
        try {
            // Parse passenger counts safely
            int adults = getPassengerCount(txtAdults);
            int children = getPassengerCount(txtChildren);
            int infants = getPassengerCount(txtInfants);

            // Validate passenger combination
            if (!isValidPassengerCombination(adults, children, infants)) {
                return;
            }

            int totalPassengers = adults + children + infants;

            int rowOutbound = tableOutbound.getSelectedRow();
            int rowReturn = tableReturn.getSelectedRow();

            if (rowOutbound == -1 || rowReturn == -1) {
                JOptionPane.showMessageDialog(this, "Please select both outbound and return flights.");
                return;
            }

            // Check seat availability
            int outboundSeats = (int) modelOutbound.getValueAt(rowOutbound, 7);
            int returnSeats = (int) modelReturn.getValueAt(rowReturn, 7);
            if (outboundSeats < totalPassengers || returnSeats < totalPassengers) {
                JOptionPane.showMessageDialog(this, "Not enough seats available on one or both flights.");
                return;
            }

            String classType = cmbClass.getSelectedItem().toString();
            String customerId = txtCustomerId.getText();
            String outboundFlightId = modelOutbound.getValueAt(rowOutbound, 0).toString();
            String returnFlightId = modelReturn.getValueAt(rowReturn, 0).toString();
            String dateOutboundStr = modelOutbound.getValueAt(rowOutbound, 4).toString();
            String dateReturnStr = modelReturn.getValueAt(rowReturn, 4).toString();

            // Calculate price with discounts
            double outboundPrice = getPrice(rowOutbound, classType, modelOutbound);
            double returnPrice = getPrice(rowReturn, classType, modelReturn);
            double totalPrice = (adults * outboundPrice) +
                    (children * outboundPrice * 0.75) +
                    (infants * outboundPrice * 0.1) +
                    (adults * returnPrice) +
                    (children * returnPrice * 0.75) +
                    (infants * returnPrice * 0.1);

            // Generate unique PNR
            String pnr = "PNR" + System.currentTimeMillis();

            // Store into DB
            try (Connection conn = connectDatabase()) {
                conn.setAutoCommit(false); // transaction block

                // Update seat availability
                PreparedStatement updateSeats = conn.prepareStatement(
                        "UPDATE Flights SET seats = seats - ? WHERE flight_id = ?");
                updateSeats.setInt(1, totalPassengers);
                updateSeats.setString(2, outboundFlightId);
                updateSeats.executeUpdate();

                updateSeats.setInt(1, totalPassengers);
                updateSeats.setString(2, returnFlightId);
                updateSeats.executeUpdate();

                // Create booking records
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO bookings (pnr, customer_id, flight_id, seat_number, status, total_price, booking_date, passenger_type) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)");

                for (int i = 0; i < totalPassengers; i++) {
                    String seat = generateSeat(i);
                    String passengerType = i < adults ? "ADULT" :
                            (i < adults + children ? "CHILD" : "INFANT");

                    // Outbound flight
                    pstmt.setString(1, pnr);
                    pstmt.setString(2, customerId);
                    pstmt.setString(3, outboundFlightId);
                    pstmt.setString(4, seat);
                    pstmt.setString(5, "Pending");
                    pstmt.setDouble(6, passengerType.equals("ADULT") ? outboundPrice :
                            passengerType.equals("CHILD") ? outboundPrice * 0.75 : outboundPrice * 0.1);
                    pstmt.setString(7, dateOutboundStr);
                    pstmt.setString(8, passengerType);
                    pstmt.addBatch();

                    // Return flight
                    pstmt.setString(1, pnr);
                    pstmt.setString(2, customerId);
                    pstmt.setString(3, returnFlightId);
                    pstmt.setString(4, seat);
                    pstmt.setString(5, "Pending");
                    pstmt.setDouble(6, passengerType.equals("ADULT") ? returnPrice :
                            passengerType.equals("CHILD") ? returnPrice * 0.75 : returnPrice * 0.1);
                    pstmt.setString(7, dateReturnStr);
                    pstmt.setString(8, passengerType);
                    pstmt.addBatch();
                }

                pstmt.executeBatch();
                conn.commit();
                isBooked = true;

                // Show booking confirmation
                RBookingConfirmation confirmation = new RBookingConfirmation(
                        pnr,
                        customerId,
                        outboundFlightId,
                        returnFlightId,
                        totalPrice,
                        totalPassengers,
                        modelOutbound.getValueAt(rowOutbound, 5).toString(), // departure time outbound
                        modelOutbound.getValueAt(rowOutbound, 6).toString(), // arrival time outbound
                        modelReturn.getValueAt(rowReturn, 5).toString(),    // departure time return
                        modelReturn.getValueAt(rowReturn, 6).toString()      // arrival time return
                );
                confirmation.setVisible(true);

            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for passengers.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Booking failed: " + e.getMessage());
        }
    }

    private int getPassengerCount(JTextField field) {
        String text = field.getText().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    private double getPrice(int row, String classType, DefaultTableModel model) {
        switch (classType) {
            case "Economy":
                return Double.parseDouble(model.getValueAt(row, 8).toString());
            case "First":
                return Double.parseDouble(model.getValueAt(row, 9).toString());
            case "Business":
                return Double.parseDouble(model.getValueAt(row, 10).toString());
            default:
                return 0;
        }
    }

    private String generateSeat(int index) {
        if (index < 3) {
            return "1" + (char) ('A' + index); // 1A, 1B, 1C
        } else {
            return "S" + (index - 2); // S1, S2, etc.
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoundTripFlightBooking("C123"));
    }
}