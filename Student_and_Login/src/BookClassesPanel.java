import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class BookClassesPanel extends JPanel {

    private static final Color HEADER_BG = new Color(13, 48, 96);
    private static final Color PRIMARY_BTN = new Color(11, 94, 181);
    private static final Color CONTENT_BG = new Color(244, 246, 250);
    private static final Color NAV_BG = new Color(222, 229, 239);
    private static final Color TABLE_HEADER_BG = new Color(228, 236, 247);
    private static final Color WHITE_BG = new Color(255, 255, 255);
    private static final Color ACTIVE_STATUS_BG = new Color(217, 245, 229);
    private static final Color ACTIVE_STATUS_TEXT = new Color(8, 125, 50);
    private static final Color DISABLED_BTN = new Color(232, 236, 243);
    private static final Color MAIN_TEXT = new Color(16, 24, 40);

    private Student student;
    private ClassRegistrationService service;
    private List<ClassInfo> classes;
    private StudentDashboard studentDashboard;

    private JTextField searchField;
    private JTable table;
    private ReadOnlyTableModel tableModel;

    private JButton bookButton;
    private JButton rescheduleButton;
    private JButton cancelButton;

    public BookClassesPanel(Student student, ClassRegistrationService service, List<ClassInfo> classes, StudentDashboard studentDashboard) {
        this.student = student;
        this.service = service;
        this.classes = this.classes;
        this.studentDashboard = studentDashboard;

        setLayout(new BorderLayout(10, 15));
        setBackground(CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Class ID:");
        searchField = new JTextField(16);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        searchButton.setBackground(PRIMARY_BTN);
        searchButton.setForeground(Color.BLACK);

        styleButton(searchButton, PRIMARY_BTN, Color.WHITE);
        styleButton(clearButton, DISABLED_BTN, MAIN_TEXT);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"Registration ID", "Class ID", "Booking Date", "Status"};

        tableModel = new ReadOnlyTableModel(columns);

        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setBackground(WHITE_BG);
        table.setForeground(MAIN_TEXT);
        table.setSelectionBackground(new Color(214, 228, 247));
        table.setSelectionForeground(MAIN_TEXT);
        table.setGridColor(new Color(220, 224, 230));
        table.getTableHeader().setBackground(TABLE_HEADER_BG);
        table.getTableHeader().setForeground(MAIN_TEXT);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(CONTENT_BG);

        bookButton = new JButton("Book");
        rescheduleButton = new JButton("Reschedule");
        cancelButton = new JButton("Cancel");

        styleButton(bookButton, PRIMARY_BTN, Color.WHITE);
        styleButton(rescheduleButton, DISABLED_BTN, MAIN_TEXT);
        styleButton(cancelButton, DISABLED_BTN, MAIN_TEXT);

        buttonPanel.add(bookButton);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> {
            searchField.setText("");
            showRegistrations();
        });

        bookButton.addActionListener(e -> bookClass());
        rescheduleButton.addActionListener(e -> rescheduleBooking());
        cancelButton.addActionListener(e -> cancelBooking());



        bookButton.setBackground(new Color(11, 94, 181));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFont(new Font("Arial", Font.BOLD, 14));
        bookButton.setFocusPainted(false);
        bookButton.setOpaque(true);
        bookButton.setContentAreaFilled(true);
        bookButton.setBorderPainted(false);

        rescheduleButton.setBackground(new Color(232, 236, 243));
        rescheduleButton.setForeground(new Color(16, 24, 40));
        rescheduleButton.setFont(new Font("Arial", Font.BOLD, 14));
        rescheduleButton.setFocusPainted(false);
        rescheduleButton.setOpaque(true);
        rescheduleButton.setContentAreaFilled(true);


        cancelButton.setBackground(new Color(232, 236, 243));
        cancelButton.setForeground(new Color(16, 24, 40));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setFocusPainted(false);
        cancelButton.setOpaque(true);
        cancelButton.setContentAreaFilled(true);

        bookButton.setEnabled(true);
        rescheduleButton.setEnabled(false);
        cancelButton.setEnabled(false);



        buttonPanel.add(bookButton);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
        cancelButton.setEnabled(false);
        rescheduleButton.setEnabled(false);

        table.setBackground(WHITE_BG);
        table.setForeground(MAIN_TEXT);
        table.setSelectionBackground(new Color(214, 228, 247));
        table.setSelectionForeground(MAIN_TEXT);
        table.setGridColor(new Color(220, 224, 230));
        table.setRowHeight(30);
        table.getTableHeader().setBackground(TABLE_HEADER_BG);
        table.getTableHeader().setForeground(MAIN_TEXT);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        searchLabel.setForeground(MAIN_TEXT);

        searchField.setForeground(MAIN_TEXT);
        searchField.setBackground(Color.WHITE);

    }


    private String selectedValue(int columnIndex) {
        int row = table.getSelectedRow();

        if (row == -1) {
            return null;

        }

        return table.getValueAt(row, columnIndex).toString();
    }


    private String chooseClass(String title, String excludedClass) {
        List<String> choices = new ArrayList<>();

        for (ClassInfo info : classes) {
            if (!info.getClassID().equals(excludedClass)) {
                choices.add(info.getClassID());
            }
        }

        if (choices.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No classes are available", "Warning", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Object selectedClass = JOptionPane.showInputDialog(this, "Select a class", title, JOptionPane.QUESTION_MESSAGE, null, choices.toArray(), choices.get(0));
        if (selectedClass == null) {
            return null;
        }

        return selectedClass.toString();

    }


    private void bookClass() {
        String classID = chooseClass("Book Class", null);

        if (classID == null) {
            return;
        }

        try {
            service.bookClass(student.getID(), classID);

            searchField.setText("");
            studentDashboard.refreshAll();

            JOptionPane.showMessageDialog(this, "Class " + classID + " booked successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
        catch (IllegalArgumentException | IllegalStateException | RegistrationException e) {
            showWarning(e.getMessage());
        }

        catch (IOException e) {
            showFileError(e.getMessage());
        }

    }

    private void rescheduleBooking() {
        String registrationID = selectedValue(0);

        if (registrationID == null || !"Booked".equals(selectedValue(3))) {
            showWarning("Please select a booked registration.");
            return;
        }

        String oldClass = selectedValue(1);
        String newClass = chooseClass("Reschedule Class", oldClass);

        if (newClass == null) {
            return;
        }

        try {
            service.rescheduleClass(registrationID, student.getID(), newClass);
            searchField.setText("");
            studentDashboard.refreshAll();
            JOptionPane.showMessageDialog(this, "Class rescheduled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        }
        catch (IllegalArgumentException | IllegalStateException | RegistrationException e) {
            showWarning(e.getMessage());
        }

        catch (IOException e) {
            showFileError(e.getMessage());
        }
    }


    private void cancelBooking() {
        String registrationID = selectedValue(0);

        if (registrationID == null || !"Booked".equals(selectedValue(3))) {
            showWarning("Please select a booked registration.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel " + registrationID + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.cancelBooking(registrationID, student.getID());

            studentDashboard.refreshAll();

            JOptionPane.showMessageDialog(this, "Registration cancelled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
        catch (IllegalArgumentException | IllegalStateException | RegistrationException e) {
            showWarning(e.getMessage());
        }
        catch (IOException e) {
            showFileError(e.getMessage());
        }
    }

    private void showRegistrations() {
        try {
            loadRegistrations(searchField.getText().trim());
        }
        catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        }
        catch (IOException e) {
            showFileError(e.getMessage());
        }
    }

    public void reloadTable() throws IOException {
        loadRegistrations(null);
    }

    private void loadRegistrations(String classID) throws IOException {

        List<ClassRegistration> registrations = service.searchRegistration(classID, student.getID());
        tableModel.setRowCount(0);

        for (ClassRegistration registration : registrations) {
            tableModel.addRow(new Object[]{
                    registration.getRegistrationID(),
                    registration.getClassID(),
                    registration.getBookingDate(),
                    registration.getStatus()
            });
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Action is Not Allowed", JOptionPane.WARNING_MESSAGE);
    }

    private void showFileError(String message) {
        JOptionPane.showMessageDialog(this, message, "File Error", JOptionPane.ERROR_MESSAGE);
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
    }



}
