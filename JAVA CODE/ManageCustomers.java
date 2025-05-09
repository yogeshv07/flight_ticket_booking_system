package flight;

import javax.swing.*;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class ManageCustomers extends JFrame {
    private JTextField idField, nameField, nicField, passportField, addressField, contactField, gmailField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> genderBox;
    private JDateChooser dobChooser;
    private Connection conn;
    private PreparedStatement stmt;

    public ManageCustomers() {
        setTitle("Customer Management");
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(Color.WHITE);// Maximize window
        setUndecorated(true); // Remove title bar and borders


        JPanel mainPanel = new JPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(240, 248, 255),
                        getWidth(), getHeight(), new Color(230, 230, 250));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        JLabel titleLabel = new JLabel("👥 CUSTOMER MANAGEMENT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        // Update the title label font to support emojis
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 42));




        JPanel formPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.setColor(new Color(200, 200, 200));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
            }
        };

        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        Font labelFont = new Font("Segoe UI Emoji", Font.BOLD, 18);
        Font fieldFont = new Font("Segoe UI Emoji", Font.PLAIN, 16);

        idField = createStyledTextField();
        nameField = createStyledTextField();
        nicField = createStyledTextField();
        passportField = createStyledTextField();
        addressField = createStyledTextField();
        contactField = createStyledTextField();
        gmailField = createStyledTextField();
        passwordField = createStyledPasswordField();
        confirmPasswordField = createStyledPasswordField();

        dobChooser = new JDateChooser();
        dobChooser.setDateFormatString("yyyy-MM-dd");
        dobChooser.setFont(fieldFont);
        ((JTextField) dobChooser.getDateEditor().getUiComponent()).setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderBox.setFont(fieldFont);
        genderBox.setBackground(Color.WHITE);
        genderBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        int row = 0;
        addRow(formPanel, gbc, row++, "🆔 Customer ID:", idField, labelFont);
        addRow(formPanel, gbc, row++, "👤 Full Name:", nameField, labelFont);
        addRow(formPanel, gbc, row++, "📛 NIC No:", nicField, labelFont);
        addRow(formPanel, gbc, row++, "🛂 Passport ID:", passportField, labelFont);
        addRow(formPanel, gbc, row++, "🏠 Address:", addressField, labelFont);
        addRow(formPanel, gbc, row++, "🎂 Date of Birth:", dobChooser, labelFont);
        addRow(formPanel, gbc, row++, "🚻 Gender:", genderBox, labelFont);
        addRow(formPanel, gbc, row++, "📞 Contact No:", contactField, labelFont);
        addRow(formPanel, gbc, row++, "📧 Email:", gmailField, labelFont);
        addRow(formPanel, gbc, row++, "🔐 Password:", passwordField, labelFont);
        addRow(formPanel, gbc, row++, "✅ Confirm Password:", confirmPasswordField, labelFont);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);

        JButton addButton = createStyledButton("➕ Add", new Color(46, 125, 50));
        JButton searchButton = createStyledButton("🔍 Search", new Color(13, 71, 161));
        JButton updateButton = createStyledButton("♻️ Update", new Color(245, 127, 23));
        JButton deleteButton = createStyledButton("❌ Delete", new Color(198, 40, 40));
        JButton clearButton = createStyledButton("🧹 Clear", new Color(74, 20, 140));
        JButton backButton = createStyledButton("⬅️ Back", new Color(69, 90, 100));

        buttonPanel.add(addButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCustomer());
        searchButton.addActionListener(e -> searchCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearFields());
        backButton.addActionListener(e -> {
            dispose();
            new AdminMainPage();
        });

        connectDB();
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(22);
        field.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(22);
        field.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component inputField, Font labelFont) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setForeground(new Color(55, 71, 79));
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(inputField, gbc);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(180, 50));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private void connectDB() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed: " + e.getMessage());
        }
    }

    private void addCustomer() {
        try {
            String sql = "INSERT INTO customers (customer_id, name, nic_no, passport_id, address, dob, gender, contact_no, gmail_id, password, confirm_password) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, idField.getText());
            stmt.setString(2, nameField.getText());
            stmt.setString(3, nicField.getText());
            stmt.setString(4, passportField.getText());
            stmt.setString(5, addressField.getText());
            stmt.setString(6, new SimpleDateFormat("yyyy-MM-dd").format(dobChooser.getDate()));
            stmt.setString(7, genderBox.getSelectedItem().toString());
            stmt.setString(8, contactField.getText());
            stmt.setString(9, gmailField.getText());
            stmt.setString(10, new String(passwordField.getPassword()));
            stmt.setString(11, new String(confirmPasswordField.getPassword()));

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Added Successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void searchCustomer() {
        try {
            String sql = "SELECT * FROM customers WHERE customer_id = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, idField.getText());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                nicField.setText(rs.getString("nic_no"));
                passportField.setText(rs.getString("passport_id"));
                addressField.setText(rs.getString("address"));
                dobChooser.setDate(rs.getDate("dob"));
                genderBox.setSelectedItem(rs.getString("gender"));
                contactField.setText(rs.getString("contact_no"));
                gmailField.setText(rs.getString("gmail_id"));
                passwordField.setText(rs.getString("password"));
                confirmPasswordField.setText(rs.getString("confirm_password"));
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Customer Not Found!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❗Search Error: " + e.getMessage());
        }
    }

    private void updateCustomer() {
        try {
            String sql = "UPDATE customers SET name=?, nic_no=?, passport_id=?, address=?, dob=?, gender=?, contact_no=?, gmail_id=?, password=?, confirm_password=? WHERE customer_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, nameField.getText());
            stmt.setString(2, nicField.getText());
            stmt.setString(3, passportField.getText());
            stmt.setString(4, addressField.getText());
            stmt.setString(5, new SimpleDateFormat("yyyy-MM-dd").format(dobChooser.getDate()));
            stmt.setString(6, genderBox.getSelectedItem().toString());
            stmt.setString(7, contactField.getText());
            stmt.setString(8, gmailField.getText());
            stmt.setString(9, new String(passwordField.getPassword()));
            stmt.setString(10, new String(confirmPasswordField.getPassword()));
            stmt.setString(11, idField.getText());

            int result = stmt.executeUpdate();
            if (result > 0)
                JOptionPane.showMessageDialog(this, "✅ Customer Updated Successfully");
            else
                JOptionPane.showMessageDialog(this, "⚠️ Customer Not Found!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❗Update Error: " + e.getMessage());
        }
    }
    private void deleteCustomer() {
        try {
            // Start transaction
            conn.setAutoCommit(false);

            // First delete from all dependent tables
            String[] dependentTables = {"wallet", "feedback"};
            for (String table : dependentTables) {
                String deleteSql = "DELETE FROM " + table + " WHERE customer_id=?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
                    stmt.setString(1, idField.getText());
                    stmt.executeUpdate();
                }
            }

            // Then delete customer
            String deleteCustomerSql = "DELETE FROM customers WHERE customer_id=?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCustomerSql)) {
                stmt.setString(1, idField.getText());
                int result = stmt.executeUpdate();

                if (result > 0) {
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "✅ Customer deleted successfully");
                    clearFields();
                } else {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "⚠️ Customer Not Found!");
                }
            }
        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "❗Delete Error: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        nicField.setText("");
        passportField.setText("");
        addressField.setText("");
        contactField.setText("");
        gmailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        dobChooser.setDate(null);
        genderBox.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ManageCustomers().setVisible(true);
        });
    }
}
