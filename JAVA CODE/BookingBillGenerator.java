

package flight;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingBillGenerator extends JFrame {
    private String loggedInCustomerId;
    private JFrame parentFrame;
    private static final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private static final Color SECONDARY_COLOR = new Color(240, 248, 255);
    private static final Color ERROR_COLOR = new Color(204, 0, 0);
    private static final Color SUCCESS_COLOR = new Color(0, 153, 51);

    public BookingBillGenerator(String customerId, JFrame parent) {
        this.loggedInCustomerId = customerId;
        this.parentFrame = parent;
        createPNRInputDialog();
    }

    private void createPNRInputDialog() {
        JDialog dialog = new JDialog(this, "Generate Ticket", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 250); // Increased dialog size
        dialog.setLocationRelativeTo(null);

        // Main panel with gradient background
        JPanel panel = new JPanel(new BorderLayout(10, 10)) {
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
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header label
        JLabel headerLabel = new JLabel("Generate Booking Ticket", JLabel.CENTER);
        headerLabel.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.BOLD, 18));
        headerLabel.setForeground(PRIMARY_COLOR);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // Input panel with increased field sizes
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Increased padding
        gbc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel("Enter PNR Number:");
        label.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(label, gbc);

        // Larger text field
        JTextField pnrField = new JTextField();
        pnrField.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 14));
        pnrField.setPreferredSize(new Dimension(250, 30)); // Increased size
        pnrField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10) // Increased padding
        ));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(pnrField, gbc);

        // Button panel with larger buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Increased spacing
        buttonPanel.setOpaque(false);

        JButton submitButton = createStyledButton("Generate Bill", PRIMARY_COLOR);
        submitButton.setPreferredSize(new Dimension(150, 35)); // Larger button
        JButton cancelButton = createStyledButton("Cancel", new Color(120, 120, 120));
        cancelButton.setPreferredSize(new Dimension(150, 35)); // Larger button

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        // Add components to main panel
        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(inputPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(panel);

        // Action listeners
        submitButton.addActionListener(e -> {
            String pnr = pnrField.getText().trim();
            if (!pnr.isEmpty()) {
                generateBookingBill(pnr);
                dialog.dispose();
            } else {
                showStyledMessageDialog(dialog, "Please enter a valid PNR number",
                        "Error", ERROR_COLOR, JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> {
            dialog.dispose();
            returnToMainPage();
        });

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                returnToMainPage();
            }
        });

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new java.awt.Font("Segoe UI Emoji", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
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

    private void showStyledMessageDialog(Component parent, String message, String title, Color headerColor, int messageType) {
        JOptionPane pane = new JOptionPane(message, messageType);
        JDialog dialog = pane.createDialog(parent, title);

        // Customize the dialog
        dialog.setLayout(new BorderLayout());

        // Create a header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(headerColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new java.awt.Font("Segoe UI Emoji", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Create content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(Color.WHITE);

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 13));
        contentPanel.add(messageLabel, BorderLayout.CENTER);

        // Add icon based on message type
        Icon icon = null;
        if (messageType == JOptionPane.ERROR_MESSAGE) {
            icon = UIManager.getIcon("OptionPane.errorIcon");
        } else if (messageType == JOptionPane.INFORMATION_MESSAGE) {
            icon = UIManager.getIcon("OptionPane.informationIcon");
        }

        if (icon != null) {
            JLabel iconLabel = new JLabel(icon);
            iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            contentPanel.add(iconLabel, BorderLayout.WEST);
        }

        // Add buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        JButton okButton = createStyledButton("OK", PRIMARY_COLOR);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);

        // Add components to dialog
        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private void returnToMainPage() {
        if (parentFrame != null) {
            parentFrame.setVisible(true);
        }
        this.dispose();
    }

    private static final String DB_URL = "jdbc:mysql://localhost:3306/flight";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "gopi2006";

    public static void generateBookingBill(String pnr) {
        Connection conn = null;
        try {
            // Create PDF directory if it doesn't exist
            File pdfDir = new File("C:\\Users\\Gopinath\\OneDrive\\Documents\\pdf");
            if (!pdfDir.exists()) {
                pdfDir.mkdirs();
            }

            // Database connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            // Query to get booking details
            String query = "SELECT b.pnr, b.customer_id, b.flight_id, b.seat_number, " +
                    "b.status, b.total_price, b.booking_date, b.passenger_type, " +
                    "c.name, c.nic_no, c.passport_id, c.contact_no, c.gmail_id, " +
                    "f.flight_name, f.source, f.destination, f.date, " +
                    "f.departure_time, f.arrival_time " +
                    "FROM bookings b " +
                    "JOIN customers c ON b.customer_id = c.customer_id " +
                    "JOIN flights f ON b.flight_id = f.flight_id " +
                    "WHERE b.pnr = ? " +
                    "ORDER BY f.date, f.departure_time";

            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, pnr);
            ResultSet rs = pstmt.executeQuery();

            // Data structures to store booking information
            List<Map<String, String>> flightDetails = new ArrayList<>();
            Map<String, List<Map<String, String>>> flightBookings = new HashMap<>();

            double totalAmount = 0;
            double cancelledAmount = 0;
            String customerName = "";
            String customerId = "";
            String bookingDate = "";

            // Process the result set
            while (rs.next()) {
                String flightId = rs.getString("flight_id");

                // Store customer info only once
                if (customerName.isEmpty()) {
                    customerName = rs.getString("name");
                    customerId = rs.getString("customer_id");
                    bookingDate = rs.getString("booking_date");
                }

                // Store flight details if not already stored
                if (flightDetails.stream().noneMatch(f -> f.get("flight_id").equals(flightId))) {
                    Map<String, String> flight = new HashMap<>();
                    flight.put("flight_id", flightId);
                    flight.put("flight_name", rs.getString("flight_name"));
                    flight.put("source", rs.getString("source"));
                    flight.put("destination", rs.getString("destination"));
                    flight.put("date", rs.getString("date"));
                    flight.put("departure_time", rs.getString("departure_time"));
                    flight.put("arrival_time", rs.getString("arrival_time"));
                    flightDetails.add(flight);
                }

                // Store booking details
                Map<String, String> booking = new HashMap<>();
                booking.put("seat_number", rs.getString("seat_number"));
                booking.put("total_price", String.valueOf(rs.getDouble("total_price")));
                booking.put("passenger_type", rs.getString("passenger_type"));
                booking.put("status", rs.getString("status"));

                flightBookings.computeIfAbsent(flightId, k -> new ArrayList<>()).add(booking);

                // Calculate totals
                if ("Confirmed".equalsIgnoreCase(rs.getString("status")) || "Booked".equalsIgnoreCase(rs.getString("status"))) {
                    totalAmount += rs.getDouble("total_price");
                } else if ("Cancelled".equalsIgnoreCase(rs.getString("status"))) {
                    cancelledAmount += rs.getDouble("total_price");
                }
            }

            boolean isRoundTrip = flightDetails.size() > 1;

            if (!flightBookings.isEmpty()) {
                // Create PDF document
                Document document = new Document();
                String fileName = "C:\\Users\\Gopinath\\OneDrive\\Documents\\pdf\\Booking_Bill_" + pnr + ".pdf";
                PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(fileName));
                document.open();

                // Add logo if available
                try {
                    Image logo = Image.getInstance("path_to_logo.png");
                    logo.scaleToFit(100, 100);
                    logo.setAlignment(Element.ALIGN_CENTER);
                    document.add(logo);
                } catch (Exception e) {
                    // Logo not found - continue without it
                }

                // Add title
                Font titleFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, new BaseColor(0, 51, 102));
                Paragraph title = new Paragraph("FLIGHT BOOKING RECEIPT", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                title.setSpacingAfter(15);
                document.add(title);

                // Add PNR with status
                PdfPTable pnrTable = new PdfPTable(1);
                pnrTable.setWidthPercentage(50);
                pnrTable.setHorizontalAlignment(Element.ALIGN_CENTER);

                boolean allCancelled = flightBookings.values().stream()
                        .flatMap(List::stream)
                        .allMatch(b -> "Cancelled".equalsIgnoreCase(b.get("status")));

                BaseColor statusColor = allCancelled ? new BaseColor(204, 0, 0) :
                        (cancelledAmount > 0 ? new BaseColor(255, 165, 0) :
                                new BaseColor(0, 102, 153));

                String statusText = allCancelled ? "CANCELLED" :
                        (cancelledAmount > 0 ? "PARTIALLY CANCELLED" : "CONFIRMED");

                PdfPCell pnrCell = new PdfPCell(new Phrase("PNR: " + pnr + " (" + statusText + ")",
                        new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.WHITE)));
                pnrCell.setBackgroundColor(statusColor);
                pnrCell.setBorderColor(BaseColor.DARK_GRAY);
                pnrCell.setBorderWidth(2);
                pnrCell.setPadding(10);
                pnrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                pnrTable.addCell(pnrCell);
                document.add(pnrTable);
                document.add(Chunk.NEWLINE);

                // Add customer details
                addStyledSectionTitle(document, "CUSTOMER DETAILS");

                PdfPTable customerTable = new PdfPTable(2);
                customerTable.setWidthPercentage(100);
                float[] columnWidths = {1f, 2f};
                customerTable.setWidths(columnWidths);
                customerTable.setSpacingBefore(10);
                customerTable.setSpacingAfter(15);

                addStyledTableRow(customerTable, "Customer Name", customerName);
                addStyledTableRow(customerTable, "Customer ID", customerId);
                addStyledTableRow(customerTable, "Booking Date", bookingDate);
                addStyledTableRow(customerTable, "Trip Type", isRoundTrip ? "Round Trip" : "One Way");
                document.add(customerTable);

                // Process each flight
                for (int i = 0; i < flightDetails.size(); i++) {
                    Map<String, String> flight = flightDetails.get(i);
                    String currentFlightId = flight.get("flight_id");
                    List<Map<String, String>> bookingsForFlight = flightBookings.get(currentFlightId);

                    // Add flight section title
                    addStyledSectionTitle(document, (isRoundTrip && i > 0) ?
                            "RETURN FLIGHT DETAILS" : "FLIGHT DETAILS");

                    // Add flight details table
                    PdfPTable flightTable = new PdfPTable(2);
                    flightTable.setWidthPercentage(100);
                    flightTable.setWidths(columnWidths);
                    flightTable.setSpacingBefore(10);
                    flightTable.setSpacingAfter(15);

                    addStyledTableRow(flightTable, "Flight Number", currentFlightId);
                    addStyledTableRow(flightTable, "Flight Name", flight.get("flight_name"));
                    addStyledTableRow(flightTable, "From", flight.get("source"));
                    addStyledTableRow(flightTable, "To", flight.get("destination"));
                    addStyledTableRow(flightTable, "Date", flight.get("date"));
                    addStyledTableRow(flightTable, "Departure Time", flight.get("departure_time"));
                    addStyledTableRow(flightTable, "Arrival Time", flight.get("arrival_time"));
                    document.add(flightTable);

                    // Add passenger details section
                    addStyledSectionTitle(document, "PASSENGER & SEAT DETAILS");

                    // Create passenger table
                    PdfPTable passengerTable = new PdfPTable(4);
                    passengerTable.setWidthPercentage(100);
                    passengerTable.setWidths(new float[]{1f, 1f, 1f, 1f});
                    passengerTable.setSpacingBefore(10);
                    passengerTable.setSpacingAfter(15);

                    // Add table headers
                    PdfPCell header1 = new PdfPCell(new Phrase("Seat Number",
                            new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));
                    PdfPCell header2 = new PdfPCell(new Phrase("Passenger Type",
                            new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));
                    PdfPCell header3 = new PdfPCell(new Phrase("Price",
                            new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));
                    PdfPCell header4 = new PdfPCell(new Phrase("Status",
                            new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));

                    header1.setBackgroundColor(new BaseColor(0, 102, 153));
                    header2.setBackgroundColor(new BaseColor(0, 102, 153));
                    header3.setBackgroundColor(new BaseColor(0, 102, 153));
                    header4.setBackgroundColor(new BaseColor(0, 102, 153));
                    header1.setPadding(8);
                    header2.setPadding(8);
                    header3.setPadding(8);
                    header4.setPadding(8);

                    passengerTable.addCell(header1);
                    passengerTable.addCell(header2);
                    passengerTable.addCell(header3);
                    passengerTable.addCell(header4);

                    // Calculate flight subtotals
                    double flightSubtotal = 0;
                    double flightCancelledAmount = 0;
                    for (Map<String, String> booking : bookingsForFlight) {
                        String status = booking.get("status");
                        BaseColor statusCellColor = BaseColor.WHITE;
                        if ("Cancelled".equalsIgnoreCase(status)) {
                            statusCellColor = new BaseColor(255, 230, 230);
                            flightCancelledAmount += Double.parseDouble(booking.get("total_price"));
                        } else if ("Confirmed".equalsIgnoreCase(status) || "Booked".equalsIgnoreCase(status)) {
                            statusCellColor = new BaseColor(230, 255, 230);
                            flightSubtotal += Double.parseDouble(booking.get("total_price"));
                        }

                        // Add passenger row
                        passengerTable.addCell(createTableCell(booking.get("seat_number"), Element.ALIGN_CENTER));
                        passengerTable.addCell(createTableCell(
                                booking.get("passenger_type") != null ?
                                        booking.get("passenger_type") : "ADULT",
                                Element.ALIGN_CENTER));
                        passengerTable.addCell(createTableCell("₹" + booking.get("total_price"), Element.ALIGN_RIGHT));

                        PdfPCell statusCell = createTableCell(status.toUpperCase(), Element.ALIGN_CENTER);
                        statusCell.setBackgroundColor(statusCellColor);
                        passengerTable.addCell(statusCell);
                    }

                    document.add(passengerTable);

                    // Add subtotal table
                    PdfPTable subtotalTable = new PdfPTable(2);
                    subtotalTable.setWidthPercentage(60);
                    subtotalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

                    if (flightCancelledAmount > 0) {
                        PdfPCell cancelledCell = new PdfPCell(new Phrase("Cancelled Amount: ₹" + String.format("%.2f", flightCancelledAmount),
                                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.RED)));
                        cancelledCell.setBorder(Rectangle.NO_BORDER);
                        cancelledCell.setPadding(5);
                        cancelledCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                        subtotalTable.addCell(cancelledCell);
                    }

                    PdfPCell subtotalCell = new PdfPCell(new Phrase("Subtotal: ₹" + String.format("%.2f", flightSubtotal),
                            new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK)));
                    subtotalCell.setBorder(Rectangle.NO_BORDER);
                    subtotalCell.setPadding(5);
                    subtotalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    subtotalTable.addCell(subtotalCell);

                    document.add(subtotalTable);

                    // Add space between flights for round trips
                    if (isRoundTrip && i < flightDetails.size() - 1) {
                        document.add(Chunk.NEWLINE);
                        document.add(new Paragraph(" "));
                    }
                }

                // Add total amount
                PdfPTable totalTable = new PdfPTable(1);
                totalTable.setWidthPercentage(50);
                totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

                String totalText = "TOTAL AMOUNT: ₹" + String.format("%.2f", totalAmount);
                if (cancelledAmount > 0) {
                    totalText += " (Original: ₹" + String.format("%.2f", totalAmount + cancelledAmount) + ")";
                }

                PdfPCell totalCell = new PdfPCell(new Phrase(totalText,
                        new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE)));

                if (cancelledAmount > 0) {
                    totalCell.setBackgroundColor(new BaseColor(255, 165, 0));
                } else {
                    totalCell.setBackgroundColor(new BaseColor(0, 102, 0));
                }

                totalCell.setBorderColor(BaseColor.DARK_GRAY);
                totalCell.setBorderWidth(2);
                totalCell.setPadding(10);
                totalCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                totalTable.addCell(totalCell);
                document.add(totalTable);

                // Add footer
                Paragraph footer = new Paragraph();
                footer.add(new Chunk("Thank you for choosing our airline!\n",
                        new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, new BaseColor(0, 51, 102))));
                footer.add(new Chunk("For any queries, contact support@airline.com or call +1 (800) 123-4567",
                        new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.DARK_GRAY)));
                footer.setAlignment(Element.ALIGN_CENTER);
                footer.setSpacingBefore(20);

                LineSeparator footerSeparator = new LineSeparator();
                footerSeparator.setLineColor(new BaseColor(200, 200, 200));
                footerSeparator.setLineWidth(1);
                document.add(footerSeparator);

                document.add(footer);

                // Close document
                document.close();
                writer.close();

                showSuccessMessage("Booking Ticket generated successfully!", "Success");
            } else {
                showErrorMessage("No bookings found with PNR: " + pnr, "Error");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showErrorMessage("Error generating PDF: " + e.getMessage(), "Error");
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void showSuccessMessage(String message, String title) {
        // Create a custom dialog instead of using JOptionPane
        JDialog dialog = new JDialog((JFrame)null, title, true);
        dialog.setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 153, 51));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new java.awt.Font("Segoe UI Emoji", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(Color.WHITE);

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 13));
        contentPanel.add(messageLabel, BorderLayout.CENTER);

        JLabel iconLabel = new JLabel(UIManager.getIcon("OptionPane.informationIcon"));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        contentPanel.add(iconLabel, BorderLayout.WEST);
        dialog.add(contentPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton okButton = new JButton("OK");
        okButton.setBackground(new Color(0, 153, 51));
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    private static void showErrorMessage(String message, String title) {
        // Create a custom dialog instead of using JOptionPane
        JDialog dialog = new JDialog((JFrame)null, title, true);
        dialog.setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(204, 0, 0));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new java.awt.Font("Segoe UI Emoji", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        dialog.add(headerPanel, BorderLayout.NORTH);

        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(Color.WHITE);

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 13));
        contentPanel.add(messageLabel, BorderLayout.CENTER);

        JLabel iconLabel = new JLabel(UIManager.getIcon("OptionPane.errorIcon"));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        contentPanel.add(iconLabel, BorderLayout.WEST);
        dialog.add(contentPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton okButton = new JButton("OK");
        okButton.setBackground(new Color(204, 0, 0));
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    private static PdfPCell createTableCell(String content, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(content,
                new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK)));
        cell.setPadding(8);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(alignment);
        cell.setBorderColor(new BaseColor(220, 220, 220));
        return cell;
    }

    private static void addStyledTableRow(PdfPTable table, String label, String value) {
        Font labelFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, new BaseColor(70, 70, 70));
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);

        PdfPCell labelCell = new PdfPCell(new Phrase(label + ":", labelFont));
        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));

        labelCell.setBackgroundColor(new BaseColor(240, 248, 255));
        valueCell.setBackgroundColor(new BaseColor(255, 255, 255));

        labelCell.setBorderColor(new BaseColor(220, 220, 220));
        valueCell.setBorderColor(new BaseColor(220, 220, 220));

        labelCell.setPadding(8);
        valueCell.setPadding(8);

        labelCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        valueCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private static void addStyledSectionTitle(Document document, String titleText) throws DocumentException {
        Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, new BaseColor(0, 102, 204));
        Paragraph section = new Paragraph(titleText, sectionFont);
        section.setSpacingBefore(20);
        section.setSpacingAfter(10);
        section.setAlignment(Element.ALIGN_LEFT);
        document.add(section);

        LineSeparator separator = new LineSeparator();
        separator.setLineColor(new BaseColor(200, 200, 200));
        separator.setLineWidth(0.5f);
        separator.setPercentage(50);
        document.add(new Chunk(separator));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            JFrame frame = new JFrame("PNR Input");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 200);
            frame.setLocationRelativeTo(null);

            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JLabel label = new JLabel("Enter PNR Number:");
            label.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 14));
            JTextField pnrField = new JTextField(20);
            pnrField.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 14));

            JButton submitButton = new JButton("Generate Ticket");
            submitButton.setFont(new java.awt.Font("Segoe UI Emoji", Font.BOLD, 12));
            submitButton.setBackground(new Color(0, 102, 204));
            submitButton.setForeground(Color.WHITE);
            submitButton.setFocusPainted(false);

            JButton cancelButton = new JButton("Cancel");
            cancelButton.setFont(new java.awt.Font("Segoe UI Emoji", Font.BOLD, 12));
            cancelButton.setBackground(new Color(120, 120, 120));
            cancelButton.setForeground(Color.WHITE);
            cancelButton.setFocusPainted(false);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            buttonPanel.add(submitButton);
            buttonPanel.add(cancelButton);

            JPanel inputPanel = new JPanel();
            inputPanel.add(label);
            inputPanel.add(pnrField);

            panel.add(inputPanel, BorderLayout.CENTER);
            panel.add(buttonPanel, BorderLayout.SOUTH);
            frame.add(panel);

            submitButton.addActionListener(e -> {
                String pnr = pnrField.getText().trim();
                if (!pnr.isEmpty()) {
                    generateBookingBill(pnr);
                    frame.dispose();
                } else {
                    JOptionPane.showMessageDialog(frame,
                            "Please enter a valid PNR number",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            cancelButton.addActionListener(e -> frame.dispose());

            frame.setVisible(true);
        });
    }
}