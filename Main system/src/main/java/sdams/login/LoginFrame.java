package sdams.login;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import sdams.administrator.AdministratorFrame;
import sdams.administrator.UserService;
import sdams.attendanceofficer.AttendanceOfficerFrame;
import sdams.facilities.FacilitiesOfficerFrame;
import sdams.instructor.InstructorFrame;
import sdams.instructor.TrainingClass;
import sdams.instructor.TrainingClassService;
import sdams.manager.ManagerFrame;
import sdams.student.*;


public class LoginFrame extends JFrame {

    private JTextField idField;
    private JPasswordField passwordField;

    private JButton loginButton;
    private JButton clearButton;
    private JCheckBox showPasswordCheckBox;
    
    private AuthenticationService auth;

    public LoginFrame(AuthenticationService auth) {

        this.auth = auth;

        setTitle("User Login");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(244, 246, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 45, 30, 45)
        );

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setBackground(new Color(13, 48, 96));

        JLabel titleLabel = new JLabel(
                "USER LOGIN", SwingConstants.CENTER
        );
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(
                "Sign in to access your dashboard",
                SwingConstants.CENTER
        );
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        subtitleLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // The main login form
        JPanel formPanel = new JPanel(new GridLayout(6, 1, 5, 7));
        formPanel.setOpaque(false);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 0, 15, 0)
        );

        JLabel idLabel = new JLabel("User ID");
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));
        idLabel.setForeground(new Color(16, 24, 40));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordLabel.setForeground(new Color(16, 24, 40));

        idField = new JTextField();
        idField.setFont(new Font("Arial", Font.PLAIN, 15));
        idField.setBackground(Color.WHITE);
        idField.setForeground(new Color(16, 24, 40));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(new Color(16, 24, 40));

        // Save the original password masking character
        final char defaultEchoChar = passwordField.getEchoChar();

        showPasswordCheckBox = new JCheckBox("Show Password");
        showPasswordCheckBox.setOpaque(false);
        showPasswordCheckBox.setForeground(new Color(16, 24, 40));

        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(showPasswordCheckBox);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 5, 0)
        );

        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setBackground(new Color(11, 94, 181));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        clearButton = new JButton("Clear");
        clearButton.setFont(new Font("Arial", Font.BOLD, 15));
        clearButton.setBackground(new Color(232, 236, 243));
        clearButton.setForeground(new Color(16, 24, 40));
        clearButton.setFocusPainted(false);

        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);

        loginButton.addActionListener(e -> login());

        clearButton.addActionListener(e -> {
            idField.setText("");
            passwordField.setText("");
            idField.requestFocusInWindow();
        });

        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            }
            else {
                passwordField.setEchoChar(defaultEchoChar);
            }
        });


        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        getRootPane().setDefaultButton(loginButton);
    }


    private void login() {

        String userID = idField.getText().trim().toUpperCase();
        String password = new String(passwordField.getPassword());

        if (userID.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your user ID and password.",
                    "Missing Credentials",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            User loggedInUser = auth.login(userID, password);
            openDashboard(loggedInUser);
        } catch (IllegalArgumentException ex) {
            passwordField.setText("");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Credentials", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void openDashboard(User user) {

        String role = user.getRole();

        if (role.equals("Student")) {

            Student student = (Student) user;

            if (!student.getEnrollmentStatus().equals("Active")) {
                JOptionPane.showMessageDialog(
                        this,
                        "Your student account is inactive.",
                        "Inactive Account",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            StudentDashboard dashboard = new StudentDashboard(student, createClasses(), auth);

            dashboard.setVisible(true);
            dispose();

        } else if (role.equals("Manager")) {

            new ManagerFrame(user, auth).setVisible(true);
            dispose();

        } else if (role.equals("Administrator")) {

            new AdministratorFrame(auth.getUserService(), user).setVisible(true);
            dispose();

        } else if (role.equals("Instructor")) {

            new InstructorFrame(user.getID()).setVisible(true);
            dispose();

        } else if (role.equals("Facilities Officer")) {

            new FacilitiesOfficerFrame(user, auth).setVisible(true);
            dispose();

        } else if (role.equals("Attendance Officer")) {

            new AttendanceOfficerFrame(user, auth).setVisible(true);
            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No dashboard is configured for role: " + role,
                    "Unsupported Role",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }


    private List<ClassInfo> createClasses() {
        List<ClassInfo> classes = new ArrayList<>();
        TrainingClassService service = new TrainingClassService();
        for (TrainingClass tc : service.viewAvailableClasses()) {
            classes.add(new ClassInfo(tc.getClassID(),
                    tc.getInstructorID(),
                    tc.getFee().doubleValue()));
        }
        return classes;
    }

    public static void main(String[] args) {
        try {
            UserService userService = new UserService();
                AuthenticationService auth = new AuthenticationService(userService);
            new LoginFrame(auth).setVisible(true);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Cannot read users.txt: " + ex.getMessage());
        }
    }



}
