package sdams.student;

import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import sdams.login.AuthenticationService;
import sdams.login.LoginFrame;

public class StudentDashboard extends JFrame {
    private Student student;
    private AuthenticationService auth;
    private BookClassesPanel bookClassesPanel;
    private List<ClassInfo> classes;
    private PaymentsPanel paymentsPanel;
    private RatingPanel ratingPanel;

    private JTabbedPane tabbedPane;
    private JButton logoutButton;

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

    public StudentDashboard(Student student, List<ClassInfo> classes, AuthenticationService auth) {
        this.student = student;
        this.auth = auth;
        this.classes = classes;


        setTitle("Main Dashboard");
        setSize(1100, 730);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CONTENT_BG);


        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CONTENT_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(13, 48,96));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JPanel studentPanel = new JPanel(new GridLayout(2,1,0,5));
        studentPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome " + student.getName() + "!");
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 22));
        welcomeLabel.setForeground(Color.WHITE);

        JLabel studentIDLabel = new JLabel("Student ID: " + student.getID() + " | " + " Enrollment Status: " + student.getEnrollmentStatus());
        studentIDLabel.setFont(new Font("Arial", Font.BOLD, 18));
        studentIDLabel.setForeground(Color.WHITE);

        studentPanel.add(welcomeLabel);
        studentPanel.add(studentIDLabel);
        headerPanel.setBackground(HEADER_BG);
        studentPanel.setBackground(HEADER_BG);

        headerPanel.add(studentPanel, BorderLayout.WEST);

        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 18));
        logoutButton.setForeground(MAIN_TEXT);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setOpaque(true);
        logoutButton.setPreferredSize(new Dimension(110, 40));

        headerPanel.add(logoutButton, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        ClassRegistrationService registrationService = new ClassRegistrationService();
        PaymentService paymentService = new PaymentService();
        InstructorRatingService ratingService = new InstructorRatingService();


        bookClassesPanel = new BookClassesPanel(student, registrationService, classes, this);
        paymentsPanel = new PaymentsPanel(student, registrationService, paymentService, classes, this);
        ratingPanel = new RatingPanel(student, registrationService, ratingService, classes, this);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 16));
        tabbedPane.setBackground(NAV_BG);
        tabbedPane.setForeground(MAIN_TEXT);

        tabbedPane.addTab("Book Classes", bookClassesPanel);
        tabbedPane.addTab("Payments", paymentsPanel);
        tabbedPane.addTab("Ratings", ratingPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        logoutButton.addActionListener(e -> logout());


        add(mainPanel);

        refreshAll();

    }

    public void refreshAll() {
        try {
            bookClassesPanel.reloadTable();
            paymentsPanel.reloadTable();
            ratingPanel.reloadTable();
        }

        catch (IOException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }

        catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Invalid data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void logout() {
        int confirmation = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirmation == JOptionPane.YES_OPTION) {
            auth.logout();
            LoginFrame loginFrame = new LoginFrame(auth);
            loginFrame.setVisible(true);
            dispose();
        }


    }


}
