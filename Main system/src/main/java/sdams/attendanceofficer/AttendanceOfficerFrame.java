package sdams.attendanceofficer;

import sdams.general.AuthenticationService;
import sdams.general.Main;
import sdams.general.Roles;
import sdams.general.User;
import sdams.instructor.TrainingClass;
import sdams.student.Student;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Class diagram: AttendanceOfficerFrame - the Attendance Officer's main window.
 * Tabs (each shown only if AuthenticationService.hasAccess() allows it):
 *   Record attendance  - pick a class, see its registered students, mark Present / Absent / Late
 *   Attendance records - view, search, filter (student, class, instructor, discipline, date) and update
 *   Summary            - totals per student or per class, and a printable attendance report
 */
public class AttendanceOfficerFrame extends JFrame {
    private static final Color ERROR_RED = new Color(168, 50, 45);
    private static final Color OK_BLUE = new Color(31, 78, 95);
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Main app;
    private final User officer;
    private final AttendanceService service;
    private final JLabel statusLabel = new JLabel(" ");

    public AttendanceOfficerFrame(Main app, User officer) {
        super("SDAMS - Attendance Officer");
        if (officer == null || !Roles.ATTENDANCE_OFFICER.equals(officer.getRole())) {
            throw new IllegalArgumentException("AttendanceOfficerFrame needs a logged-in Attendance Officer");
        }
        this.app = app;
        this.officer = officer;
        this.service = new AttendanceService(app.getUserService());
        buildScreen();
    }

    private void buildScreen() {
        AuthenticationService auth = app.getAuthenticationService();

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel title = new JLabel("SDAMS  Attendance Officer");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(new JLabel(officer.getName() + " (" + officer.getID() + ")"));
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Log out now?", "Log out", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                app.logout(this);
            }
        });
        right.add(logout);
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        List<Runnable> reloaders = new ArrayList<>();
        if (auth.hasAccess(officer, "RECORD_ATTENDANCE")) {
            RecordPanel p = new RecordPanel();
            tabs.addTab("Record attendance", p);
            reloaders.add(p::reloadClasses);
        }
        if (auth.hasAccess(officer, "MANAGE_ATTENDANCE")) {
            RecordsPanel p = new RecordsPanel();
            tabs.addTab("Attendance records", p);
            reloaders.add(p::reload);
        }
        if (auth.hasAccess(officer, "ATTENDANCE_SUMMARY")) {
            SummaryPanel p = new SummaryPanel();
            tabs.addTab("Summary", p);
            reloaders.add(p::reload);
        }
        // Refresh the tab being opened so it always shows the latest saved data.
        tabs.addChangeListener(e -> {
            say("", false);
            int i = tabs.getSelectedIndex();
            if (i >= 0 && i < reloaders.size()) {
                safely(reloaders.get(i));
            }
        });

        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 6, 12));
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(statusLabel, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
    }

    // ---- small shared helpers ---------------------------------------------------------------
    private void say(String message, boolean isError) {
        statusLabel.setText(message.isEmpty() ? " " : message);
        statusLabel.setForeground(isError ? ERROR_RED : OK_BLUE);
    }

    /** Runs an action and shows any validation / file error in the status bar instead of crashing. */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            say(ex.getMessage(), true);
        }
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private static String describe(TrainingClass c) {
        return c.getClassID() + "  " + c.getDiscipline() + "  |  " + c.getSchedule().format(WHEN)
                + "  |  " + c.getInstructorID() + "  [" + c.getStatus() + "]";
    }

    private static LocalDate parseDate(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(label + " must be a date like 2026-12-03.");
        }
    }

    private static String totalsText(int shown, int[] n) {
        return String.format("Records: %d   |   Attended (Present): %d   Late: %d   Absent: %d   |   Rate: %.1f%%",
                shown, n[0], n[1], n[2], AttendanceService.attendanceRate(n));
    }

    // =========================================================================================
    // Tab 1: record attendance for one class
    // =========================================================================================
    private class RecordPanel extends JPanel {
        private final JComboBox<TrainingClass> classBox = new JComboBox<>();
        private final JLabel classInfo = new JLabel(" ");
        private final DefaultTableModel model = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Saved record", "Status to save"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 && canRecord;
            }
        };
        private final JTable table = new JTable(model);
        private final JButton allPresent = new JButton("Mark all Present");
        private final JButton save = new JButton("Save attendance");
        private boolean canRecord;

        RecordPanel() {
            super(new BorderLayout(0, 8));
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            classBox.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean selected, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, selected, focus);
                    setText(value instanceof TrainingClass ? describe((TrainingClass) value) : "No classes scheduled");
                    return this;
                }
            });
            classBox.addActionListener(e -> safely(this::loadStudents));
            JButton refresh = new JButton("Refresh");
            refresh.addActionListener(e -> safely(this::reloadClasses));

            JPanel pick = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            pick.add(new JLabel("Class"));
            pick.add(classBox);
            pick.add(refresh);
            JPanel top = new JPanel(new BorderLayout(0, 6));
            top.add(pick, BorderLayout.NORTH);
            top.add(classInfo, BorderLayout.SOUTH);

            table.setRowHeight(26);
            table.getTableHeader().setReorderingAllowed(false);
            table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
            table.getColumnModel().getColumn(3).setCellEditor(
                    new DefaultCellEditor(new JComboBox<>(Attendance.STATUSES)));

            allPresent.addActionListener(e -> {
                for (int r = 0; r < model.getRowCount(); r++) {
                    model.setValueAt(Attendance.PRESENT, r, 3);
                }
            });
            save.addActionListener(e -> saveAll());
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            bottom.add(allPresent);
            bottom.add(save);
            bottom.add(new JLabel("Click a cell in \"Status to save\" to choose Present, Absent or Late."));

            add(top, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);
            safely(this::reloadClasses);
        }

        void reloadClasses() {
            Object selected = classBox.getSelectedItem();
            String keepID = selected instanceof TrainingClass ? ((TrainingClass) selected).getClassID() : null;
            classBox.removeAllItems();
            for (TrainingClass c : service.viewScheduledClasses()) {
                classBox.addItem(c);
                if (c.getClassID().equals(keepID)) {
                    classBox.setSelectedItem(c);
                }
            }
            loadStudents();
        }

        private void loadStudents() {
            if (table.isEditing()) {
                table.getCellEditor().cancelCellEditing();
            }
            model.setRowCount(0);
            TrainingClass c = (TrainingClass) classBox.getSelectedItem();
            if (c == null) {
                classInfo.setText("No scheduled classes yet.");
                setCanRecord(false);
                return;
            }
            boolean started = !c.getSchedule().isAfter(LocalDateTime.now());
            List<Student> students = service.viewRegisteredStudents(c.getClassID());
            int recorded = 0;
            for (Student s : students) {
                Attendance a = service.findAttendance(s.getID(), c.getClassID());
                if (a != null) recorded++;
                model.addRow(new Object[]{s.getID(), s.getName(),
                        a == null ? "Not recorded" : a.getAttendanceStatus() + " (" + a.getAttendanceID() + ")",
                        a == null ? Attendance.PRESENT : a.getAttendanceStatus()});
            }
            String info = String.format("Registered: %d / %d capacity   |   Recorded: %d   |   Duration: %d min",
                    students.size(), c.getCapacity(), recorded, c.getDurationMinutes());
            if (!started) {
                info += "   |   Class has not started yet - attendance can be recorded once it starts.";
            } else if (students.isEmpty()) {
                info += "   |   No students are registered for this class.";
            }
            classInfo.setText(info);
            setCanRecord(started && !students.isEmpty());
        }

        private void setCanRecord(boolean value) {
            canRecord = value;
            allPresent.setEnabled(value);
            save.setEnabled(value);
        }

        private void saveAll() {
            if (table.isEditing()) {
                table.getCellEditor().stopCellEditing();
            }
            TrainingClass c = (TrainingClass) classBox.getSelectedItem();
            if (c == null || model.getRowCount() == 0) {
                return;
            }
            int added = 0, updated = 0;
            List<String> errors = new ArrayList<>();
            for (int r = 0; r < model.getRowCount(); r++) {
                String sid = (String) model.getValueAt(r, 0);
                try {
                    if (service.recordAttendance(sid, c.getClassID(), (String) model.getValueAt(r, 3))) {
                        added++;
                    } else {
                        updated++;
                    }
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    errors.add(sid + ": " + ex.getMessage());
                }
            }
            safely(this::loadStudents);
            if (errors.isEmpty()) {
                say("Attendance saved for " + c.getClassID() + ": " + added + " new, " + updated + " updated.", false);
            } else {
                say(errors.size() + " record(s) not saved.", true);
                JOptionPane.showMessageDialog(this, String.join("\n", errors), "Some records were not saved",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // =========================================================================================
    // Tab 2: view, search, filter and update attendance records
    // =========================================================================================
    private class RecordsPanel extends JPanel {
        private final JTextField studentField = new JTextField(6);
        private final JTextField classField = new JTextField(6);
        private final JTextField instructorField = new JTextField(6);
        private final JComboBox<String> disciplineBox = new JComboBox<>();
        private final JTextField fromField = new JTextField(9);
        private final JTextField toField = new JTextField(9);
        private final JComboBox<String> newStatus = new JComboBox<>(Attendance.STATUSES);
        private final DefaultTableModel model = readOnlyModel(
                "Record ID", "Student ID", "Student name", "Class ID", "Discipline", "Instructor", "Date", "Status");
        private final JTable table = makeTable(model);
        private final JLabel totals = new JLabel(" ");

        RecordsPanel() {
            super(new BorderLayout(0, 8));
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            studentField.setToolTipText("e.g. S001");
            classField.setToolTipText("e.g. C001");
            instructorField.setToolTipText("e.g. I001");
            fromField.setToolTipText("yyyy-MM-dd");
            toField.setToolTipText("yyyy-MM-dd");

            JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            filters.add(new JLabel("Student"));
            filters.add(studentField);
            filters.add(new JLabel("Class"));
            filters.add(classField);
            filters.add(new JLabel("Instructor"));
            filters.add(instructorField);
            filters.add(new JLabel("Discipline"));
            filters.add(disciplineBox);
            JPanel dates = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            dates.add(new JLabel("From (yyyy-MM-dd)"));
            dates.add(fromField);
            dates.add(new JLabel("To"));
            dates.add(toField);
            JButton search = new JButton("Search");
            search.addActionListener(e -> safely(this::reload));
            JButton clear = new JButton("Clear filters");
            clear.addActionListener(e -> {
                for (JTextField f : new JTextField[]{studentField, classField, instructorField, fromField, toField}) {
                    f.setText("");
                }
                disciplineBox.setSelectedIndex(0);
                safely(this::reload);
            });
            dates.add(search);
            dates.add(clear);
            for (JTextField f : new JTextField[]{studentField, classField, instructorField, fromField, toField}) {
                f.addActionListener(e -> safely(this::reload));   // Enter key searches
            }

            JPanel top = new JPanel(new BorderLayout());
            top.add(filters, BorderLayout.NORTH);
            top.add(dates, BorderLayout.SOUTH);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            actions.add(new JLabel("Change selected record to"));
            actions.add(newStatus);
            JButton update = new JButton("Update");
            update.addActionListener(e -> updateSelected());
            actions.add(update);
            JPanel bottom = new JPanel(new BorderLayout(0, 4));
            bottom.add(totals, BorderLayout.NORTH);
            bottom.add(actions, BorderLayout.SOUTH);

            add(top, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);
            safely(this::reload);
        }

        void reload() {
            Map<String, TrainingClass> classes = service.classMap();
            refreshDisciplines(classes);
            String disc = disciplineBox.getSelectedIndex() <= 0 ? null : (String) disciplineBox.getSelectedItem();
            List<Attendance> rows = service.filterAttendance(studentField.getText(), classField.getText(),
                    instructorField.getText(), disc, parseDate(fromField, "From date"), parseDate(toField, "To date"));
            model.setRowCount(0);
            for (Attendance a : rows) {
                TrainingClass c = classes.get(a.getClassID());
                model.addRow(new Object[]{a.getAttendanceID(), a.getStudentID(), service.studentName(a.getStudentID()),
                        a.getClassID(), c == null ? "-" : c.getDiscipline(), c == null ? "-" : c.getInstructorID(),
                        a.getDate().toString(), a.getAttendanceStatus()});
            }
            totals.setText(totalsText(rows.size(), AttendanceService.countStatuses(rows)));
        }

        private void refreshDisciplines(Map<String, TrainingClass> classes) {
            Object keep = disciplineBox.getSelectedItem();
            TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (TrainingClass c : classes.values()) names.add(c.getDiscipline());
            disciplineBox.removeAllItems();
            disciplineBox.addItem("All");
            for (String n : names) disciplineBox.addItem(n);
            disciplineBox.setSelectedItem(keep != null && names.contains(keep.toString()) ? keep : "All");
        }

        private void updateSelected() {
            int view = table.getSelectedRow();
            if (view < 0) {
                say("Select a record first.", true);
                return;
            }
            int row = table.convertRowIndexToModel(view);
            String id = (String) model.getValueAt(row, 0);
            String status = (String) newStatus.getSelectedItem();
            if (status.equals(model.getValueAt(row, 7))) {
                say(id + " is already " + status + ".", true);
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Change " + id + " (" + model.getValueAt(row, 1) + ", "
                    + model.getValueAt(row, 3) + ") from " + model.getValueAt(row, 7) + " to " + status + "?",
                    "Update attendance", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
            safely(() -> {
                service.updateAttendance(id, status);
                reload();
                say(id + " updated to " + status + ".", false);
            });
        }
    }

    // =========================================================================================
    // Tab 3: summaries by student / class and the attendance report
    // =========================================================================================
    private class SummaryPanel extends JPanel {
        private final JRadioButton byStudent = new JRadioButton("By student", true);
        private final JRadioButton byClass = new JRadioButton("By class");
        private final JTextField idField = new JTextField(8);
        private final DefaultTableModel model = readOnlyModel(
                "ID", "Name / Discipline", "Attended (Present)", "Late", "Absent", "Total", "Rate %");
        private final JTable table = makeTable(model);
        private final JTextArea report = new JTextArea();
        private final JLabel totals = new JLabel(" ");

        SummaryPanel() {
            super(new BorderLayout(0, 8));
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            ButtonGroup group = new ButtonGroup();
            group.add(byStudent);
            group.add(byClass);
            byStudent.addActionListener(e -> safely(this::reload));
            byClass.addActionListener(e -> safely(this::reload));
            idField.setToolTipText("Optional: a student ID (S001) or class ID (C001) for a detailed report");
            idField.addActionListener(e -> safely(this::generate));
            JButton generate = new JButton("Generate report");
            generate.addActionListener(e -> safely(this::generate));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            top.add(byStudent);
            top.add(byClass);
            top.add(new JLabel("   ID"));
            top.add(idField);
            top.add(generate);
            top.add(new JLabel("(or click a row below)"));

            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    String id = (String) model.getValueAt(table.convertRowIndexToModel(table.getSelectedRow()), 0);
                    idField.setText(id);
                    safely(this::generate);
                }
            });

            report.setEditable(false);
            report.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JScrollPane tableScroll = new JScrollPane(table);
            JScrollPane reportScroll = new JScrollPane(report);
            tableScroll.setPreferredSize(new Dimension(100, 200));
            reportScroll.setPreferredSize(new Dimension(100, 240));
            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, reportScroll);
            split.setResizeWeight(0.45);

            add(top, BorderLayout.NORTH);
            add(split, BorderLayout.CENTER);
            add(totals, BorderLayout.SOUTH);
            safely(this::reload);
        }

        void reload() {
            List<Attendance> all = service.viewAllAttendance();
            Map<String, TrainingClass> classes = byClass.isSelected() ? service.classMap() : null;
            Map<String, int[]> groups = byStudent.isSelected()
                    ? AttendanceService.summariseByStudent(all) : AttendanceService.summariseByClass(all);
            model.setRowCount(0);
            for (Map.Entry<String, int[]> e : groups.entrySet()) {
                int[] n = e.getValue();
                String label;
                if (byStudent.isSelected()) {
                    label = service.studentName(e.getKey());
                } else {
                    TrainingClass c = classes.get(e.getKey());
                    label = c == null ? "-" : c.getDiscipline() + " (" + c.getSchedule().toLocalDate() + ")";
                }
                model.addRow(new Object[]{e.getKey(), label, n[0], n[1], n[2], n[0] + n[1] + n[2],
                        String.format("%.1f", AttendanceService.attendanceRate(n))});
            }
            totals.setText("Overall  -  " + totalsText(all.size(), AttendanceService.countStatuses(all)));
            report.setText("");
        }

        private void generate() {
            String id = idField.getText().trim().toUpperCase();
            String text = byStudent.isSelected()
                    ? service.generateAttendanceReport(id, null)
                    : service.generateAttendanceReport(null, id);
            report.setText(text);
            report.setCaretPosition(0);
            say("Report generated" + (id.isEmpty() ? " for all records." : " for " + id + "."), false);
        }
    }
}
