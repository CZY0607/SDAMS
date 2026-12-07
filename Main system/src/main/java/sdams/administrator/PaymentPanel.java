package sdams.administrator;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sdams.student.User;

public class PaymentPanel extends JPanel {

    private UserService service;
    private JTextField txtSearch = new JTextField(15);
    private DefaultTableModel model;

    public PaymentPanel(UserService service) {
        this.service = service;
        setLayout(new BorderLayout());

        JPanel panelSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        panelSearch.add(new JLabel("Search:"));
        panelSearch.add(txtSearch);
        panelSearch.add(btnSearch);
        add(panelSearch, BorderLayout.NORTH);

        String[] columns = {"Payment ID", "Registration ID", "Student ID", "Student Name", "Amount", "Date", "Method", "Status"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> loadPayments());
        loadPayments();
    }

    public void loadPayments() {
        model.setRowCount(0);
        String keyword = txtSearch.getText().trim().toLowerCase();
        try {
            ArrayList<String[]> registrations = readFile("registrations.txt");
            ArrayList<String[]> payments = readFile("payments.txt");
            for (int i = 0; i < payments.size(); i++) {
                String[] p = payments.get(i);
                String studentID = "";
                String studentName = "";
                for (int j = 0; j < registrations.size(); j++) {
                    if (registrations.get(j)[0].equals(p[1])) {
                        studentID = registrations.get(j)[1];
                    }
                }
                User student = service.findById(studentID);
                if (student != null) {
                    studentName = student.getName();
                }
                String[] row = {p[0], p[1], studentID, studentName, p[3], p[4], p[5], p[6]};
                boolean found = false;
                for (int c = 0; c < row.length; c++) {
                    if (row[c].toLowerCase().contains(keyword)) {
                        found = true;
                    }
                }
                if (found) {
                    model.addRow(row);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot read payment files!");
        }
    }

    private ArrayList<String[]> readFile(String fileName) throws IOException {
        ArrayList<String[]> rows = new ArrayList<String[]>();
        try {
            BufferedReader read = new BufferedReader(new FileReader(new File("data", fileName)));
            String line;
            while ((line = read.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rows.add(line.split("\\|", -1));
                }
            }
            read.close();
        } catch (FileNotFoundException ex) {
            return rows;
        }
        return rows;
    }
}
