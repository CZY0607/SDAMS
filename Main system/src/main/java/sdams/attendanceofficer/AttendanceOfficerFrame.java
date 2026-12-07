package sdams.attendanceofficer;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sdams.login.AuthenticationService;
import sdams.login.LoginFrame;
import sdams.student.User;
import sdams.instructor.TrainingClass;
import sdams.student.Student;

public class AttendanceOfficerFrame extends JFrame implements ActionListener {

    private AuthenticationService auth;
    private AttendanceService service;

    private JButton btnLogout = new JButton("Logout");

    // Record Attendance tab
    private JComboBox<String> cboClass = new JComboBox<>();
    private JButton btnLoadStudents = new JButton("Load Students");
    private DefaultTableModel studentModel = new DefaultTableModel(
            new String[]{"Student ID", "Name", "Attendance"}, 0);
    private JTable tblStudents = new JTable(studentModel);
    private JRadioButton radPresent = new JRadioButton("Present", true);
    private JRadioButton radAbsent = new JRadioButton("Absent");
    private JRadioButton radLate = new JRadioButton("Late");
    private JButton btnRecord = new JButton("Record Attendance");

    // Attendance Records tab
    private JTextField txtStudentID = new JTextField(6);
    private JTextField txtClassID = new JTextField(6);
    private JTextField txtInstructorID = new JTextField(6);
    private JTextField txtDiscipline = new JTextField(8);
    private JTextField txtDate = new JTextField(8);
    private JButton btnSearch = new JButton("Search");
    private JButton btnShowAll = new JButton("Show All");
    private DefaultTableModel recordModel = new DefaultTableModel(
            new String[]{"Attendance ID", "Student ID", "Name", "Class ID", "Discipline", "Instructor", "Date", "Status"}, 0);
    private JTable tblRecords = new JTable(recordModel);
    private JComboBox<AttendanceStatus> cboNewStatus = new JComboBox<>(AttendanceStatus.values());
    private JButton btnUpdate = new JButton("Update Status");
    private JLabel lblTotals = new JLabel(" ");

    // Summary tab
    private JRadioButton radByStudent = new JRadioButton("By Student", true);
    private JRadioButton radByClass = new JRadioButton("By Class");
    private JTextField txtSummaryID = new JTextField(8);
    private JButton btnGenerate = new JButton("Generate Summary");
    private JTextArea txtReport = new JTextArea();

    public AttendanceOfficerFrame(User user, AuthenticationService auth) {
        this.auth = auth;
        service = new AttendanceService(auth.getUserService());

        setTitle("SDAMS - Attendance Officer");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("  Welcome, " + user.getName() + " (" + user.getID() + ")"), BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Record Attendance", createRecordPanel());
        tabs.addTab("Attendance Records", createRecordsPanel());
        tabs.addTab("Summary", createSummaryPanel());

        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        btnLogout.addActionListener(this);
        btnLoadStudents.addActionListener(this);
        btnRecord.addActionListener(this);
        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnGenerate.addActionListener(this);

        // tables are only for viewing, so stop the user typing into the cells
        tblStudents.setDefaultEditor(Object.class, null);
        tblRecords.setDefaultEditor(Object.class, null);

        loadClasses();
        showRecords(service.viewAllAttendance());
    }

    private JPanel createRecordPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Class:"));
        top.add(cboClass);
        top.add(btnLoadStudents);

        ButtonGroup group = new ButtonGroup();
        group.add(radPresent);
        group.add(radAbsent);
        group.add(radLate);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Select a student, then choose:"));
        bottom.add(radPresent);
        bottom.add(radAbsent);
        bottom.add(radLate);
        bottom.add(btnRecord);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblStudents), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRecordsPanel() {
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Student ID"));
        filters.add(txtStudentID);
        filters.add(new JLabel("Class ID"));
        filters.add(txtClassID);
        filters.add(new JLabel("Instructor ID"));
        filters.add(txtInstructorID);
        filters.add(new JLabel("Discipline"));
        filters.add(txtDiscipline);
        filters.add(new JLabel("Date (yyyy-mm-dd)"));
        filters.add(txtDate);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(btnSearch);
        buttons.add(btnShowAll);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(filters);
        top.add(buttons);

        JPanel update = new JPanel(new FlowLayout(FlowLayout.LEFT));
        update.add(new JLabel("Change selected record to:"));
        update.add(cboNewStatus);
        update.add(btnUpdate);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(lblTotals);
        bottom.add(update);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblRecords), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSummaryPanel() {
        ButtonGroup group = new ButtonGroup();
        group.add(radByStudent);
        group.add(radByClass);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(radByStudent);
        top.add(radByClass);
        top.add(new JLabel("ID:"));
        top.add(txtSummaryID);
        top.add(btnGenerate);

        txtReport.setEditable(false);
        txtReport.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtReport), BorderLayout.CENTER);
        return panel;
    }

    // fill the class drop-down, e.g. "C001 - Karate - 2026-12-01"
    private void loadClasses() {
        cboClass.removeAllItems();
        for (TrainingClass c : service.getClasses()) {
            if (!c.getStatus().equals("CANCELLED")) {
                cboClass.addItem(c.getClassID() + " - " + c.getDiscipline() + " - " + c.getSchedule().toLocalDate());
            }
        }
    }

    private String getSelectedClassID() {
        String selected = (String) cboClass.getSelectedItem();
        if (selected == null) {
            return null;
        }
        return selected.substring(0, 4);    // class IDs are always 4 characters, e.g. C001
    }

    private void loadStudents() throws IOException {
        studentModel.setRowCount(0);
        String classID = getSelectedClassID();
        if (classID == null) {
            JOptionPane.showMessageDialog(this, "There are no classes.");
            return;
        }
        ArrayList<Student> students = service.viewRegisteredStudents(classID);
        for (Student s : students) {
            Attendance a = service.findAttendance(s.getID(), classID);
            String status = "Not recorded";
            if (a != null) {
                status = a.getStatus().toString();
            }
            studentModel.addRow(new Object[]{s.getID(), s.getName(), status});
        }
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students registered for " + classID + ".");
        }
    }

    private void recordAttendance() throws IOException {
        int row = tblStudents.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }
        String studentID = (String) studentModel.getValueAt(row, 0);
        String classID = getSelectedClassID();

        AttendanceStatus status = AttendanceStatus.PRESENT;
        if (radAbsent.isSelected()) {
            status = AttendanceStatus.ABSENT;
        } else if (radLate.isSelected()) {
            status = AttendanceStatus.LATE;
        }

        // if attendance was already taken for this student, change it instead of adding a second one
        Attendance existing = service.findAttendance(studentID, classID);
        if (existing == null) {
            service.addAttendance(studentID, classID, status);
        } else {
            service.updateAttendance(existing.getAttendanceID(), status);
        }
        studentModel.setValueAt(status.toString(), row, 2);
        showRecords(service.viewAllAttendance());
        JOptionPane.showMessageDialog(this, studentID + " marked " + status + ".");
    }

    private void showRecords(ArrayList<Attendance> list) {
        recordModel.setRowCount(0);
        for (Attendance a : list) {
            TrainingClass c = service.findClass(a.getClassID());
            recordModel.addRow(new Object[]{a.getAttendanceID(), a.getStudentID(),
                service.getStudentName(a.getStudentID()), a.getClassID(), c.getDiscipline(),
                c.getInstructorID(), a.getDate(), a.getStatus()});
        }
        lblTotals.setText("  Records: " + list.size()
                + "    Attended: " + service.countStatus(list, AttendanceStatus.PRESENT)
                + "    Late: " + service.countStatus(list, AttendanceStatus.LATE)
                + "    Absent: " + service.countStatus(list, AttendanceStatus.ABSENT));
    }

    private void searchRecords() {
        ArrayList<Attendance> result = service.filterAttendance(txtStudentID.getText().trim(),
                txtClassID.getText().trim(), txtInstructorID.getText().trim(),
                txtDiscipline.getText().trim(), txtDate.getText().trim());
        showRecords(result);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No records match your search.");
        }
    }

    private void updateRecord() throws IOException {
        int row = tblRecords.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record first.");
            return;
        }
        String attendanceID = (String) recordModel.getValueAt(row, 0);
        AttendanceStatus newStatus = (AttendanceStatus) cboNewStatus.getSelectedItem();
        service.updateAttendance(attendanceID, newStatus);
        recordModel.setValueAt(newStatus, row, 7);
        JOptionPane.showMessageDialog(this, attendanceID + " updated to " + newStatus + ".");
    }

    private void generateSummary() {
        String id = txtSummaryID.getText().trim().toUpperCase();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an ID.");
            return;
        }
        if (radByStudent.isSelected()) {
            txtReport.setText(service.generateAttendanceReport(id, ""));
        } else {
            txtReport.setText(service.generateAttendanceReport("", id));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnLoadStudents) {
                loadStudents();
            } else if (e.getSource() == btnRecord) {
                recordAttendance();
            } else if (e.getSource() == btnSearch) {
                searchRecords();
            } else if (e.getSource() == btnShowAll) {
                showRecords(service.viewAllAttendance());
            } else if (e.getSource() == btnUpdate) {
                updateRecord();
            } else if (e.getSource() == btnGenerate) {
                generateSummary();
            } else if (e.getSource() == btnLogout) {
                // log out, then show the login screen again
                auth.logout();
                new LoginFrame(auth).setVisible(true);
                dispose();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "File error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
