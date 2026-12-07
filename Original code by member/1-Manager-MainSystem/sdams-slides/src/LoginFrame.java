import javax.swing.*;

public class LoginFrame extends JFrame {

    private AuthenticationService auth;

    private JLabel lblTitle;
    private JLabel lblHint;
    private JLabel lblUserId;
    private JLabel lblPassword;
    private JTextField txtUserId;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrame(AuthenticationService auth) {
        this.auth = auth;
        this.setLayout(null);

        setTitle("SDAMS - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        lblTitle = new JLabel("SDAMS Login");
        lblHint = new JLabel("Enter your user ID and password.");
        lblUserId = new JLabel("User ID");
        lblPassword = new JLabel("Password");
        txtUserId = new JTextField(15);
        txtPassword = new JPasswordField(15);
        btnLogin = new JButton("Login");

        lblTitle.setBounds(30, 15, 300, 30);
        lblHint.setBounds(30, 50, 320, 25);
        lblUserId.setBounds(30, 95, 90, 25);
        txtUserId.setBounds(130, 95, 200, 25);
        lblPassword.setBounds(30, 135, 90, 25);
        txtPassword.setBounds(130, 135, 200, 25);
        btnLogin.setBounds(130, 185, 120, 35);

        this.add(lblTitle);
        this.add(lblHint);
        this.add(lblUserId);
        this.add(txtUserId);
        this.add(lblPassword);
        this.add(txtPassword);
        this.add(btnLogin);

        btnLogin.addActionListener(e -> {
            login();
        });

        setVisible(true);
    }

    private void login() {
        try {
            User user = auth.login(txtUserId.getText(), new String(txtPassword.getPassword()));
            txtPassword.setText("");
            openMenu(user);
        } catch (AppException e) {
            txtPassword.setText("");
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openMenu(User user) {
        if (user.getRole().equals(Roles.MANAGER)) {
            dispose();
            new ManagerFrame(user, auth);
        } else {
            auth.logout();
            JOptionPane.showMessageDialog(this,
                    "The " + Roles.label(user.getRole()) + " screen is not connected to the system yet.",
                    "Not available", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
