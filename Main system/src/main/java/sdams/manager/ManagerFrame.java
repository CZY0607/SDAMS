package sdams.manager;

import sdams.administrator.Administrator;
import sdams.administrator.UserService;
import sdams.login.AuthenticationService;
import sdams.login.LoginFrame;
import sdams.student.ClassRegistration;
import sdams.student.ClassRegistrationService;
import sdams.student.Payment;
import sdams.student.PaymentService;
import sdams.student.User;
import java.awt.*;
import javax.swing.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ManagerFrame extends JFrame {

    private User manager;
    private AuthenticationService auth;
    private UserService userService;
    private PaymentService paymentService;
    private ClassRegistrationService registrationService;

    private JLabel lblWelcome;
    private JButton btnLogout;
    private JButton btnAdministrators;
    private JButton btnStaffReport;
    private JButton btnRevenueReport;
    private JPanel contentPanel;

    private JPanel adminPanel;
    private JTextField txtAdminId;
    private JTextField txtAdminName;
    private JTextField txtAdminContact;
    private JPasswordField txtAdminPassword;
    private JTextField txtSearch;
    private JCheckBox chkConfirmDelete;
    private JTextArea areaAdmins;

    private JPanel staffPanel;
    private JRadioButton[] radioRoles;
    private String[] radioRoleValues;
    private JTextField txtStaffName;
    private JTextArea areaStaff;

    private JPanel revenuePanel;
    private JTextField txtYear;
    private JTextField txtMonth;
    private JTextArea areaRevenue;

    public ManagerFrame(User manager, AuthenticationService auth) {
        this.manager = manager;
        this.auth = auth;
        this.userService = auth.getUserService();   // use the same UserService as the login
        this.paymentService = new PaymentService();
        this.registrationService = new ClassRegistrationService();
        this.setLayout(null);

        setTitle("SDAMS - Manager");
        setSize(920, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        lblWelcome = new JLabel("Welcome, " + manager.getName() + " (" + manager.getID() + ")");
        lblWelcome.setBounds(15, 10, 600, 30);
        this.add(lblWelcome);

        btnLogout = new JButton("Log out");
        btnLogout.setBounds(790, 10, 100, 30);
        btnLogout.addActionListener(e -> {
            logout();
        });
        this.add(btnLogout);

        contentPanel = new JPanel(null);
        contentPanel.setBounds(210, 55, 690, 560);
        this.add(contentPanel);

        buildAdminPanel();
        buildStaffPanel();
        buildRevenuePanel();

        int menuY = 60;
        if (auth.hasAccess(manager, "MANAGE_ADMINISTRATORS")) {
            btnAdministrators = new JButton("Manage Administrators");
            btnAdministrators.setBounds(15, menuY, 185, 35);
            btnAdministrators.addActionListener(e -> {
                showPanel(adminPanel);
            });
            this.add(btnAdministrators);
            menuY += 45;
        }
        if (auth.hasAccess(manager, "STAFF_REPORT")) {
            btnStaffReport = new JButton("Staff Report");
            btnStaffReport.setBounds(15, menuY, 185, 35);
            btnStaffReport.addActionListener(e -> {
                showPanel(staffPanel);
            });
            this.add(btnStaffReport);
            menuY += 45;
        }
        if (auth.hasAccess(manager, "REVENUE_REPORT")) {
            btnRevenueReport = new JButton("Revenue Report");
            btnRevenueReport.setBounds(15, menuY, 185, 35);
            btnRevenueReport.addActionListener(e -> {
                showPanel(revenuePanel);
            });
            this.add(btnRevenueReport);
        }

        if (auth.hasAccess(manager, "MANAGE_ADMINISTRATORS")) {
            showPanel(adminPanel);
            showAllAdministrators();
        }

        setVisible(true);
    }

    private void showPanel(JPanel panel) {
        contentPanel.removeAll();
        panel.setBounds(0, 0, 690, 560);
        contentPanel.add(panel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        auth.logout();
        dispose();
        new LoginFrame(auth).setVisible(true);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "SDAMS", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.ERROR_MESSAGE);
    }

    private JTextArea createOutputArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        return area;
    }

    private void buildAdminPanel() {
        adminPanel = new JPanel(null);

        JLabel lblId = new JLabel("User ID");
        JLabel lblName = new JLabel("Full name");
        JLabel lblContact = new JLabel("Contact no.");
        JLabel lblPassword = new JLabel("Password");
        JLabel lblHint = new JLabel("To change an administrator: type the ID, press Load, edit, then press Update. A blank password keeps the old one.");
        JLabel lblSearch = new JLabel("Search");

        txtAdminId = new JTextField(10);
        txtAdminName = new JTextField(20);
        txtAdminContact = new JTextField(15);
        txtAdminPassword = new JPasswordField(15);
        txtSearch = new JTextField(20);
        chkConfirmDelete = new JCheckBox("Tick to confirm delete");

        JButton btnAdd = new JButton("Add");
        JButton btnLoad = new JButton("Load");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnSearch = new JButton("Search");
        JButton btnViewAll = new JButton("View all");

        areaAdmins = createOutputArea();
        JScrollPane scroll = new JScrollPane(areaAdmins);

        lblId.setBounds(10, 10, 90, 25);
        txtAdminId.setBounds(105, 10, 150, 25);
        lblName.setBounds(280, 10, 80, 25);
        txtAdminName.setBounds(365, 10, 250, 25);
        lblContact.setBounds(10, 45, 90, 25);
        txtAdminContact.setBounds(105, 45, 150, 25);
        lblPassword.setBounds(280, 45, 80, 25);
        txtAdminPassword.setBounds(365, 45, 250, 25);

        btnAdd.setBounds(10, 85, 80, 30);
        btnLoad.setBounds(100, 85, 80, 30);
        btnUpdate.setBounds(190, 85, 90, 30);
        btnDelete.setBounds(290, 85, 80, 30);
        btnClear.setBounds(380, 85, 80, 30);
        chkConfirmDelete.setBounds(475, 85, 200, 30);

        lblHint.setBounds(10, 120, 670, 25);

        lblSearch.setBounds(10, 155, 90, 25);
        txtSearch.setBounds(105, 155, 220, 25);
        btnSearch.setBounds(335, 152, 90, 30);
        btnViewAll.setBounds(435, 152, 100, 30);

        scroll.setBounds(10, 195, 665, 350);

        adminPanel.add(lblId);
        adminPanel.add(txtAdminId);
        adminPanel.add(lblName);
        adminPanel.add(txtAdminName);
        adminPanel.add(lblContact);
        adminPanel.add(txtAdminContact);
        adminPanel.add(lblPassword);
        adminPanel.add(txtAdminPassword);
        adminPanel.add(btnAdd);
        adminPanel.add(btnLoad);
        adminPanel.add(btnUpdate);
        adminPanel.add(btnDelete);
        adminPanel.add(btnClear);
        adminPanel.add(chkConfirmDelete);
        adminPanel.add(lblHint);
        adminPanel.add(lblSearch);
        adminPanel.add(txtSearch);
        adminPanel.add(btnSearch);
        adminPanel.add(btnViewAll);
        adminPanel.add(scroll);

        btnAdd.addActionListener(e -> {
            addAdministrator();
        });
        btnLoad.addActionListener(e -> {
            loadAdministrator();
        });
        btnUpdate.addActionListener(e -> {
            updateAdministrator();
        });
        btnDelete.addActionListener(e -> {
            deleteAdministrator();
        });
        btnClear.addActionListener(e -> {
            clearAdminForm();
        });
        btnSearch.addActionListener(e -> {
            searchAdministrators();
        });
        btnViewAll.addActionListener(e -> {
            showAllAdministrators();
        });
    }

    private void clearAdminForm() {
        txtAdminId.setText("");
        txtAdminName.setText("");
        txtAdminContact.setText("");
        txtAdminPassword.setText("");
        chkConfirmDelete.setSelected(false);
    }

    private User findAdministrator(String id) {
        User user = userService.findById(id.trim());
        if (user == null || !user.getRole().equals("Administrator")) {
            return null;
        }
        return user;
    }

    private void addAdministrator() {
        if (userService.findById(txtAdminId.getText().trim()) != null) {
            showError("That ID is already used.");
            return;
        }
        try {
            Administrator admin = new Administrator(txtAdminId.getText().trim(), txtAdminName.getText().trim(),
                    txtAdminContact.getText().trim(), new String(txtAdminPassword.getPassword()));
            userService.addUser(admin);
            showMessage("Administrator " + admin.getID() + " was added.");
            clearAdminForm();
            showAllAdministrators();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("File error: " + e.getMessage());
        }
    }

    private void loadAdministrator() {
        User admin = findAdministrator(txtAdminId.getText());
        if (admin == null) {
            showError("No administrator has that ID.");
            return;
        }
        txtAdminId.setText(admin.getID());
        txtAdminName.setText(admin.getName());
        txtAdminContact.setText(admin.getContact());
        txtAdminPassword.setText("");
    }

    private void updateAdministrator() {
        User existing = findAdministrator(txtAdminId.getText());
        if (existing == null) {
            showError("No administrator has that ID.");
            return;
        }
        String password = new String(txtAdminPassword.getPassword());
        if (password.length() == 0) {
            password = existing.getPassword();
        }
        try {
            Administrator updated = new Administrator(existing.getID(), txtAdminName.getText().trim(),
                    txtAdminContact.getText().trim(), password);
            userService.updateUser(updated);
            showMessage("Administrator " + updated.getID() + " was updated.");
            clearAdminForm();
            showAllAdministrators();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("File error: " + e.getMessage());
        }
    }

    private void deleteAdministrator() {
        User existing = findAdministrator(txtAdminId.getText());
        if (existing == null) {
            showError("No administrator has that ID.");
            return;
        }
        if (!chkConfirmDelete.isSelected()) {
            showError("Tick \"Tick to confirm delete\" first, then press Delete.");
            return;
        }
        try {
            userService.deleteUser(existing.getID());
            showMessage("Administrator " + existing.getID() + " was deleted.");
            clearAdminForm();
            showAllAdministrators();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("File error: " + e.getMessage());
        }
    }

    private void showAllAdministrators() {
        showAdministratorList(userService.viewUsersByRole("Administrator"), "All administrators");
    }

    private void searchAdministrators() {
        ArrayList<User> found = userService.searchUser(txtSearch.getText());
        ArrayList<User> admins = new ArrayList<User>();
        for (int i = 0; i < found.size(); i++) {
            if (found.get(i).getRole().equals("Administrator")) {
                admins.add(found.get(i));
            }
        }
        showAdministratorList(admins, "Search results for \"" + txtSearch.getText().trim() + "\"");
    }

    private void showAdministratorList(ArrayList<User> admins, String title) {
        String text = title + "\n\n";
        text += TextUtil.pad("ID", 10) + TextUtil.pad("Name", 30) + "Contact\n";
        for (int i = 0; i < admins.size(); i++) {
            User u = admins.get(i);
            text += TextUtil.pad(u.getID(), 10) + TextUtil.pad(u.getName(), 30) + u.getContact() + "\n";
        }
        text += "\nTotal: " + admins.size() + "\n";
        areaAdmins.setText(text);
        areaAdmins.setCaretPosition(0);
    }

    private void buildStaffPanel() {
        staffPanel = new JPanel(null);

        radioRoleValues = new String[] {"ALL", "Manager", "Administrator", "Instructor",
            "Facilities Officer", "Attendance Officer"};
        String[] radioTexts = {"All", "Manager", "Administrator", "Instructor", "Facilities Officer", "Attendance Officer"};
        int[] radioX = {10, 70, 160, 285, 390, 550};
        int[] radioWidth = {55, 85, 120, 100, 155, 135};

        JLabel lblRole = new JLabel("Filter by role:");
        lblRole.setBounds(10, 10, 200, 25);
        staffPanel.add(lblRole);

        radioRoles = new JRadioButton[radioTexts.length];
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < radioTexts.length; i++) {
            radioRoles[i] = new JRadioButton(radioTexts[i], i == 0);
            radioRoles[i].setBounds(radioX[i], 40, radioWidth[i], 25);
            group.add(radioRoles[i]);
            staffPanel.add(radioRoles[i]);
        }

        JLabel lblName = new JLabel("Filter by name:");
        lblName.setBounds(10, 80, 100, 25);
        txtStaffName = new JTextField(20);
        txtStaffName.setBounds(115, 80, 220, 25);
        JButton btnGenerate = new JButton("Generate report");
        btnGenerate.setBounds(350, 77, 150, 30);
        btnGenerate.addActionListener(e -> {
            generateStaffReport();
        });

        areaStaff = createOutputArea();
        JScrollPane scroll = new JScrollPane(areaStaff);
        scroll.setBounds(10, 125, 665, 420);

        staffPanel.add(lblName);
        staffPanel.add(txtStaffName);
        staffPanel.add(btnGenerate);
        staffPanel.add(scroll);
    }

    private void generateStaffReport() {
        String role = "ALL";
        for (int i = 0; i < radioRoles.length; i++) {
            if (radioRoles[i].isSelected()) {
                role = radioRoleValues[i];
            }
        }
        areaStaff.setText(userService.generateStaffReport(role, txtStaffName.getText()));
        areaStaff.setCaretPosition(0);
    }

    private void buildRevenuePanel() {
        revenuePanel = new JPanel(null);

        JLabel lblYear = new JLabel("Year");
        JLabel lblMonth = new JLabel("Month (1-12, blank = whole year)");
        txtYear = new JTextField(String.valueOf(LocalDate.now().getYear()), 6);
        txtMonth = new JTextField(3);
        JButton btnGenerate = new JButton("Generate report");

        lblYear.setBounds(10, 10, 40, 25);
        txtYear.setBounds(55, 10, 70, 25);
        lblMonth.setBounds(150, 10, 230, 25);
        txtMonth.setBounds(385, 10, 50, 25);
        btnGenerate.setBounds(455, 7, 150, 30);

        areaRevenue = createOutputArea();
        JScrollPane scroll = new JScrollPane(areaRevenue);
        scroll.setBounds(10, 55, 665, 490);

        btnGenerate.addActionListener(e -> {
            generateRevenueReport();
        });

        revenuePanel.add(lblYear);
        revenuePanel.add(txtYear);
        revenuePanel.add(lblMonth);
        revenuePanel.add(txtMonth);
        revenuePanel.add(btnGenerate);
        revenuePanel.add(scroll);
    }

    private void generateRevenueReport() {
        int year;
        int month = 0;
        try {
            year = Integer.parseInt(txtYear.getText().trim());
            if (txtMonth.getText().trim().length() > 0) {
                month = Integer.parseInt(txtMonth.getText().trim());
            }
        } catch (NumberFormatException e) {
            showError("Year and month must be whole numbers.");
            return;
        }
        if (year < 2000 || year > 2100) {
            showError("Year must be between 2000 and 2100.");
            return;
        }
        if (month < 0 || month > 12) {
            showError("Month must be from 1 to 12, or blank for the whole year.");
            return;
        }

        try {
            String report;
            if (month == 0) {
                report = buildYearlyReport(year);
            } else {
                report = paymentService.generateRevenueReport(month, year) + "\n";
                report += "Registrations: " + countRegistrations(month, year) + "\n";
                report += "Cancelled registrations: " + countCancelled(month, year) + "\n";
            }
            areaRevenue.setText(report);
            areaRevenue.setCaretPosition(0);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("File error: " + e.getMessage());
        }
    }

    private String buildYearlyReport(int year) throws IOException {
        String report = "REVENUE REPORT - " + year + "\n\n";
        report += TextUtil.pad("Month", 14) + TextUtil.padLeft("Revenue", 12) + TextUtil.padLeft("Payments", 11)
                + TextUtil.padLeft("Registrations", 16) + TextUtil.padLeft("Cancelled", 11) + "\n";

        double totalRevenue = 0;
        int totalPayments = 0;
        int totalRegistrations = 0;
        int totalCancelled = 0;

        for (int month = 1; month <= 12; month++) {
            double revenue = getRevenue(month, year);
            int payments = countPayments(month, year);
            int registrations = countRegistrations(month, year);
            int cancelled = countCancelled(month, year);

            report += TextUtil.pad(TextUtil.MONTH_NAMES[month - 1], 14) + TextUtil.padLeft(String.valueOf(revenue), 12)
                    + TextUtil.padLeft(String.valueOf(payments), 11) + TextUtil.padLeft(String.valueOf(registrations), 16)
                    + TextUtil.padLeft(String.valueOf(cancelled), 11) + "\n";

            totalRevenue = totalRevenue + revenue;
            totalPayments += payments;
            totalRegistrations += registrations;
            totalCancelled += cancelled;
        }

        report += "\n" + TextUtil.pad("Total " + year, 14) + TextUtil.padLeft(String.valueOf(Math.round(totalRevenue * 100) / 100.0), 12)
                + TextUtil.padLeft(String.valueOf(totalPayments), 11) + TextUtil.padLeft(String.valueOf(totalRegistrations), 16)
                + TextUtil.padLeft(String.valueOf(totalCancelled), 11) + "\n";
        return report;
    }

    // The student's PaymentService only gives a text report, so these small helpers
    // count the numbers for the monthly table. Only "Paid" payments are counted.
    private double getRevenue(int month, int year) throws IOException {
        double total = 0;
        List<Payment> payments = paymentService.searchPayments(null, null, "Paid", null, null);
        for (int i = 0; i < payments.size(); i++) {
            Payment p = payments.get(i);
            if (p.getPaymentDate().getYear() == year && p.getPaymentDate().getMonthValue() == month) {
                total = total + p.getAmount();
            }
        }
        return Math.round(total * 100) / 100.0;
    }

    private int countPayments(int month, int year) throws IOException {
        int total = 0;
        List<Payment> payments = paymentService.searchPayments(null, null, "Paid", null, null);
        for (int i = 0; i < payments.size(); i++) {
            Payment p = payments.get(i);
            if (p.getPaymentDate().getYear() == year && p.getPaymentDate().getMonthValue() == month) {
                total++;
            }
        }
        return total;
    }

    // All bookings made in that month (Booked and Cancelled)
    private int countRegistrations(int month, int year) throws IOException {
        int total = 0;
        List<ClassRegistration> list = registrationService.searchRegistration(null, null);
        for (int i = 0; i < list.size(); i++) {
            ClassRegistration r = list.get(i);
            if (r.getBookingDate().getYear() == year && r.getBookingDate().getMonthValue() == month) {
                total++;
            }
        }
        return total;
    }

    // Only the bookings with status Cancelled
    private int countCancelled(int month, int year) throws IOException {
        int total = 0;
        List<ClassRegistration> list = registrationService.searchRegistration(null, null);
        for (int i = 0; i < list.size(); i++) {
            ClassRegistration r = list.get(i);
            if (r.getBookingDate().getYear() == year && r.getBookingDate().getMonthValue() == month
                    && r.getStatus().equals("Cancelled")) {
                total++;
            }
        }
        return total;
    }
}
