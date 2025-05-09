package flight;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class GenerateReports extends JFrame {
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JButton btnBookingHistory, btnFinancialReport, btnBack;

    public GenerateReports() {
        setTitle("📊 Generate Reports");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        Font buttonFont = new Font("Segoe UI Emoji", Font.BOLD, 20);
        Font tableFont = new Font("Segoe UI", Font.PLAIN, 18);
        Font headerFont = new Font("Segoe UI", Font.BOLD, 20);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Table Setup
        tableModel = new DefaultTableModel();
        reportTable = new JTable(tableModel);
        reportTable.setFont(tableFont);
        reportTable.setRowHeight(30);
        reportTable.setGridColor(Color.LIGHT_GRAY);
        reportTable.setFillsViewportHeight(true);

        JTableHeader header = reportTable.getTableHeader();
        header.setFont(headerFont);
        header.setBackground(new Color(173, 216, 230));
        header.setForeground(Color.BLACK);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        buttonPanel.setBackground(Color.WHITE);

        btnBookingHistory = new JButton("📄 Booking History");
        btnFinancialReport = new JButton("💰 Financial Report");
        btnBack = new JButton("🔙 Back");

        styleButton(btnBookingHistory, buttonFont);
        styleButton(btnFinancialReport, buttonFont);
        styleButton(btnBack, buttonFont);

        buttonPanel.add(btnBookingHistory);
        buttonPanel.add(btnFinancialReport);
        buttonPanel.add(btnBack);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainPanel);

        // Button Events
        btnBookingHistory.addActionListener(e -> loadBookingHistory());
        btnFinancialReport.addActionListener(e -> loadFinancialReport());
        btnBack.addActionListener(e -> {
            dispose();
            new AdminMainPage(); // Return to admin main page
        });

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    // Style all buttons with one color
    private void styleButton(JButton button, Font font) {
        button.setPreferredSize(new Dimension(240, 50));
        button.setBackground(new Color(135, 206, 250)); // Light Blue
        button.setForeground(Color.BLACK);
        button.setFont(font);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(135, 206, 250), 2));
    }

    // Load Booking History
    private void loadBookingHistory() {
        try {
            tableModel.setRowCount(0);
            tableModel.setColumnCount(0);

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT pnr, customer_id, flight_id, seat_number, booking_date FROM bookings");

            ResultSetMetaData rsmd = rs.getMetaData();
            int columns = rsmd.getColumnCount();

            for (int i = 1; i <= columns; i++) {
                tableModel.addColumn(rsmd.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                tableModel.addRow(row);
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Failed to load booking history.");
        }
    }

    // Load Financial Report
    private void loadFinancialReport() {
        try {
            tableModel.setRowCount(0);
            tableModel.setColumnCount(0);

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT flight_id, SUM(total_price) AS total_income, COUNT(*) AS total_bookings FROM bookings GROUP BY flight_id");

            tableModel.addColumn("Flight ID");
            tableModel.addColumn("Total Income");
            tableModel.addColumn("Total Bookings");

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("flight_id"),
                        rs.getDouble("total_income"),
                        rs.getInt("total_bookings")
                });
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Failed to load financial report.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GenerateReports::new);
    }
}
