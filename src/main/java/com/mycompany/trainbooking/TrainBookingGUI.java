package com.mycompany.trainbooking;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.ListIterator;

public class TrainBookingGUI extends JFrame {

    static class Passenger {
        private String name;
        private int age;
        private String gender;
        private String fromLoc;
        private String toLoc;
        private String cnic;
        private String dateStr;
        private String timeStr;
        private String ticketNumber;
        private LocalDateTime bookingTimestamp;

        public Passenger(String name, int age, String gender, String fromLoc, String toLoc, String cnic, String dateStr, String timeStr, String ticketNumber) {
            this.name = name;
            this.age = age;
            this.gender = gender;
            this.fromLoc = fromLoc;
            this.toLoc = toLoc;
            this.cnic = cnic;
            this.dateStr = dateStr;
            this.timeStr = timeStr;
            this.ticketNumber = ticketNumber;
            this.bookingTimestamp = LocalDateTime.now();
        }

        public String getCnic() { return cnic; }
        public String getTicketNumber() { return ticketNumber; }
        public String getName() { return name; }

        public Object[] toRowData() {
            return new Object[]{ticketNumber, name, cnic, age, gender, fromLoc, toLoc, dateStr, timeStr};
        }

        public Object[] toCancelledRowData() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return new Object[]{ticketNumber, name, cnic, fromLoc + " -> " + toLoc, bookingTimestamp.format(formatter)};
        }

        public String getStyledHtml() {
            return "<html><body style='width: 300px; font-family: SansSerif; padding: 10px;'>" +
                    "<div style='background-color: #003366; color: white; padding: 10px; text-align: center; border-radius: 5px 5px 0 0;'>" +
                    "<h2 style='margin:0;'>PASSENGER TICKET</h2></div>" +
                    "<div style='border: 1px solid #003366; padding: 15px; background-color: #f9f9f9;'>" +
                    "<p><b>Ticket No:</b> <span style='color: #cc0000;'>" + ticketNumber + "</span></p>" +
                    "<p><b>Name:</b> " + name.toUpperCase() + "</p>" +
                    "<p><b>CNIC:</b> " + cnic + "</p>" +
                    "<hr>" +
                    "<p><b>From:</b> " + fromLoc + " <br><b>To:</b> " + toLoc + "</p>" +
                    "<p><b>Date:</b> " + dateStr + " <br><b>Time:</b> " + timeStr + "</p>" +
                    "</div></body></html>";
        }

        public String getTicketDetails() {
            return "--------------------------------------------------\n" +
                    "         RAILWAY TICKET CONFIRMATION        \n" +
                    "--------------------------------------------------\n" +
                    " Ticket No   : " + ticketNumber + "\n" +
                    " Passenger   : " + name.toUpperCase() + "\n" +
                    " CNIC / ID   : " + cnic + "\n" +
                    "--------------------------------------------------\n" +
                    " Departure   : " + fromLoc + "\n" +
                    " Destination : " + toLoc + "\n" +
                    " Date        : " + dateStr + "\n" +
                    " Dep. Time   : " + timeStr + "\n" +
                    "--------------------------------------------------\n" +
                    " Status: CONFIRMED | Have a safe journey!\n" +
                    "--------------------------------------------------";
        }
    }

    static class TrainBookingSystem {
        private LinkedList<Passenger> passengerList;
        private LinkedList<Passenger> cancelledList;
        private static int ticketCounter = 1000;

        public TrainBookingSystem() {
            this.passengerList = new LinkedList<>();
            this.cancelledList = new LinkedList<>();
        }

        public boolean isCnicDuplicate(String cnic) {
            for (Passenger p : passengerList) {
                if (p.getCnic().equalsIgnoreCase(cnic)) return true;
            }
            return false;
        }

        public Passenger addPassenger(String name, int age, String gender, String from, String to, String cnic, String date, String time) {
            String ticketNumber = "TKT-" + (++ticketCounter);
            Passenger passenger = new Passenger(name, age, gender, from, to, cnic, date, time, ticketNumber);
            passengerList.add(passenger);
            return passenger;
        }

        public Passenger searchPassengerByCnic(String cnic) {
            for (Passenger p : passengerList) {
                if (p.getCnic().equalsIgnoreCase(cnic)) {
                    return p;
                }
            }
            return null;
        }

        public boolean deletePassengerByCnic(String cnic) {
            ListIterator<Passenger> iterator = passengerList.listIterator();
            while (iterator.hasNext()) {
                Passenger p = iterator.next();
                if (p.getCnic().equalsIgnoreCase(cnic)) {
                    cancelledList.add(p);
                    iterator.remove();
                    return true;
                }
            }
            return false;
        }

        public LinkedList<Passenger> getPassengers() { return passengerList; }
        public LinkedList<Passenger> getCancelledPassengers() { return cancelledList; }
    }

    private TrainBookingSystem system;
    private JTable passengerTable;
    private DefaultTableModel tableModel;

    private final Color BG_COLOR = new Color(236, 240, 241);
    private final Color GRADIENT_START = new Color(52, 148, 230);
    private final Color GRADIENT_END = new Color(43, 50, 178);

    public TrainBookingGUI() {
        system = new TrainBookingSystem();
        setTitle("Railway Management System - Admin Dashboard");
        setSize(1280, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);


        GradientPanel headerPanel = new GradientPanel(GRADIENT_START, GRADIENT_END);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 30, 20));
        headerPanel.setPreferredSize(new Dimension(1280, 100));

        try {
            URL iconUrl = new URL("https://cdn-icons-png.flaticon.com/512/821/821354.png");
            ImageIcon icon = new ImageIcon(new ImageIcon(iconUrl).getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH));
            JLabel iconLabel = new JLabel(icon);
            headerPanel.add(iconLabel);
        } catch (Exception e) {}

        JLabel titleLabel = new JLabel("Railway Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        add(headerPanel, BorderLayout.NORTH);


        JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(BG_COLOR);
        mainContentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"Ticket #", "Name", "CNIC", "Age", "Gender", "Departure", "Destination", "Date", "Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        passengerTable = new JTable(tableModel);
        styleTable(passengerTable);

        JScrollPane scrollPane = new JScrollPane(passengerTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        mainContentPanel.add(tableCard, BorderLayout.CENTER);
        add(mainContentPanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 25));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        RoundedButton btnBook = new RoundedButton("Book Ticket", new Color(46, 204, 113), new Color(39, 174, 96));
        RoundedButton btnSearch = new RoundedButton("Search Passenger", new Color(243, 156, 18), new Color(211, 84, 0));
        RoundedButton btnCancel = new RoundedButton("Cancel Booking", new Color(231, 76, 60), new Color(192, 57, 43));
        RoundedButton btnHistory = new RoundedButton("History", new Color(52, 152, 219), new Color(41, 128, 185));
        RoundedButton btnExit = new RoundedButton("Exit", new Color(149, 165, 166), new Color(127, 140, 141));

        buttonPanel.add(btnBook);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnHistory);
        buttonPanel.add(btnExit);

        add(buttonPanel, BorderLayout.SOUTH);


        btnBook.addActionListener(e -> showRealWorldBookingForm());

        btnSearch.addActionListener(e -> {
            String cnic = JOptionPane.showInputDialog(this, "Enter CNIC to Search:");
            if (cnic != null) {
                cnic = cnic.trim();
                if (!cnic.matches("^\\d{5}-\\d{7}-\\d{1}$")) {
                    showError("Invalid CNIC Format!\nPlease use: 12345-1234567-1");
                    return;
                }
                Passenger p = system.searchPassengerByCnic(cnic);
                if (p == null) {
                    showError("No Passenger found with CNIC: " + cnic);
                    return;
                }
                JLabel infoLabel = new JLabel(p.getStyledHtml());
                JOptionPane.showMessageDialog(this, infoLabel, "Passenger Details", JOptionPane.PLAIN_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> {
            String cnic = JOptionPane.showInputDialog(this, "Enter CNIC to Cancel Booking:");
            if (cnic != null && !cnic.trim().isEmpty()) {
                if (system.deletePassengerByCnic(cnic.trim())) {
                    JOptionPane.showMessageDialog(this, "Booking deleted successfully.");
                    refreshMainTable();
                } else {
                    showError("CNIC not found in active bookings.");
                }
            }
        });

        btnHistory.addActionListener(e -> showBeautifulCancellationHistory());
        btnExit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }


    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setGridColor(new Color(240, 240, 240));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));


        TableColumnModel columnModel = table.getColumnModel();


        if (columnModel.getColumnCount() >= 9) {
            columnModel.getColumn(0).setPreferredWidth(100); // Ticket #
            columnModel.getColumn(1).setPreferredWidth(150); // Name

            // Fix for CNIC: Make it wider and set a minimum width
            columnModel.getColumn(2).setPreferredWidth(160);
            columnModel.getColumn(2).setMinWidth(150);

            columnModel.getColumn(3).setPreferredWidth(50);
            columnModel.getColumn(4).setPreferredWidth(80);
            columnModel.getColumn(5).setPreferredWidth(120);
            columnModel.getColumn(6).setPreferredWidth(120);
        }


        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(Color.WHITE);
                label.setForeground(new Color(127, 140, 141));
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(230, 230, 230)));
                label.setHorizontalAlignment(JLabel.CENTER);
                return label;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 250, 250));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
    }

    private void showRealWorldBookingForm() {
        JDialog dialog = new JDialog(this, "New Ticket Booking", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(650, 650);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(25, 40, 25, 40));
        mainPanel.setBackground(Color.WHITE);

        JPanel passengerPanel = createSectionPanel("Passenger Details");
        JTextField nameField = addFormField(passengerPanel, "Full Name:", "Enter Name");
        JTextField ageField = addFormField(passengerPanel, "Age:", "e.g., 25");
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderBox.setBackground(Color.WHITE);
        addFormLabelComponent(passengerPanel, "Gender:", genderBox);
        JTextField cnicField = addFormField(passengerPanel, "CNIC (13 digits):", "***** - ******* - *");

        JPanel tripPanel = createSectionPanel("Trip Information");
        JTextField fromField = addFormField(tripPanel, "Departure Location:", "City Name");
        JTextField toField = addFormField(tripPanel, "Destination:", "City Name");
        JTextField dateField = addFormField(tripPanel, "Date (DD/MM/YYYY):", "DD/MM/YYYY");
        JTextField timeField = addFormField(tripPanel, "Time (HH:MM):", "HH:MM (24h)");

        mainPanel.add(passengerPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(tripPanel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new EmptyBorder(0, 40, 20, 40));

        RoundedButton confirmBtn = new RoundedButton("Confirm & Print", new Color(46, 204, 113), new Color(39, 174, 96));
        confirmBtn.setPreferredSize(new Dimension(200, 45));
        btnPanel.add(confirmBtn);

        confirmBtn.addActionListener(e -> {
            if (nameField.getText().isEmpty() || cnicField.getText().isEmpty() ||
                    dateField.getText().isEmpty() || timeField.getText().isEmpty()) {
                showError("Please fill all fields!");
                return;
            }
            if (!cnicField.getText().matches("^\\d{5}-\\d{7}-\\d{1}$")) {
                showError("Invalid CNIC Format!\nCorrect Format: 12345-1234567-1");
                return;
            }
            if (system.isCnicDuplicate(cnicField.getText().trim())) {
                showError("This CNIC is already in the system!");
                return;
            }
            if (!isValidDate(dateField.getText())) {
                showError("Invalid Date!\n- Format: DD/MM/YYYY\n- Check calendar days.\n- Booking allowed: Current + Next Month.");
                return;
            }
            if (!isValidTime(timeField.getText())) {
                showError("Invalid Time!\n- Format: HH:MM (24h)\n- Valid range: 00:00 to 23:59");
                return;
            }
            int age = 0;
            try {
                age = Integer.parseInt(ageField.getText());
            } catch (NumberFormatException ex) {
                showError("Age must be a valid number.");
                return;
            }

            Passenger p = system.addPassenger(
                    nameField.getText(), age, (String) genderBox.getSelectedItem(),
                    fromField.getText(), toField.getText(), cnicField.getText().trim(),
                    dateField.getText(), timeField.getText()
            );
            dialog.dispose();
            JOptionPane.showMessageDialog(this, p.getTicketDetails(), "Booking Successful!", JOptionPane.INFORMATION_MESSAGE);
            refreshMainTable();
        });

        dialog.add(new JScrollPane(mainPanel), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showBeautifulCancellationHistory() {
        JDialog historyDialog = new JDialog(this, "Cancellation History Log", true);
        historyDialog.setSize(900, 550);
        historyDialog.setLocationRelativeTo(this);

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBackground(Color.WHITE);
        historyPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel header = new JLabel("Cancelled Tickets History");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(new Color(192, 57, 43));
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        historyPanel.add(header, BorderLayout.NORTH);

        String[] historyCols = {"Ticket #", "Name", "CNIC", "Route", "Processed Time"};
        DefaultTableModel historyModel = new DefaultTableModel(historyCols, 0);
        for (Passenger p : system.getCancelledPassengers()) {
            historyModel.addRow(p.toCancelledRowData());
        }

        JTable historyTable = new JTable(historyModel);
        styleTable(historyTable);

        if (system.getCancelledPassengers().isEmpty()) {
            historyPanel.add(new JLabel("No cancelled records found.", JLabel.CENTER), BorderLayout.CENTER);
        } else {
            JScrollPane sp = new JScrollPane(historyTable);
            sp.getViewport().setBackground(Color.WHITE);
            sp.setBorder(BorderFactory.createEmptyBorder());
            historyPanel.add(sp, BorderLayout.CENTER);
        }

        historyDialog.add(historyPanel);
        historyDialog.setVisible(true);
    }

    private void refreshMainTable() {
        tableModel.setRowCount(0);
        for (Passenger p : system.getPassengers()) {
            tableModel.addRow(p.toRowData());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private boolean isValidDate(String dateStr) {
        if (!dateStr.matches("^\\d{2}/\\d{2}/\\d{4}$")) return false;
        String[] parts = dateStr.split("/");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);

        if (month < 1 || month > 12) return false;
        try {
            YearMonth yearMonth = YearMonth.of(year, month);
            if (day < 1 || day > yearMonth.lengthOfMonth()) return false;

            LocalDate inputDate = LocalDate.of(year, month, day);
            LocalDate today = LocalDate.now();
            LocalDate maxDate = today.plusMonths(1).withDayOfMonth(today.plusMonths(1).lengthOfMonth());

            if (inputDate.isBefore(today)) return false;
            if (inputDate.isAfter(maxDate)) return false;
        } catch (Exception e) { return false; }
        return true;
    }

    private boolean isValidTime(String timeStr) {
        if (!timeStr.matches("^\\d{2}:\\d{2}$")) return false;
        String[] parts = timeStr.split(":");
        int hh = Integer.parseInt(parts[0]);
        int mm = Integer.parseInt(parts[1]);
        return (hh >= 0 && hh <= 23) && (mm >= 0 && mm <= 59);
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 20, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), title,
                        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                        new Font("Segoe UI", Font.BOLD, 16), new Color(44, 62, 80)),
                new EmptyBorder(20, 20, 20, 20)
        ));
        return panel;
    }


    private JTextField addFormField(JPanel panel, String labelText, String placeholder) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(100, 100, 100));


        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200)),
                new EmptyBorder(5, 10, 5, 10)
        ));

        new TextPrompt(placeholder, field);
        panel.add(label);
        panel.add(field);
        return field;
    }

    private void addFormLabelComponent(JPanel panel, String labelText, JComponent comp) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(100, 100, 100));
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(label);
        panel.add(comp);
    }


    class GradientPanel extends JPanel {
        private Color start;
        private Color end;
        public GradientPanel(Color start, Color end) { this.start = start; this.end = end; }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, start, getWidth(), 0, end);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    class RoundedButton extends JButton {
        private Color normalColor;
        private Color hoverColor;
        private boolean hovering = false;

        public RoundedButton(String text, Color normal, Color hover) {
            super(text);
            this.normalColor = normal;
            this.hoverColor = hover;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(180, 50));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovering = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovering = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovering ? hoverColor : normalColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 30, 30));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 4;
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    class TextPrompt extends JLabel implements FocusListener, DocumentListener {
        private JTextField component;
        public TextPrompt(String text, JTextField component) {
            this.component = component;
            setDocument(component.getDocument());
            setText(text);
            setFont(component.getFont());
            setForeground(Color.GRAY);
            component.addFocusListener(this);
            component.setLayout(new BorderLayout());
            component.add(this);
            checkForPrompt();
        }
        public void checkForPrompt() {
            if (component.getText().length() > 0) setVisible(false);
            else setVisible(true);
        }
        public void focusGained(FocusEvent e) { checkForPrompt(); }
        public void focusLost(FocusEvent e) { checkForPrompt(); }
        public void setDocument(javax.swing.text.Document document) { document.addDocumentListener(this); }
        public void insertUpdate(DocumentEvent e) { checkForPrompt(); }
        public void removeUpdate(DocumentEvent e) { checkForPrompt(); }
        public void changedUpdate(DocumentEvent e) { checkForPrompt(); }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        new TrainBookingGUI();
    }
}