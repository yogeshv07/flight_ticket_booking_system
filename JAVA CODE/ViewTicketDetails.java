package flight;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ViewTicketDetails extends JFrame {
    private JTextField txtPnr;
    private JButton btnView, btnBack;
    private JTable ticketTable;
    private String currentCustomerId;

    public ViewTicketDetails(String customerId) {
        this.currentCustomerId = customerId;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("✈️ Flight Booking - Ticket Details");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main panel with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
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

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🔍 View Ticket Details");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 36));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel customerLabel = new JLabel("Customer ID: " + currentCustomerId);
        customerLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        customerLabel.setForeground(new Color(70, 70, 70));
        customerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(customerLabel, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel lblPnr = new JLabel("🔎 Enter PNR:");
        lblPnr.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));

        txtPnr = createStyledTextField(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        txtPnr.setPreferredSize(new Dimension(300, 40));

        btnView = createStyledButton("📄 View Details", new Color(100, 149, 237));
        btnBack = createStyledButton("🔙 Back to Dashboard", new Color(169, 169, 169));

        searchPanel.add(lblPnr);
        searchPanel.add(txtPnr);
        searchPanel.add(btnView);
        searchPanel.add(btnBack);
        mainPanel.add(searchPanel, BorderLayout.CENTER);

        // Table Panel
        ticketTable = new JTable() {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 248, 255));
                }
                return c;
            }
        };

        styleTable();
        JScrollPane scrollPane = new JScrollPane(ticketTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 50, 50, 50));
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        // Event Listeners
        btnView.addActionListener(e -> loadTicketDetails());
        btnBack.addActionListener(e -> {
            new MainPage(currentCustomerId);
            dispose();
        });

        setVisible(true);
    }

    private JTextField createStyledTextField(Font font) {
        JTextField textField = new JTextField(20);
        textField.setFont(font);
        textField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return textField;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g2);
                g2.dispose();
            }
        };

        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(220, 45));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(Color.WHITE);
            }
        });

        return button;
    }

    private void styleTable() {
        ticketTable.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        ticketTable.setRowHeight(35);
        ticketTable.setGridColor(new Color(220, 220, 220));
        ticketTable.setSelectionBackground(new Color(100, 149, 237));
        ticketTable.setSelectionForeground(Color.WHITE);
        ticketTable.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = ticketTable.getTableHeader();
        header.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < ticketTable.getColumnCount(); i++) {
            ticketTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private Connection connectDatabase() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/flight", "root", "gopi2006");
    }

    private void loadTicketDetails() {
        String pnr = txtPnr.getText().trim();
        if (pnr.isEmpty()) {
            showErrorDialog("Input Error", "⚠️ Please enter a valid PNR number!");
            return;
        }

        try (Connection conn = connectDatabase()) {
            String query = "SELECT * FROM bookings WHERE pnr = ? AND customer_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, pnr);
            stmt.setString(2, currentCustomerId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                showInfoDialog("No Tickets Found",
                        "ℹ️ No ticket found for entered PNR or you don't have permission to view this ticket.");
                return;
            }

            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // Make table non-editable
                }
            };

            // Include passenger_type in the column headers
            model.setColumnIdentifiers(new String[]{
                    "PNR", "Customer ID", "Flight ID", "Seat", "Status",
                    "Price (₹)", "Booking Date", "Passenger Type"
            });

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("pnr"),
                        rs.getString("customer_id"),
                        rs.getString("flight_id"),
                        rs.getString("seat_number"),
                        rs.getString("status"),
                        rs.getDouble("total_price"),
                        rs.getTimestamp("booking_date"),
                        rs.getString("passenger_type")
                });
            }

            ticketTable.setModel(model);

            // Set custom column widths
            ticketTable.getColumnModel().getColumn(0).setPreferredWidth(120); // PNR
            ticketTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Customer ID
            ticketTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Flight ID
            ticketTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Seat
            ticketTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Status
            ticketTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Price
            ticketTable.getColumnModel().getColumn(6).setPreferredWidth(180); // Booking Date
            ticketTable.getColumnModel().getColumn(7).setPreferredWidth(120); // Passenger Type

        } catch (SQLException e) {
            e.printStackTrace();
            showErrorDialog("Database Error", "❌ Error loading ticket details: " + e.getMessage());
        }
    }

    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showInfoDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewTicketDetails("CS12345"));
    }
}