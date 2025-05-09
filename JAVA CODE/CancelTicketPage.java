package flight;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class CancelTicketPage extends JFrame {
    private JTextField txtPnr, txtCustomerId;
    private JButton btnFetchBookings, btnCancelTicket, btnBack;
    private String currentCustomerId;
    private JTable bookingsTable;
    private DefaultTableModel tableModel;

    public CancelTicketPage(String customerId) {
        this.currentCustomerId = customerId;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("✈️ Flight Booking - Cancel Tickets");
        setUndecorated(false);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main panel with gradient background
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(240, 248, 255); // AliceBlue
                Color color2 = new Color(220, 240, 255); // Lighter blue
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("✈️ Ticket Cancellation");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subTitleLabel = new JLabel("Cancel your flight booking");
        subTitleLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        subTitleLabel.setForeground(new Color(70, 70, 70));
        subTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(headerPanel, gbc);

        // Form Panel with perfectly styled text fields
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240), 1, true),
                new EmptyBorder(20, 30, 20, 30)));

        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(8, 8, 8, 8);
        formGbc.anchor = GridBagConstraints.WEST;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.weightx = 1.0;

        Font labelFont = new Font("Segoe UI Emoji", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI Emoji", Font.PLAIN, 14);

        // PNR Field - Perfectly styled
        addFormField(formPanel, formGbc, 0, "PNR Number:", labelFont);
        txtPnr = createStyledTextField(fieldFont, 250, 35);
        formGbc.gridx = 1;
        formPanel.add(txtPnr, formGbc);

        // Customer ID Field - Perfectly styled
        formGbc.gridx = 0; formGbc.gridy = 1;
        addFormField(formPanel, formGbc, 1, "Customer ID:", labelFont);
        txtCustomerId = createStyledTextField(fieldFont, 250, 35);
        txtCustomerId.setEditable(false);
        txtCustomerId.setText(currentCustomerId);
        txtCustomerId.setBackground(new Color(240, 240, 240)); // Slightly gray for disabled look
        formGbc.gridx = 1;
        formPanel.add(txtCustomerId, formGbc);

        // Fetch Bookings Button
        formGbc.gridx = 0; formGbc.gridy = 2;
        formGbc.gridwidth = 2;
        formGbc.fill = GridBagConstraints.CENTER;
        btnFetchBookings = createStyledButton("Fetch Bookings", new Color(70, 130, 180), 180, 40);
        btnFetchBookings.addActionListener(e -> fetchBookings());
        formPanel.add(btnFetchBookings, formGbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(formPanel, gbc);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Create table model
        tableModel = new DefaultTableModel(new Object[]{"Select", "PNR", "Flight ID", "Seat", "Status", "Price", "Date"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : super.getColumnClass(columnIndex);
            }
        };

        bookingsTable = new JTable(tableModel);
        bookingsTable.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        bookingsTable.setRowHeight(25);
        bookingsTable.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingsTable.setAutoCreateRowSorter(true);
        bookingsTable.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        mainPanel.add(tablePanel, gbc);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        btnCancelTicket = createStyledButton("Cancel Selected Tickets", new Color(220, 53, 69), 200, 40);
        btnCancelTicket.addActionListener(e -> cancelSelectedTickets());
        btnCancelTicket.setEnabled(false);

        btnBack = createStyledButton("Back to Dashboard", new Color(70, 130, 180), 180, 40);
        btnBack.addActionListener(e -> {
            new MainPage(currentCustomerId);
            dispose();
        });

        buttonPanel.add(btnBack);
        buttonPanel.add(btnCancelTicket);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;
        gbc.weighty = 0;
        mainPanel.add(buttonPanel, gbc);

        setVisible(true);
    }

    private JTextField createStyledTextField(Font font, int width, int height) {
        JTextField textField = new JTextField();
        textField.setFont(font);
        textField.setPreferredSize(new Dimension(width, height));
        textField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240), 1),
                new EmptyBorder(5, 10, 5, 10)
        ));
        textField.setBackground(Color.WHITE);
        textField.setMargin(new Insets(2, 5, 2, 5));
        return textField;
    }

    private void fetchBookings() {
        String pnr = txtPnr.getText().trim();
        String customerId = txtCustomerId.getText().trim();

        if (pnr.isEmpty()) {
            showErrorDialog("Input Error", "Please enter PNR number!");
            txtPnr.requestFocus();
            return;
        }

        try (Connection conn = connectDatabase()) {
            // Clear previous data
            tableModel.setRowCount(0);

            String query = "SELECT b.pnr, b.flight_id, b.seat_number, b.status, " +
                    "b.total_price, b.booking_date, f.departure_time " +
                    "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                    "WHERE b.pnr = ? AND b.customer_id = ? AND b.status = 'Confirmed'";

            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, pnr);
                stmt.setString(2, customerId);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            false, // Checkbox
                            rs.getString("pnr"),
                            rs.getString("flight_id"),
                            rs.getString("seat_number"),
                            rs.getString("status"),
                            rs.getDouble("total_price"),
                            rs.getDate("booking_date")
                    });
                }

                if (tableModel.getRowCount() == 0) {
                    showInfoDialog("No Bookings", "No active bookings found for this PNR.");
                    btnCancelTicket.setEnabled(false);
                } else {
                    btnCancelTicket.setEnabled(true);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorDialog("Database Error", "Error fetching bookings: " + e.getMessage());
        }
    }

    private void cancelSelectedTickets() {
        List<Map<String, String>> bookingsToCancel = new ArrayList<>();
        double totalRefund = 0;

        // Collect selected bookings with their unique identifiers
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if ((Boolean) tableModel.getValueAt(i, 0)) {
                Map<String, String> booking = new HashMap<>();
                booking.put("pnr", (String) tableModel.getValueAt(i, 1));
                booking.put("flight_id", (String) tableModel.getValueAt(i, 2));
                booking.put("seat_number", (String) tableModel.getValueAt(i, 3));
                totalRefund += (Double) tableModel.getValueAt(i, 5);
                bookingsToCancel.add(booking);
            }
        }

        if (bookingsToCancel.isEmpty()) {
            showErrorDialog("Selection Error", "Please select at least one booking to cancel.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel " + bookingsToCancel.size() + " booking(s) for ₹" + String.format("%.2f", totalRefund) + " refund?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = connectDatabase()) {
            conn.setAutoCommit(false);

            // Cancel each selected booking using the composite key
            for (Map<String, String> booking : bookingsToCancel) {
                // Update booking status
                String updateQuery = "UPDATE bookings SET status = 'Cancelled' " +
                        "WHERE pnr = ? AND flight_id = ? AND seat_number = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateQuery)) {
                    stmt.setString(1, booking.get("pnr"));
                    stmt.setString(2, booking.get("flight_id"));
                    stmt.setString(3, booking.get("seat_number"));
                    stmt.executeUpdate();
                }

                // Update available seats
                String seatUpdate = "UPDATE flights SET seats = seats + 1 WHERE flight_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(seatUpdate)) {
                    stmt.setString(1, booking.get("flight_id"));
                    stmt.executeUpdate();
                }
            }

            // Process refund
            String refundWallet = "UPDATE wallet SET balance = balance + ? WHERE customer_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(refundWallet)) {
                stmt.setDouble(1, totalRefund);
                stmt.setString(2, currentCustomerId);
                stmt.executeUpdate();
            }

            // Log refund transaction
            String logRefund = "INSERT INTO payment (customer_id, amount_paid, card_number, payment_date) " +
                    "VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(logRefund)) {
                stmt.setString(1, currentCustomerId);
                stmt.setDouble(2, -totalRefund);
                stmt.setString(3, "REFUND");
                stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
                stmt.executeUpdate();
            }

            conn.commit();
            showSuccessDialog("Success", bookingsToCancel.size() + " booking(s) cancelled. Refund: ₹" +
                    String.format("%.2f", totalRefund));
            fetchBookings(); // Refresh the table
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorDialog("Database Error", "Error during cancellation: " + e.getMessage());
        }
    }
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, Font font) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(font);
        label.setForeground(new Color(0, 51, 102));
        panel.add(label, gbc);
    }



    private JButton createStyledButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(width, height));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private Connection connectDatabase() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
    }

    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInfoDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CancelTicketPage("CS12345"));
    }
}