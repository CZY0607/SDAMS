package sdams.administrator;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import sdams.student.User;
import sdams.login.LoginFrame;
import sdams.login.AuthenticationService;

public class AdministratorFrame extends JFrame {

    public AdministratorFrame(UserService service, User currentUser) {
        setTitle("SDAMS - Administrator");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        PaymentPanel paymentPanel = new PaymentPanel(service);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Staff", new UserPanel(service, false));
        tabs.addTab("Students", new UserPanel(service, true));
        tabs.addTab("Payment Records", paymentPanel);
        tabs.addChangeListener(e -> paymentPanel.loadPayments());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(new JLabel("Logged in as: " + currentUser.getName()));
        JButton btnLogout = new JButton("Logout");
        bottom.add(btnLogout);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnLogout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Do you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                AuthenticationService auth = 
                        new AuthenticationService(service);
                
                LoginFrame loginFrame = new LoginFrame(auth);
                loginFrame.setLocationRelativeTo(null);
                loginFrame.setVisible(true);
                
                this.dispose();
            }
        });
    }

    public static void main(String[] args) {
        try {
            UserService service = new UserService();
            new AdministratorFrame(service, service.findById("A001")).setVisible(true);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Cannot read users.txt");
        }
    }
}
