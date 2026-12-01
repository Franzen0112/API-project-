package com.bantayalert;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;

/**
 * Bantay Alert Mati City - Community Safety and Incident Reporting System
 * Single-file Swing application featuring:
 *  - Resident registration
 *  - Incident logging
 *  - Dashboard table views
 *  - Lightweight SQLite persistence
 */
public class BantayAlertApp extends JFrame {

    private static final String DB_URL = "jdbc:sqlite:bantay_alert.db";

    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField contactField = new JTextField();
    private final JComboBox<String> barangayCombo = new JComboBox<>(new String[]{
            "Barangay Central", "Barangay Dawan", "Barangay Mamali", "Barangay Badas", "Barangay Matiao"
    });
    private final JTextField passwordField = new JTextField();
    private final JTextField confirmPasswordField = new JTextField();

    private final JComboBox<UserOption> reporterCombo = new JComboBox<>();
    private final JComboBox<String> incidentTypeCombo = new JComboBox<>(new String[]{
            "Fire", "Medical", "Crime", "Natural Disaster", "Rescue", "Other"
    });
    private final JComboBox<String> urgencyCombo = new JComboBox<>(new String[]{
            "Low", "Medium", "High", "Critical"
    });
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{
            "Pending", "Responding", "Resolved", "Escalated"
    });
    private final JTextField locationField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(4, 20);

    private final DefaultTableModel usersTableModel = new DefaultTableModel(
            new Object[]{"Name", "Email", "Contact", "Barangay", "Registered"}, 0
    );
    private final DefaultTableModel incidentTableModel = new DefaultTableModel(
            new Object[]{"Reporter", "Type", "Location", "Urgency", "Status", "Created"}, 0
    );

    public BantayAlertApp() {
        super("Bantay Alert Mati City");
        initializeDb();
        initLookAndFeel();
        initLayout();
        refreshData();
    }

    private void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void initLayout() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1100, 700));

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formsPanel = new JPanel(new GridBagLayout());
        formsPanel.setBorder(BorderFactory.createTitledBorder("Resident & Incident Management"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JPanel registrationPanel = buildRegistrationPanel();
        JPanel incidentPanel = buildIncidentPanel();

        gbc.gridx = 0;
        gbc.gridy = 0;
        formsPanel.add(registrationPanel, gbc);
        gbc.gridx = 1;
        formsPanel.add(incidentPanel, gbc);

        JPanel tablesPanel = new JPanel(new GridBagLayout());
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 1;
        tablesPanel.add(buildTablePanel("Registered Residents", usersTableModel), gbc);
        gbc.gridy = 1;
        tablesPanel.add(buildTablePanel("Incident Logs", incidentTableModel), gbc);

        mainPanel.add(formsPanel, BorderLayout.NORTH);
        mainPanel.add(tablesPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Resident Registration"));
        GridBagConstraints gbc = baseConstraints();

        addLabeledField(panel, gbc, 0, "First Name", firstNameField);
        addLabeledField(panel, gbc, 1, "Last Name", lastNameField);
        addLabeledField(panel, gbc, 2, "Email", emailField);
        addLabeledField(panel, gbc, 3, "Contact No.", contactField);
        addLabeledField(panel, gbc, 4, "Barangay", barangayCombo);
        addLabeledField(panel, gbc, 5, "Password", passwordField);
        addLabeledField(panel, gbc, 6, "Confirm Password", confirmPasswordField);

        JButton registerBtn = new JButton("Register Resident");
        registerBtn.addActionListener(e -> handleRegistration());
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        panel.add(registerBtn, gbc);

        return panel;
    }

    private JPanel buildIncidentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Incident Reporting"));
        GridBagConstraints gbc = baseConstraints();

        addLabeledField(panel, gbc, 0, "Reporter", reporterCombo);
        addLabeledField(panel, gbc, 1, "Incident Type", incidentTypeCombo);
        addLabeledField(panel, gbc, 2, "Location / Purok", locationField);
        addLabeledField(panel, gbc, 3, "Urgency", urgencyCombo);
        addLabeledField(panel, gbc, 4, "Status", statusCombo);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        JLabel descLabel = new JLabel("Description / Notes");
        panel.add(descLabel, gbc);

        gbc.gridy = 6;
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        panel.add(scrollPane, gbc);

        JButton logBtn = new JButton("Log Incident");
        logBtn.addActionListener(e -> handleIncidentLog());
        gbc.gridy = 7;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(logBtn, gbc);

        return panel;
    }

    private JPanel buildTablePanel(String title, DefaultTableModel model) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private GridBagConstraints baseConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        return gbc;
    }

    private void addLabeledField(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void handleRegistration() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String contact = contactField.getText().trim();
        String barangay = (String) barangayCombo.getSelectedItem();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            toast("Please fill in all required fields.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            toast("Passwords do not match.");
            return;
        }
        if (!email.contains("@")) {
            toast("Provide a valid email address.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(DB_URL)) {
            PreparedStatement checkStmt = connection.prepareStatement("SELECT 1 FROM users WHERE email = ?");
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                toast("That email is already registered.");
                return;
            }

            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO users (first_name, last_name, email, contact_number, barangay, password_hash) " +
                            "VALUES (?, ?, ?, ?, ?, ?)");
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, contact);
            stmt.setString(5, barangay);
            stmt.setString(6, hashPassword(password));
            stmt.executeUpdate();
            toast("Resident registered successfully.");
            clearRegistrationForm();
            refreshData();
        } catch (SQLException ex) {
            toast("Database error: " + ex.getMessage());
        }
    }

    private void handleIncidentLog() {
        UserOption reporter = (UserOption) reporterCombo.getSelectedItem();
        if (reporter == null) {
            toast("Please register a reporter first.");
            return;
        }

        String incidentType = (String) incidentTypeCombo.getSelectedItem();
        String urgency = (String) urgencyCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();
        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (location.isEmpty()) {
            toast("Location is required.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(DB_URL)) {
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO incidents (reporter_id, incident_type, location, description, urgency, status) " +
                            "VALUES (?, ?, ?, ?, ?, ?)");
            stmt.setInt(1, reporter.id());
            stmt.setString(2, incidentType);
            stmt.setString(3, location);
            stmt.setString(4, description);
            stmt.setString(5, urgency);
            stmt.setString(6, status);
            stmt.executeUpdate();

            toast("Incident logged.");
            clearIncidentForm();
            refreshData();
        } catch (SQLException ex) {
            toast("Database error: " + ex.getMessage());
        }
    }

    private void refreshData() {
        loadUsers();
        loadIncidents();
    }

    private void loadUsers() {
        usersTableModel.setRowCount(0);
        reporterCombo.removeAllItems();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        try (Connection connection = DriverManager.getConnection(DB_URL);
             Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(
                    "SELECT id, first_name, last_name, email, contact_number, barangay, created_at " +
                            "FROM users ORDER BY created_at DESC");
            while (rs.next()) {
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                usersTableModel.addRow(new Object[]{
                        name,
                        rs.getString("email"),
                        rs.getString("contact_number"),
                        rs.getString("barangay"),
                        rs.getString("created_at")
                });
                reporterCombo.addItem(new UserOption(rs.getInt("id"), name));
            }
        } catch (SQLException ex) {
            toast("Failed to load users: " + ex.getMessage());
        }
    }

    private void loadIncidents() {
        incidentTableModel.setRowCount(0);
        try (Connection connection = DriverManager.getConnection(DB_URL);
             Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(
                    "SELECT incidents.*, users.first_name || ' ' || users.last_name AS reporter " +
                            "FROM incidents JOIN users ON users.id = incidents.reporter_id " +
                            "ORDER BY incidents.created_at DESC");
            while (rs.next()) {
                incidentTableModel.addRow(new Object[]{
                        rs.getString("reporter"),
                        rs.getString("incident_type"),
                        rs.getString("location"),
                        rs.getString("urgency"),
                        rs.getString("status"),
                        rs.getString("created_at")
                });
            }
        } catch (SQLException ex) {
            toast("Failed to load incidents: " + ex.getMessage());
        }
    }

    private void initializeDb() {
        try (Connection connection = DriverManager.getConnection(DB_URL);
             Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        first_name TEXT NOT NULL,
                        last_name TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        contact_number TEXT,
                        barangay TEXT,
                        password_hash TEXT NOT NULL,
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    );
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS incidents (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        reporter_id INTEGER NOT NULL,
                        incident_type TEXT NOT NULL,
                        location TEXT NOT NULL,
                        description TEXT,
                        urgency TEXT NOT NULL,
                        status TEXT NOT NULL,
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (reporter_id) REFERENCES users(id)
                    );
                    """);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Unable to initialize database: " + ex.getMessage());
            System.exit(1);
        }
    }

    private void clearRegistrationForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        contactField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        barangayCombo.setSelectedIndex(0);
    }

    private void clearIncidentForm() {
        if (reporterCombo.getItemCount() > 0) {
            reporterCombo.setSelectedIndex(0);
        }
        incidentTypeCombo.setSelectedIndex(0);
        urgencyCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        locationField.setText("");
        descriptionArea.setText("");
    }

    private void toast(String message) {
        JOptionPane.showMessageDialog(this, message, "Bantay Alert", JOptionPane.INFORMATION_MESSAGE);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private record UserOption(int id, String displayName) {
        @Override
        public String toString() {
            return displayName;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BantayAlertApp::new);
    }
}

