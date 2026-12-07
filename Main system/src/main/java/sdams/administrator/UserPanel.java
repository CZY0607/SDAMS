package sdams.administrator;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sdams.instructor.Instructor;
import sdams.student.Student;
import sdams.student.User;

public class UserPanel extends JPanel {

    private UserService service;
    private boolean studentMode;
    private JTextField txtSearch = new JTextField(15);
    private DefaultTableModel model;
    private JTable table;
    private ArrayList<User> shown = new ArrayList<User>();

    public UserPanel(UserService service, boolean studentMode) {
        this.service = service;
        this.studentMode = studentMode;
        setLayout(new BorderLayout());

        JPanel panelSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        panelSearch.add(new JLabel("Search:"));
        panelSearch.add(txtSearch);
        panelSearch.add(btnSearch);
        add(panelSearch, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Contact", "Role"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        panelButtons.add(btnAdd);
        panelButtons.add(btnEdit);
        panelButtons.add(btnDelete);
        add(panelButtons, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> refreshTable());
        btnAdd.addActionListener(e -> addUser());
        btnEdit.addActionListener(e -> editUser());
        btnDelete.addActionListener(e -> deleteUser());

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        shown.clear();
        ArrayList<User> found = service.searchUser(txtSearch.getText());
        for (int i = 0; i < found.size(); i++) {
            User u = found.get(i);
            String role = u.getRole();
            boolean isStudent = role.equals("Student");
            boolean isStaff = role.equals("Instructor") || role.equals("Facilities Officer")
                    || role.equals("Attendance Officer");
            if ((studentMode && isStudent) || (!studentMode && isStaff)) {
                shown.add(u);
                model.addRow(new Object[]{u.getID(), u.getName(), u.getContact(), role});
            }
        }
    }

    private void addUser() {
        String[] staffRoles = {"Instructor", "Facilities Officer", "Attendance Officer"};
        JComboBox<String> cboRole = new JComboBox<String>(staffRoles);
        JTextField txtName = new JTextField(15);
        JTextField txtContact = new JTextField(15);
        JPasswordField txtPassword = new JPasswordField(15);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        if (!studentMode) {
            form.add(new JLabel("Role:"));
            form.add(cboRole);
        }
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Contact:"));
        form.add(txtContact);
        form.add(new JLabel("Password:"));
        form.add(txtPassword);

        int choice = JOptionPane.showConfirmDialog(this, form, "Add", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String role = "Student";
            if (!studentMode) {
                role = (String) cboRole.getSelectedItem();
            }
            String id = service.generateNextId(role);
            User u = service.createUser(role, id, txtName.getText(), txtContact.getText(),
                    new String(txtPassword.getPassword()));
            service.addUser(u);
            JOptionPane.showMessageDialog(this, "Added. ID: " + id);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot save file!");
        }
    }

    private void editUser() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        User old = shown.get(row);
        JTextField txtName = new JTextField(old.getName(), 15);
        JTextField txtContact = new JTextField(old.getContact(), 15);
        JPasswordField txtPassword = new JPasswordField(15);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Contact:"));
        form.add(txtContact);
        form.add(new JLabel("New password (blank = keep):"));
        form.add(txtPassword);

        int choice = JOptionPane.showConfirmDialog(this, form, "Edit " + old.getID(), JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String password = new String(txtPassword.getPassword());
            if (password.isEmpty()) {
                password = old.getPassword();
            }
            User u = service.createUser(old.getRole(), old.getID(), txtName.getText(), txtContact.getText(), password);
            // keep the student status / instructor specializations of the old user
            if (old instanceof Student) {
                ((Student) u).updateEnrollmentStatus(((Student) old).getEnrollmentStatus());
            } else if (old instanceof Instructor) {
                ArrayList<String> specs = new ArrayList<String>(((Instructor) old).getSpecializations());
                for (int i = 0; i < specs.size(); i++) {
                    ((Instructor) u).addSpecialization(specs.get(i));
                }
            }
            service.updateUser(u);
            JOptionPane.showMessageDialog(this, "Updated.");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot save file!");
        }
    }

    private void deleteUser() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }
        User u = shown.get(row);
        int choice = JOptionPane.showConfirmDialog(this, "Delete " + u.getID() + " - " + u.getName() + "?",
                "Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                service.deleteUser(u.getID());
                refreshTable();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Cannot save file!");
            }
        }
    }
}
