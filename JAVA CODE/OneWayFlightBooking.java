package flight;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Random;
import java.util.Vector;
import com.toedter.calendar.JDateChooser;

public class OneWayFlightBooking extends JFrame {
    private JComboBox<String> cmbSource, cmbDestination, cmbClass;
    private JTextField txtAdults, txtChildren, txtInfants, txtCustomerId;
    private JTable tableFlights;
    private DefaultTableModel model;
    private JDateChooser dateChooser;
    private boolean isBooked = false;
    private static final int MAX_PASSENGERS = 4;
    private static final int MAX_INFANTS_PER_ADULT = 1;
    private String loggedInCustomerId;

    public OneWayFlightBooking(String customerId) {
        this.loggedInCustomerId = customerId;
        setTitle("One-Way Flight Booking");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        Font labelFont = new Font("Arial", Font.PLAIN, 16);
        Font titleFont = new Font("Arial", Font.BOLD, 18);
        Color buttonColor = new Color(173, 216, 230);
        Color panelBg = Color.WHITE;

        // --- Top Panel ---
        JPanel panelTop = new JPanel(new GridLayout(2, 4, 10, 10));
        panelTop.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Search Flights", 0, 0, titleFont));
        panelTop.setBackground(panelBg);

        String[] locations = {"New York", "Los Angeles", "Chicago", "Houston", "Miami", "London", "Paris", "Dubai", "Tokyo", "Sydney"};
        cmbSource = new JComboBox<>(locations);
        cmbDestination = new JComboBox<>(locations);

        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");

        Calendar calendar = Calendar.getInstance();
        dateChooser.setMinSelectableDate(calendar.getTime());
        calendar.add(Calendar.MONTH, 3);
        dateChooser.setMaxSelectableDate(calendar.getTime());

        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(buttonColor);
        JButton btnBack = new JButton("Back");
        btnBack.setBackground(buttonColor);

        panelTop.add(createLabel("Source:", labelFont));
        panelTop.add(cmbSource);
        panelTop.add(createLabel("Destination:", labelFont));
        panelTop.add(cmbDestination);
        panelTop.add(createLabel("Date:", labelFont));
        panelTop.add(dateChooser);
        panelTop.add(btnSearch);
        panelTop.add(btnBack);

        add(panelTop, BorderLayout.NORTH);

        // --- Center Table ---
        model = new DefaultTableModel();
        tableFlights = new JTable(model);
        tableFlights.setRowHeight(28);
        tableFlights.setFont(new Font("Arial", Font.PLAIN, 14));
        tableFlights.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
        ((DefaultTableCellRenderer) tableFlights.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        model.addColumn("Flight ID");
        model.addColumn("Flight Name");
        model.addColumn("Source");
        model.addColumn("Destination");
        model.addColumn("Date");
        model.addColumn("Departure Time");
        model.addColumn("Arrival Time");
        model.addColumn("Available Seats");
        model.addColumn("Economy Price");
        model.addColumn("First Price");
        model.addColumn("Business Price");

        JScrollPane scrollPane = new JScrollPane(tableFlights);
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom Panel ---
        JPanel panelBottom = new JPanel(new BorderLayout());
        panelBottom.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Book Flight", 0, 0, titleFont));
        panelBottom.setBackground(panelBg);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(panelBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCustomerId = new JTextField(10);
        txtAdults = new JTextField(10);
        txtChildren = new JTextField(10);
        txtInfants = new JTextField(10);
        cmbClass = new JComboBox<>(new String[]{"Economy", "First", "Business"});

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Customer ID:", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCustomerId, gbc);
        txtCustomerId.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Adults (18+ years):", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtAdults, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Children (2-17 years):", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtChildren, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Infants (under 2):", labelFont), gbc);
        gbc.gridx = 1;
        formPanel.add(txtInfants, gbc);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        rightPanel.setBackground(panelBg);
        JPanel classPanel = new JPanel();
        classPanel.setBackground(panelBg);
        classPanel.add(createLabel("Class:", labelFont));
        classPanel.add(cmbClass);

        JButton btnBook = new JButton("Book");
        btnBook.setBackground(buttonColor);
        btnBook.setFont(new Font("Arial", Font.BOLD, 16));
        JPanel bookPanel = new JPanel();
        bookPanel.setBackground(panelBg);
        bookPanel.add(btnBook);

        rightPanel.add(classPanel);
        rightPanel.add(bookPanel);

        panelBottom.add(formPanel, BorderLayout.CENTER);
        panelBottom.add(rightPanel, BorderLayout.EAST);

        add(panelBottom, BorderLayout.SOUTH);

        // --- Actions ---
        btnSearch.addActionListener(e -> searchFlights());
        btnBook.addActionListener(e -> bookFlight());
        btnBack.addActionListener(e -> {
            new TicketMainPage(loggedInCustomerId);
            dispose();
        });
        txtCustomerId.setText(customerId);
        setVisible(true);
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private Connection connectDatabase() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
    }

    private void searchFlights() {
        model.setRowCount(0);
        String source = cmbSource.getSelectedItem().toString();
        String destination = cmbDestination.getSelectedItem().toString();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String date = sdf.format(dateChooser.getDate());

        if (source.equals(destination)) {
            JOptionPane.showMessageDialog(this, "Source and Destination cannot be the same!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String query = "SELECT * FROM Flights WHERE source = ? AND destination = ? AND date = ?";

        try (Connection conn = connectDatabase();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, source);
            stmt.setString(2, destination);
            stmt.setString(3, date);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("flight_id"));
                row.add(rs.getString("flight_name"));
                row.add(rs.getString("source"));
                row.add(rs.getString("destination"));
                row.add(rs.getDate("date"));
                row.add(rs.getTime("departure_time"));
                row.add(rs.getTime("arrival_time"));
                row.add(rs.getInt("seats"));
                row.add(rs.getDouble("economy_price"));
                row.add(rs.getDouble("first_price"));
                row.add(rs.getDouble("business_price"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching flights!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidCombination(int adults, int children, int infants) {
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
        if (infants > adults) {
            JOptionPane.showMessageDialog(this,
                    "You can only have 1 infant per adult.\n" +
                            "Number of infants (" + infants + ") exceeds number of adults (" + adults + ").",
                    "Invalid Infant Count", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void bookFlight() {
        int selectedRow = tableFlights.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a flight to book!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int availableSeats = (int) model.getValueAt(selectedRow, 7);
            if (availableSeats <= 0) {
                JOptionPane.showMessageDialog(this, "No seats available!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int adults = Integer.parseInt(txtAdults.getText());
            int children = Integer.parseInt(txtChildren.getText());
            int infants = Integer.parseInt(txtInfants.getText());
            String classType = cmbClass.getSelectedItem().toString();
            String flightId = model.getValueAt(selectedRow, 0).toString();
            String customerId = txtCustomerId.getText().trim();

            if (customerId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your Customer ID!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidCustomerId(customerId)) {
                JOptionPane.showMessageDialog(this, "Invalid Customer ID!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidCombination(adults, children, infants)) {
                return; // Error message already shown in validation method
            }

            // Additional check for specific invalid combinations
            if (adults == 1 && infants > 1) {
                JOptionPane.showMessageDialog(this,
                        "Invalid combination: 1 adult cannot accompany more than 1 infant.\n" +
                                "Maximum 1 infant per adult allowed.",
                        "Invalid Booking", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if ((adults + children + infants) > availableSeats) {
                JOptionPane.showMessageDialog(this, "Not enough seats available!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double basePrice = switch (classType) {
                case "Economy" -> (double) model.getValueAt(selectedRow, 8);
                case "First" -> (double) model.getValueAt(selectedRow, 9);
                default -> (double) model.getValueAt(selectedRow, 10);
            };

            double totalPrice = (adults * basePrice) + (children * basePrice * 0.75) + (infants * basePrice * 0.1);
            String pnr = String.format("%012d", 100000000000L + new Random().nextInt(900000000));

            String updateQuery = "UPDATE Flights SET seats = seats - ? WHERE flight_id = ?";
            try (Connection conn = connectDatabase();
                 PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                updateStmt.setInt(1, adults + children + infants);
                updateStmt.setString(2, flightId);
                updateStmt.executeUpdate();
            }

// In the bookFlight() method, replace the BookingConfirmation creation with:
            new BookingConfirmation(pnr, customerId, flightId, totalPrice, adults, children, infants,
                    model.getValueAt(selectedRow, 5).toString(),
                    model.getValueAt(selectedRow, 6).toString());

            isBooked = true;
            searchFlights();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for passengers!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Booking Failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidCustomerId(String customerId) {
        String query = "SELECT COUNT(*) FROM Customers WHERE customer_id = ?";
        try (Connection conn = connectDatabase();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OneWayFlightBooking("C123"));
    }
}