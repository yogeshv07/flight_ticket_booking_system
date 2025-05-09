package flight;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class Wallet extends JFrame {
    private JTextField customerIdField;
    private JTextField amountField;
    private JLabel balanceLabel;
    private JTextArea historyArea;
    private JButton checkBalanceBtn, addMoneyBtn, payBtn, viewHistoryBtn, backBtn;
    private String currentCustomerId;

    // Modern color scheme
    private final Color PRIMARY_COLOR = new Color(0, 102, 153); // Deep blue
    private final Color SECONDARY_COLOR = new Color(240, 248, 255); // Alice blue
    private final Color ACCENT_COLOR = new Color(255, 153, 51); // Orange
    private final Color TEXT_COLOR = new Color(51, 51, 51); // Dark gray
    private final Color SUCCESS_COLOR = new Color(46, 125, 50); // Green
    private final Color WARNING_COLOR = new Color(198, 40, 40); // Red

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/flight";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "gopi2006";

    public Wallet(String customerId) {
        this.currentCustomerId = customerId;
        initializeUI();
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            createTablesIfNotExists();
        } catch (ClassNotFoundException e) {
            showMessageDialog("Error", "MySQL JDBC Driver not found!", WARNING_COLOR);
            e.printStackTrace();
        }
    }

    private void createTablesIfNotExists() {
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = con.createStatement()) {

            // Create wallet table if not exists
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS wallet (" +
                    "customer_id VARCHAR(20) PRIMARY KEY, " +
                    "balance DECIMAL(10,2) NOT NULL)");

            // Create transactions table if not exists
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (" +
                    "transaction_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "customer_id VARCHAR(20) NOT NULL, " +
                    "type VARCHAR(10) NOT NULL, " +
                    "amount DECIMAL(10,2) NOT NULL, " +
                    "trans_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

        } catch (SQLException e) {
            showMessageDialog("Error", "Failed to create database tables!", WARNING_COLOR);
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void initializeUI() {
        setTitle("Digital Wallet");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Main panel with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, SECONDARY_COLOR, getWidth(), getHeight(), Color.WHITE);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = createContentPanel();
        mainPanel.add(new JScrollPane(contentPanel), BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        customerIdField.setText(currentCustomerId);
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Title Label
        JLabel titleLabel = new JLabel("DIGITAL WALLET", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        titleLabel.setForeground(PRIMARY_COLOR);

        // Customer ID Label
        JLabel customerLabel = new JLabel("Customer ID: " + currentCustomerId);
        customerLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        customerLabel.setForeground(TEXT_COLOR);
        customerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(customerLabel, BorderLayout.SOUTH);

        return headerPanel;
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 220, 255)),
                new EmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI Emoji", Font.PLAIN, 18);
        Font fieldFont = new Font("Segoe UI Emoji", Font.PLAIN, 16);

        // Customer ID Field
        addFormField(contentPanel, gbc, 0, "Customer ID:", labelFont);
        customerIdField = createStyledTextField(fieldFont);
        customerIdField.setEditable(false);
        gbc.gridx = 1;
        contentPanel.add(customerIdField, gbc);

        // Balance Display
        balanceLabel = new JLabel("₹0.00", JLabel.CENTER);
        balanceLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        balanceLabel.setForeground(SUCCESS_COLOR);
        balanceLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        contentPanel.add(balanceLabel, gbc);

        // Check Balance Button
        checkBalanceBtn = createStyledButton("Check Balance", PRIMARY_COLOR);
        checkBalanceBtn.addActionListener(e -> checkBalance());
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        contentPanel.add(checkBalanceBtn, gbc);

        // Amount Field
        addFormField(contentPanel, gbc, 3, "Amount:", labelFont);
        amountField = createStyledTextField(fieldFont);
        gbc.gridx = 1;
        contentPanel.add(amountField, gbc);

        // Action Buttons
        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        actionPanel.setOpaque(false);

        addMoneyBtn = createStyledButton("Add Money", SUCCESS_COLOR);
        addMoneyBtn.addActionListener(e -> updateBalance(true));
        actionPanel.add(addMoneyBtn);

        payBtn = createStyledButton("Make Payment", WARNING_COLOR);
        payBtn.addActionListener(e -> updateBalance(false));
        actionPanel.add(payBtn);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        contentPanel.add(actionPanel, gbc);

        // View History Button
        viewHistoryBtn = createStyledButton("View Transaction History", ACCENT_COLOR);
        viewHistoryBtn.addActionListener(e -> viewHistory());
        gbc.gridy = 5;
        contentPanel.add(viewHistoryBtn, gbc);

        // History Area
        historyArea = new JTextArea(10, 40);
        historyArea.setEditable(false);
        historyArea.setFont(fieldFont);
        historyArea.setBackground(Color.WHITE);
        historyArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_COLOR, 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.getViewport().setBackground(Color.WHITE);
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.BOTH;
        contentPanel.add(scrollPane, gbc);

        return contentPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        backBtn = createStyledButton("Back to Dashboard", new Color(158, 158, 158));
        backBtn.addActionListener((ActionEvent e) -> {
            dispose();
            new MainPage(currentCustomerId);
        });

        buttonPanel.add(backBtn);
        return buttonPanel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, Font font) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(font);
        label.setForeground(TEXT_COLOR);
        panel.add(label, gbc);
    }

    private JTextField createStyledTextField(Font font) {
        JTextField textField = new JTextField(25);
        textField.setFont(font);
        textField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_COLOR, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        textField.setBackground(Color.WHITE);
        return textField;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(220, 45));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bgColor.darker(), 1),
                new EmptyBorder(5, 15, 5, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void checkBalance() {
        String customerId = customerIdField.getText();
        if (customerId.isEmpty()) {
            showMessageDialog("Warning", "Please enter Customer ID!", WARNING_COLOR);
            return;
        }

        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT balance FROM wallet WHERE customer_id = ?");
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                balanceLabel.setText("₹" + String.format("%.2f", rs.getDouble("balance")));
                showMessageDialog("Success", "Balance checked successfully!", SUCCESS_COLOR);
            } else {
                balanceLabel.setText("₹0.00");
                showMessageDialog("Information", "No wallet found. Add money to create one.", PRIMARY_COLOR);
            }
        } catch (SQLException ex) {
            showMessageDialog("Error", "Database connection error: " + ex.getMessage(), WARNING_COLOR);
            ex.printStackTrace();
        }
    }

    private void updateBalance(boolean addMoney) {
        String customerId = customerIdField.getText();
        String amountText = amountField.getText();

        if (customerId.isEmpty() || amountText.isEmpty()) {
            showMessageDialog("Warning", "Please fill all fields!", WARNING_COLOR);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                showMessageDialog("Warning", "Amount must be positive!", WARNING_COLOR);
                return;
            }
        } catch (NumberFormatException e) {
            showMessageDialog("Warning", "Please enter a valid amount!", WARNING_COLOR);
            return;
        }

        try (Connection con = getConnection()) {
            con.setAutoCommit(false); // Start transaction

            // Check if wallet exists
            PreparedStatement ps = con.prepareStatement(
                    "SELECT balance FROM wallet WHERE customer_id = ? FOR UPDATE");
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();

            double newBalance = 0;
            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");
                newBalance = addMoney ? (currentBalance + amount) : (currentBalance - amount);

                if (!addMoney && newBalance < 0) {
                    showMessageDialog("Warning", "Insufficient balance!", WARNING_COLOR);
                    con.rollback();
                    return;
                }

                // Update wallet balance
                ps = con.prepareStatement(
                        "UPDATE wallet SET balance = ? WHERE customer_id = ?");
                ps.setDouble(1, newBalance);
                ps.setString(2, customerId);
                ps.executeUpdate();
            } else {
                if (!addMoney) {
                    showMessageDialog("Warning", "No wallet found!", WARNING_COLOR);
                    con.rollback();
                    return;
                }
                newBalance = amount;
                // Create new wallet
                ps = con.prepareStatement(
                        "INSERT INTO wallet (customer_id, balance) VALUES (?, ?)");
                ps.setString(1, customerId);
                ps.setDouble(2, amount);
                ps.executeUpdate();
            }

            // Log transaction
            logTransaction(con, customerId, addMoney ? "Credit" : "Debit", amount);

            con.commit(); // Commit transaction
            balanceLabel.setText("₹" + String.format("%.2f", newBalance));
            showMessageDialog("Success", "Balance updated successfully!", SUCCESS_COLOR);
            amountField.setText("");
        } catch (SQLException ex) {
            showMessageDialog("Error", "Transaction failed: " + ex.getMessage(), WARNING_COLOR);
            ex.printStackTrace();
        }
    }

    private void logTransaction(Connection con, String customerId, String type, double amount) throws SQLException {
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO transactions (customer_id, type, amount) VALUES (?, ?, ?)");
        ps.setString(1, customerId);
        ps.setString(2, type);
        ps.setDouble(3, amount);
        ps.executeUpdate();
    }

    private void viewHistory() {
        String customerId = customerIdField.getText();
        if (customerId.isEmpty()) {
            showMessageDialog("Warning", "Please enter Customer ID!", WARNING_COLOR);
            return;
        }

        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT type, amount, trans_date FROM transactions " +
                            "WHERE customer_id = ? ORDER BY trans_date DESC");
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();

            StringBuilder history = new StringBuilder("Transaction History:\n\n");
            history.append(String.format("%-10s %-15s %-20s\n", "Type", "Amount", "Date"));
            history.append("----------------------------------------\n");

            while (rs.next()) {
                history.append(String.format("%-10s ₹%-15.2f %-20s\n",
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("trans_date")));
            }

            historyArea.setText(history.toString());
        } catch (SQLException ex) {
            showMessageDialog("Error", "Failed to load transaction history: " + ex.getMessage(), WARNING_COLOR);
            ex.printStackTrace();
        }
    }

    private void showMessageDialog(String title, String message, Color color) {
        // Create a custom dialog without using JOptionPane's default buttons
        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(color);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(Color.WHITE);

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        contentPanel.add(messageLabel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton okButton = createStyledButton("OK", color);
        okButton.setPreferredSize(new Dimension(100, 30));
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);

        // Add components to dialog
        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Wallet("CS12345"));
    }
}