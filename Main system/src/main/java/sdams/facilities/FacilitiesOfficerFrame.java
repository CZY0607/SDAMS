package sdams.facilities;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import sdams.login.AuthenticationService;
import sdams.login.LoginFrame;
import sdams.student.User;

public class FacilitiesOfficerFrame extends JFrame implements ActionListener, DocumentListener, ListSelectionListener {

    private EquipmentInventory inventory;
    private AuthenticationService auth;
    private User officer;
    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtID;        
    private JTextField txtName;
    private JTextField txtCategory;
    private JTextField txtQuantity;
    private JTextField txtRemark;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JTextField txtReportKeyword;
    private JButton btnGenerate;
    private JTextArea txtReport;
    private JButton btnLogout;

    public FacilitiesOfficerFrame() {
        this(null, null);
    }

    public FacilitiesOfficerFrame(User officer, AuthenticationService auth) {
        this.auth = auth;
        this.officer = officer;
        try {
            inventory = new EquipmentInventory();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot read data/equipment.dat: " + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "equipment.dat contains invalid data: " + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("SDAMS - Facilities Officer");
        setSize(820, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Equipment", buildEquipmentTab());
        tabs.addTab("Facilities Problem", buildEquipmentTab());
        tabs.addTab("Stock Report", buildReportTab());
        add(tabs, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        String who = "Facilities Officer";
        if (officer != null) {
            who = who + " - " + officer.getName();
        }
        header.add(new JLabel("  " + who), BorderLayout.WEST);

        btnLogout = new JButton("Log out");
        btnLogout.addActionListener(this);
        if (auth != null) {            // only useful when opened from the main system
            header.add(btnLogout, BorderLayout.EAST);
        }
        return header;
    }

    private JPanel buildEquipmentTab() {
        JPanel tab = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (ID or name):"));
        txtSearch = new JTextField(20);
        txtSearch.getDocument().addDocumentListener(this);
        searchPanel.add(txtSearch);
        tab.add(searchPanel, BorderLayout.NORTH);


        String[] columns = {"ID", "Name", "Category", "Quantity", "Remark"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this);
        tab.add(new JScrollPane(table), BorderLayout.CENTER);

 
        JPanel bottom = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        txtID = new JTextField();
        txtID.setEditable(false);
        txtID.setText("(auto-generated)");
        txtName = new JTextField();
        txtCategory = new JTextField();
        txtQuantity = new JTextField();
        txtRemark = new JTextField();
        form.add(new JLabel("Equipment ID:"));
        form.add(txtID);
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Category:"));
        form.add(txtCategory);
        form.add(new JLabel("Quantity:"));
        form.add(txtQuantity);
        form.add(new JLabel("Remark:"));
        form.add(txtRemark);
        bottom.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        bottom.add(buttons, BorderLayout.SOUTH);

        tab.add(bottom, BorderLayout.SOUTH);
        return tab;
    }

    private JPanel problemHandleTab(){
        JPanel tab = new JPanel (new BorderLayout());
        return tab;
    }
    
    
    private JPanel buildReportTab() {
        JPanel tab = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Keyword (ID or name, blank = all):"));
        txtReportKeyword = new JTextField(20);
        top.add(txtReportKeyword);
        btnGenerate = new JButton("Generate");
        btnGenerate.addActionListener(this);
        top.add(btnGenerate);
        tab.add(top, BorderLayout.NORTH);

        txtReport = new JTextArea();
        txtReport.setEditable(false);
        txtReport.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        tab.add(new JScrollPane(txtReport), BorderLayout.CENTER);
        return tab;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == btnLogout) {
            if (auth != null) {
                auth.logout();
                new LoginFrame(auth).setVisible(true);
            }
            dispose();
            return;
        }
        if (source == btnClear) {
            clearForm();
            return;
        }
        if (inventory == null) {
            JOptionPane.showMessageDialog(this, "Equipment data was not loaded.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (source == btnAdd) {
                addEquipment();
            } else if (source == btnUpdate) {
                updateEquipment();
            } else if (source == btnDelete) {
                deleteEquipment();
            } else if (source == btnGenerate) {
                generateReport();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "File error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        refreshTable();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        refreshTable();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        refreshTable();
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtID.setText(tableModel.getValueAt(row, 0).toString());
        txtName.setText(tableModel.getValueAt(row, 1).toString());
        txtCategory.setText(tableModel.getValueAt(row, 2).toString());
        txtQuantity.setText(tableModel.getValueAt(row, 3).toString());
        txtRemark.setText(tableModel.getValueAt(row, 4).toString());
    }


    private void addEquipment() throws IOException {
        String name = txtName.getText();
        String category = txtCategory.getText();
        int qty = Integer.parseInt(txtQuantity.getText().trim());
        String remark = txtRemark.getText();

        String newID = inventory.addEquipment(name, category, qty, remark);

        JOptionPane.showMessageDialog(this, "Equipment " + newID + " added.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        refreshTable();
    }

    private void updateEquipment() throws IOException {
        String id = txtID.getText();
        if (inventory.findByID(id) == null) {
            throw new IllegalArgumentException("Click a row in the table first.");
        }
        String name = txtName.getText();
        String category = txtCategory.getText();
        int qty = Integer.parseInt(txtQuantity.getText().trim());
        String remark = txtRemark.getText();

        inventory.updateEquipment(id, name, category, qty, remark);

        JOptionPane.showMessageDialog(this, "Equipment " + id + " updated.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        refreshTable();
    }

    private void deleteEquipment() throws IOException {
        String id = txtID.getText();
        if (inventory.findByID(id) == null) {
            throw new IllegalArgumentException("Click a row in the table first.");
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete equipment " + id + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        inventory.deleteEquipment(id);

        JOptionPane.showMessageDialog(this, "Equipment " + id + " deleted.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        refreshTable();
    }

    private void generateReport() {
        txtReport.setText(inventory.generateStockReport(txtReportKeyword.getText()));
        txtReport.setCaretPosition(0);    // scroll back to the top
    }

    private void refreshTable() {
        if (inventory == null) {
            return;
        }
        ArrayList<Equipment> result = inventory.searchEquipment(txtSearch.getText());

        tableModel.setRowCount(0);
        for (Equipment equipment : result) {
            Object[] row = {
                equipment.getEquipmentID(),
                equipment.getEquipmentName(),
                equipment.getCategory(),
                equipment.getQty(),
                equipment.getRemark()
            };
            tableModel.addRow(row);
        }
    }

    private void clearForm() {
        txtID.setText("(auto-generated)");
        txtName.setText("");
        txtCategory.setText("");
        txtQuantity.setText("");
        txtRemark.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        FacilitiesOfficerFrame frame = new FacilitiesOfficerFrame();
        frame.setVisible(true);
    }
}
