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
import javax.swing.JComboBox;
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
import sdams.instructor.FacilityProblem;


public class FacilitiesOfficerFrame extends JFrame implements ActionListener, DocumentListener, ListSelectionListener {

    private EquipmentInventory inventory;
    private AuthenticationService auth;
    private User officer;
    private LowStockAlert low;
    private FacilitiesProblemHandler problemHandler;
    
    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtID;        
    private JTextField txtName;
    private JTextField txtCategory;
    private JTextField txtQuantity;
    private JTextField txtRemark;
    private JTextField txtMinStock;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnCheckLowStock;
    private JTextField txtReportKeyword;
    private JButton btnGenerate;
    private JTextArea txtReport;
    private JButton btnLogout;
    
    private JTextField txtProblemSearch;
    private JButton btnProblemSearch;
    private JTable problemTable;
    private DefaultTableModel problemModel;
    private JComboBox<String> cboStatus;
    private JButton btnUpdateStatus;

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
                    "Cannot read data/equipment.txt: " + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "equipment.txt contains invalid data: " + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
        }
        low = new LowStockAlert();
        problemHandler = new FacilitiesProblemHandler();
        

        setTitle("SDAMS - Facilities Officer");
        setSize(820, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Equipment", buildEquipmentTab());
        tabs.addTab("Facilities Problem", problemHandleTab());
        tabs.addTab("Stock Report", buildReportTab());
        add(tabs, BorderLayout.CENTER);

        refreshTable();
        refreshProblemTable();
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

        JPanel lowStockPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnCheckLowStock = new JButton("Check Low Stock");
        btnCheckLowStock.addActionListener(this);
        lowStockPanel.add(btnCheckLowStock);

        JPanel searchRow = new JPanel(new BorderLayout());
        searchRow.add(searchPanel, BorderLayout.WEST);
        searchRow.add(lowStockPanel, BorderLayout.EAST);
        tab.add(searchRow, BorderLayout.NORTH);


        String[] columns = {"ID", "Name", "Category", "Quantity", "Remark", "Minimum Stock"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this);
        tab.add(new JScrollPane(table), BorderLayout.CENTER);

 
        JPanel bottom = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        txtID = new JTextField();
        txtID.setEditable(false);
        txtID.setText("(auto-generated)");
        txtName = new JTextField();
        txtCategory = new JTextField();
        txtQuantity = new JTextField();
        txtRemark = new JTextField();
        txtMinStock = new JTextField();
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
        form.add(new JLabel("Minimum Stock:"));
        form.add(txtMinStock);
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

    private JPanel problemHandleTab() {
        JPanel tab = new JPanel(new BorderLayout());

        // NORTH: search bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (ID, description or status):"));
        txtProblemSearch = new JTextField(20);
        top.add(txtProblemSearch);
        btnProblemSearch = new JButton("Search");
        btnProblemSearch.addActionListener(this);
        top.add(btnProblemSearch);
        tab.add(top, BorderLayout.NORTH);

        // CENTER: table of problems from the instructor's file
        String[] columns = {"ID", "Description", "Date", "Reporter", "Status"};
        problemModel = new DefaultTableModel(columns, 0);
        problemTable = new JTable(problemModel);
        problemTable.setDefaultEditor(Object.class, null);   // cannot type in the table
        tab.add(new JScrollPane(problemTable), BorderLayout.CENTER);

        // SOUTH: choose a new status and update
        JPanel bottom = new JPanel(new FlowLayout());
        bottom.add(new JLabel("New status:"));
        String[] statusList = {"REPORTED", "IN PROGRESS", "RESOLVED"};
        cboStatus = new JComboBox<>(statusList);
        bottom.add(cboStatus);
        btnUpdateStatus = new JButton("Update Status");
        btnUpdateStatus.addActionListener(this);
        bottom.add(btnUpdateStatus);
        tab.add(bottom, BorderLayout.SOUTH);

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
        try {
            if (source == btnProblemSearch) {
                refreshProblemTable();
            } else if (source == btnUpdateStatus) {
                int row = problemTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Click a problem first.",
                            "No problem selected", JOptionPane.WARNING_MESSAGE);
                } else {
                    String id = problemModel.getValueAt(row, 0).toString();
                    String status = cboStatus.getSelectedItem().toString();
                    problemHandler.updateStatus(id, status);
                    JOptionPane.showMessageDialog(this,
                            "Problem " + id + " updated to " + status + ".",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshProblemTable();
                    if (status.equals("RESOLVED")) {
                        askAboutDamagedEquipment();
                    }
                }
            } else if (inventory == null) {
                JOptionPane.showMessageDialog(this, "Equipment data was not loaded.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            } else if (source == btnAdd) {
                addEquipment();
            } else if (source == btnUpdate) {
                updateEquipment();
            } else if (source == btnDelete) {
                deleteEquipment();
            } else if (source == btnGenerate) {
                generateReport();
            } else if (source == btnCheckLowStock) {
                showLowStockWarning();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity and Minimum Stock must be whole numbers.",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, "Cannot read the facility problem file: " + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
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
        // Only the equipment table uses this listener.
        if (e.getSource() != table.getSelectionModel()) {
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
        txtMinStock.setText(tableModel.getValueAt(row, 5).toString());
    }


    private void addEquipment() throws IOException {
        String name = txtName.getText();
        String category = txtCategory.getText();
        int qty = Integer.parseInt(txtQuantity.getText().trim());
        String remark = txtRemark.getText();
        int minStock = Integer.parseInt(txtMinStock.getText().trim());

        String newID = inventory.addEquipment(name, category, qty, remark, minStock);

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
        int minStock = Integer.parseInt(txtMinStock.getText().trim());

        inventory.updateEquipment(id, name, category, qty, remark, minStock);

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
                equipment.getRemark(),
                equipment.getMinStock()
            };
            tableModel.addRow(row);
        }
    }
    
    private void refreshProblemTable() {
        if (problemModel == null) {
            return;
        }
        try {
            problemModel.setRowCount(0);
            String keyword = "";
            if (txtProblemSearch != null) {
                keyword = txtProblemSearch.getText();
            }
            ArrayList<FacilityProblem> list = problemHandler.searchProblems(keyword);
            for (int i = 0; i < list.size(); i++) {
                FacilityProblem p = list.get(i);
                Object[] row = {
                    p.getProblemID(),
                    p.getDescription(),
                    p.getReportDate(),
                    p.getReporterID(),
                    p.getStatus()
                };
                problemModel.addRow(row);
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot read the facility problem file: " + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Asked after a problem is marked RESOLVED. The problem file is not changed here.
    private void askAboutDamagedEquipment() throws IOException {
        int answer = JOptionPane.showConfirmDialog(this,
                "Was any equipment damaged?",
                "Equipment damage", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        if (inventory == null) {
            JOptionPane.showMessageDialog(this, "Equipment data was not loaded.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String equipmentID = JOptionPane.showInputDialog(this, "Enter the equipment ID:");
        if (equipmentID == null) {
            return;    // user pressed Cancel
        }
        Equipment item = inventory.findByID(equipmentID.trim());
        if (item == null) {
            JOptionPane.showMessageDialog(this,
                    "Equipment " + equipmentID.trim() + " was not found.",
                    "Not found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qtyText = JOptionPane.showInputDialog(this, "How many were damaged?");
        if (qtyText == null) {
            return;    // user pressed Cancel
        }
        int damaged;
        try {
            damaged = Integer.parseInt(qtyText.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Damaged quantity must be a whole number.",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (damaged <= 0 || damaged > item.getQty()) {
            JOptionPane.showMessageDialog(this,
                    "Damaged quantity must be more than 0 and not more than the current quantity ("
                    + item.getQty() + ").",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        inventory.updateEquipment(
                item.getEquipmentID(),
                item.getEquipmentName(),
                item.getCategory(),
                item.getQty() - damaged,
                item.getRemark(),
                item.getMinStock());
        refreshTable();
        JOptionPane.showMessageDialog(this,
                "Quantity of " + item.getEquipmentID() + " reduced by " + damaged + ".",
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showLowStockWarning() {
        if (inventory == null) {
            return;
        }
        ArrayList<Equipment> lowList = low.getLowStockList(inventory.viewAllEquipment());
        if (lowList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All equipment stock is sufficient.",
                    "Low Stock Check", JOptionPane.INFORMATION_MESSAGE);
        } else {
            String msg = "These items are low in stock:\n\n";
            for (int i = 0; i < lowList.size(); i++) {
                Equipment e = lowList.get(i);
                msg = msg + e.getEquipmentID() + " " + e.getEquipmentName()
                        + ": " + e.getQty() + " left (minimum " + e.getMinStock() + ")\n";
            }
            JOptionPane.showMessageDialog(this, msg, "Low Stock Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        txtID.setText("(auto-generated)");
        txtName.setText("");
        txtCategory.setText("");
        txtQuantity.setText("");
        txtRemark.setText("");
        txtMinStock.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        FacilitiesOfficerFrame frame = new FacilitiesOfficerFrame();
        frame.setVisible(true);
    }
}
