

package flight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import com.toedter.calendar.JDateChooser;

public class ManageFlights extends JFrame {

    JTextField txtFlightId, txtFlightName, txtDeparture, txtArrival, txtSeats;
    JTextField txtEconomyPrice, txtFirstPrice, txtBusinessPrice;
    JComboBox<String> cmbSource, cmbDestination;
    JDateChooser dateChooser;
    JButton btnAdd, btnSearch, btnUpdate, btnDelete, btnBack;

    public ManageFlights() {
        setTitle("✈️ Manage Flight");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 30, 15, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fonts
        Font emojiFont = new Font("Segoe UI Emoji", Font.BOLD, 18);
        Font fieldFont = new Font("Segoe UI Emoji", Font.PLAIN, 18);
        Font buttonFont = new Font("Segoe UI Emoji", Font.BOLD, 18);
        Dimension buttonSize = new Dimension(200, 50);

        // Inputs
        txtFlightId = new JTextField(20);
        txtFlightName = new JTextField(20);
        txtDeparture = new JTextField(20);
        txtArrival = new JTextField(20);
        txtSeats = new JTextField(20);
        txtEconomyPrice = new JTextField(20);
        txtFirstPrice = new JTextField(20);
        txtBusinessPrice = new JTextField(20);
        cmbSource = new JComboBox<>(new String[]{"New York", "Los Angeles", "Chicago", "Houston", "Miami", "London", "Paris", "Dubai", "Tokyo", "Sydney"});
        cmbDestination = new JComboBox<>(new String[]{"New York", "Los Angeles", "Chicago", "Houston", "Miami", "London", "Paris", "Dubai", "Tokyo", "Sydney"});
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");

        // Buttons
        btnAdd = new JButton("➕ Add");
        btnSearch = new JButton("🔍 Search");
        btnUpdate = new JButton("✏️ Update");
        btnDelete = new JButton("❌ Delete");
        btnBack = new JButton("⬅️ Back");

        // Set fonts and size
        JButton[] buttons = {btnAdd, btnSearch, btnUpdate, btnDelete, btnBack};
        for (JButton btn : buttons) {
            btn.setFont(buttonFont);
            btn.setPreferredSize(buttonSize);
        }

        // Unique colors for buttons
        btnAdd.setBackground(new Color(102, 255, 102));       // Light green
        btnSearch.setBackground(new Color(173, 216, 230));    // Light blue
        btnUpdate.setBackground(new Color(255, 255, 153));    // Light yellow
        btnDelete.setBackground(new Color(255, 102, 102));    // Light red
        btnBack.setBackground(new Color(192, 192, 192));      // Gray

        // Add rows
        int row = 0;
        addRow(panel, gbc, row++, "🆔 Flight ID:", txtFlightId, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "✈️ Flight Name:", txtFlightName, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "🌍 Source:", cmbSource, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "🌎 Destination:", cmbDestination, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "📅 Date:", dateChooser, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "🕘 Departure Time:", txtDeparture, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "🕔 Arrival Time:", txtArrival, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "💺 Seats:", txtSeats, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "💰 Economy Price:", txtEconomyPrice, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "👑 First Class Price:", txtFirstPrice, emojiFont, fieldFont);
        addRow(panel, gbc, row++, "🛋️ Business Class Price:", txtBusinessPrice, emojiFont, fieldFont);

        // Button Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        for (JButton btn : buttons) btnPanel.add(btn);

        // Actions
        btnAdd.addActionListener(e -> addFlight());
        btnSearch.addActionListener(e -> searchFlight());
        btnUpdate.addActionListener(e -> updateFlight());
        btnDelete.addActionListener(e -> deleteFlight());
        btnBack.addActionListener(e -> {
            dispose(); // Close current frame
            // Add logic to go back to previous screen if needed
            new AdminMainPage(); // Back to main page
        });

        // Final Layout
        setLayout(new BorderLayout());
        add(new JScrollPane(panel), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field, Font labelFont, Font fieldFont) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setPreferredSize(new Dimension(200, 30));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);

        if (field instanceof JTextField) {
            ((JTextField) field).setFont(fieldFont);
        } else if (field instanceof JComboBox) {
            ((JComboBox<?>) field).setFont(fieldFont);
        } else if (field instanceof JDateChooser) {
            ((JDateChooser) field).setFont(fieldFont);
        }

        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
    }

    private void addFlight() {
        try (Connection con = getConnection()) {
            String sql = "INSERT INTO flights VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtFlightId.getText());
            pst.setString(2, txtFlightName.getText());
            pst.setString(3, cmbSource.getSelectedItem().toString());
            pst.setString(4, cmbDestination.getSelectedItem().toString());
            java.util.Date utilDate = dateChooser.getDate();
            java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
            pst.setDate(5, sqlDate);
            pst.setString(6, txtDeparture.getText());
            pst.setString(7, txtArrival.getText());
            pst.setInt(8, Integer.parseInt(txtSeats.getText()));
            pst.setDouble(9, Double.parseDouble(txtEconomyPrice.getText()));
            pst.setDouble(10, Double.parseDouble(txtFirstPrice.getText()));
            pst.setDouble(11, Double.parseDouble(txtBusinessPrice.getText()));

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Flight added successfully");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Add failed: " + e.getMessage());
        }
    }

    private void searchFlight() {
        try (Connection con = getConnection()) {
            String sql = "SELECT * FROM flights WHERE flight_id = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtFlightId.getText());
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                txtFlightName.setText(rs.getString("flight_name"));
                cmbSource.setSelectedItem(rs.getString("source"));
                cmbDestination.setSelectedItem(rs.getString("destination"));
                dateChooser.setDate(rs.getDate("date"));
                txtDeparture.setText(rs.getString("departure_time"));
                txtArrival.setText(rs.getString("arrival_time"));
                txtSeats.setText(rs.getString("seats"));
                txtEconomyPrice.setText(rs.getString("economy_price"));
                txtFirstPrice.setText(rs.getString("first_price"));
                txtBusinessPrice.setText(rs.getString("business_price"));
            } else {
                JOptionPane.showMessageDialog(this, "❗ Flight not found");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Search failed: " + e.getMessage());
        }
    }

    private void updateFlight() {
        try (Connection con = getConnection()) {
            String sql = "UPDATE flights SET flight_name=?, source=?, destination=?, date=?, departure_time=?, arrival_time=?, seats=?, economy_price=?, first_price=?, business_price=? WHERE flight_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtFlightName.getText());
            pst.setString(2, cmbSource.getSelectedItem().toString());
            pst.setString(3, cmbDestination.getSelectedItem().toString());
            java.util.Date utilDate = dateChooser.getDate();
            java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
            pst.setDate(4, sqlDate);
            pst.setString(5, txtDeparture.getText());
            pst.setString(6, txtArrival.getText());
            pst.setInt(7, Integer.parseInt(txtSeats.getText()));
            pst.setDouble(8, Double.parseDouble(txtEconomyPrice.getText()));
            pst.setDouble(9, Double.parseDouble(txtFirstPrice.getText()));
            pst.setDouble(10, Double.parseDouble(txtBusinessPrice.getText()));
            pst.setString(11, txtFlightId.getText());

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✏️ Flight updated successfully");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Update failed: " + e.getMessage());
        }
    }

    private void deleteFlight() {
        try (Connection con = getConnection()) {
            String sql = "DELETE FROM flights WHERE flight_id = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtFlightId.getText());

            int result = pst.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "🗑️ Flight deleted");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "❗ Flight not found");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Delete failed: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtFlightName.setText("");
        txtDeparture.setText("");
        txtArrival.setText("");
        txtSeats.setText("");
        txtEconomyPrice.setText("");
        txtFirstPrice.setText("");
        txtBusinessPrice.setText("");
        dateChooser.setDate(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ManageFlights::new);
    }
}