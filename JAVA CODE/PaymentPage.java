package flight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDateTime;

import static flight.CurrentUser.customerID;

public class PaymentPage extends JFrame {
    JTextField userIdField, amountField, cardField;
    JPasswordField pinField;
    JButton payBtn, cancelBtn, viewHistoryBtn;
    BookingConfirmation bookingConfirmation;
    RBookingConfirmation rBookingConfirmation; // Corrected variable name

    public PaymentPage() {
        setTitle("💳 Payment Page");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Font emojiFont = new Font("Segoe UI Emoji", Font.BOLD, 18);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("💰 Flight Payment System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 20, 20));
        formPanel.setBorder(BorderFactory.createEmptyBorder(50, 300, 50, 300));

        JLabel userIdLabel = new JLabel("🧍 Customer ID:");
        userIdField = new JTextField();

        JLabel amountLabel = new JLabel("💵 Amount to Pay:");
        amountField = new JTextField();

        JLabel cardLabel = new JLabel("💳 Card Number:");
        cardField = new JTextField();

        JLabel pinLabel = new JLabel("🔒 PIN :");
        pinField = new JPasswordField();

        JLabel[] labels = {userIdLabel, amountLabel, cardLabel, pinLabel};
        JTextField[] fields = {userIdField, amountField, cardField, pinField};

        for (JLabel lbl : labels) lbl.setFont(emojiFont);
        for (JTextField fld : fields) fld.setFont(emojiFont);

        formPanel.add(userIdLabel);
        formPanel.add(userIdField);
        formPanel.add(amountLabel);
        formPanel.add(amountField);
        formPanel.add(cardLabel);
        formPanel.add(cardField);
        formPanel.add(pinLabel);
        formPanel.add(pinField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        payBtn = new JButton("✅ Pay");
        cancelBtn = new JButton("❌ Cancel");
        viewHistoryBtn = new JButton("📜 View History");

        JButton[] buttons = {payBtn, cancelBtn, viewHistoryBtn};
        for (JButton btn : buttons) {
            btn.setFont(emojiFont);
            btn.setBackground(new Color(135, 206, 250)); // Light sky blue
            btn.setForeground(Color.BLACK);
            btn.setFocusPainted(false);
            btn.setPreferredSize(new Dimension(200, 50));

            // Button hover effect
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent evt) {
                    btn.setBackground(new Color(100, 149, 237)); // Cornflower blue
                }

                public void mouseExited(MouseEvent evt) {
                    btn.setBackground(new Color(135, 206, 250));
                }
            });
        }

        buttonPanel.add(payBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(viewHistoryBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);

        payBtn.addActionListener(e -> processPayment());
        cancelBtn.addActionListener(e -> dispose());
        viewHistoryBtn.addActionListener(e -> viewPaymentHistory());
    }

    public PaymentPage(String customerID, double totalAmount, BookingConfirmation bookingConfirmation) {
        this(); // Call default constructor
        this.bookingConfirmation = bookingConfirmation;

        userIdField.setText(customerID);
        amountField.setText(String.valueOf(totalAmount));

        userIdField.setEditable(false);
        amountField.setEditable(false);
    }

    public PaymentPage(String customerId, double totalPrice, RBookingConfirmation rBookingConfirmation) {
        this(); // Call default constructor
        this.rBookingConfirmation = rBookingConfirmation; // Corrected variable name

        userIdField.setText(customerId);
        amountField.setText(String.valueOf(totalPrice));

        userIdField.setEditable(false);
        amountField.setEditable(false);
    }

    private void processPayment() {
        // Input validation
        String customerId = userIdField.getText().trim(); // Get from the field
        String cardNumber = cardField.getText().trim();
        String pin = new String(pinField.getPassword());

        if (customerId.isEmpty() || cardNumber.isEmpty() || pin.isEmpty()) {
            showWarning("Please fill all fields");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                showWarning("Amount must be positive");
                return;
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter a valid amount");
            return;
        }

        // Payment processing with transaction
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006")) {
            con.setAutoCommit(false); // Start transaction

            try {
                // 1. Check wallet balance
                double balance = getWalletBalance(con, customerId);
                if (balance < amount) {
                    showError("Insufficient balance in wallet");
                    return;
                }

                // 2. Deduct from wallet
                deductFromWallet(con, customerId, amount);

                // 3. Record payment
                recordPayment(con, customerId, amount, cardNumber);

                // 4. Confirm booking
                if (bookingConfirmation != null) {
                    bookingConfirmation.confirmBookingAfterPayment();
                } else if (rBookingConfirmation != null) {
                    rBookingConfirmation.confirmBookingAfterPayment();
                }

                con.commit(); // Commit transaction if all succeeds
                showSuccess("Payment successful!");
                new FeedbackForm(customerId); // Pass the customerId from the field
                dispose();

            } catch (SQLException ex) {
                con.rollback(); // Rollback on error
                handleDatabaseError(ex);
            }
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    // Helper methods
    private double getWalletBalance(Connection con, String customerId) throws SQLException {
        String query = "SELECT balance FROM wallet WHERE customer_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("balance");
            }
            throw new SQLException("Customer wallet not found");
        }
    }

    private void deductFromWallet(Connection con, String customerId, double amount) throws SQLException {
        String query = "UPDATE wallet SET balance = balance - ? WHERE customer_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setDouble(1, amount);
            stmt.setString(2, customerId);
            int updated = stmt.executeUpdate();
            if (updated != 1) {
                throw new SQLException("Failed to update wallet");
            }
        }
    }

    private void recordPayment(Connection con, String customerId, double amount, String cardNumber) throws SQLException {
        String query = "INSERT INTO payment (customer_id, amount_paid, card_number, payment_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, customerId);
            stmt.setDouble(2, amount);
            stmt.setString(3, cardNumber);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, "⚠️ " + message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, "❌ " + message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, "✅ " + message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDatabaseError(SQLException ex) {
        ex.printStackTrace();
        showError("Database error: " + ex.getMessage());
    }

    private void viewPaymentHistory() {
        String customerId = userIdField.getText().trim();
        if (customerId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter a Customer ID to view history.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006")) {
            String query = "SELECT payment_id, amount_paid, card_number, payment_date FROM payment WHERE customer_id = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();

            StringBuilder history = new StringBuilder("📜 Payment History:\n\n");
            while (rs.next()) {
                int id = rs.getInt("payment_id");
                double amt = rs.getDouble("amount_paid");
                String card = rs.getString("card_number");
                Timestamp date = rs.getTimestamp("payment_date");

                history.append("🧾 Payment ID: ").append(id)
                        .append(", 💲 Amount: $").append(amt)
                        .append(", 💳 Card: ").append(card)
                        .append(", 📅 Date: ").append(date)
                        .append("\n");
            }

            if (history.toString().equals("📜 Payment History:\n\n")) {
                history.append("❌ No payment history found.");
            }

            JTextArea textArea = new JTextArea(history.toString());
            textArea.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            JOptionPane.showMessageDialog(this, scrollPane, "📄 Payment History", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "💥 Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentPage());
    }
}


