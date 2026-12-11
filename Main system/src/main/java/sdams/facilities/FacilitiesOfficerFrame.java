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
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import sdams.login.AuthenticationService;
import sdams.login.LoginFrame;
import sdams.student.User;
import sdams.instructor.FacilityProblem;


public class FacilitiesOfficerFrame extends JFrame implements ActionListener, DocumentListener, ListSelectionListener, ChangeListener {

    private EquipmentInventory inventory;
    private AuthenticationService auth;
    private User officer;
    private LowStockAlert low;
    private FacilitiesProblemHandler problemHandler;
    
    private JTextField txtSearch;
    private JComboBox<String> cboCategoryFilter;
    private boolean updatingCategories = false;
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
    private JButton btnShowAll;
    private JTabbedPane tabs;
    private JTextArea txtReport;
    private JButton btnLogout;
    
    private JTextField txtProblemSearch;
    private JComboBox<String> cboStatusFilter;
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

        tabs = new JTabbedPane();
        tabs.addTab("Equipment", buildEquipmentTab());
        tabs.addTab("Facilities Problem", problemHandleTab());
        tabs.addTab("Stock Report", buildReportTab());
        tabs.addChangeListener(this);
        add(tabs, BorderLayout.CENTER);

        loadCategories();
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
        if (auth != null) {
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
        searchPanel.add(new JLabel("Category:"));
        cboCategoryFilter = new JComboBox<>();
        cboCategoryFilter.addItem("All");
        cboCategoryFilter.addActionListener(this);
        searchPanel.add(cboCategoryFilter);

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


        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (ID or description):"));
        txtProblemSearch = new JTextField(20);
        txtProblemSearch.getDocument().addDocumentListener(this);
        top.add(txtProblemSearch);
        top.add(new JLabel("Status:"));
        String[] filterList = {"All", "REPORTED", "IN PROGRESS", "RESOLVED"};
        cboStatusFilter = new JComboBox<>(filterList);
        cboStatusFilter.addActionListener(this);
        top.add(cboStatusFilter);
        tab.add(top, BorderLayout.NORTH);


        String[] columns = {"ID", "Description", "Date", "Reporter", "Status"};
        problemModel = new DefaultTableModel(columns, 0);
        problemTable = new JTable(problemModel);
        problemTable.setDefaultEditor(Object.class, null);
        tab.add(new JScrollPane(problemTable), BorderLayout.CENTER);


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
        top.add(new JLabel("Keyword(s) (ID or name, separate with comma):"));
        txtReportKeyword = new JTextField(20);
        top.add(txtReportKeyword);
        btnGenerate = new JButton("Generate");
        btnGenerate.addActionListener(this);
        top.add(btnGenerate);
        btnShowAll = new JButton("Show All");
        btnShowAll.addActionListener(this);
        top.add(btnShowAll);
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
            if (source == cboStatusFilter) {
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
                    if (status.equals("IN PROGRESS")) {
                        recordDamagedEquipment();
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
            } else if (source == btnShowAll) {
                txtReportKeyword.setText("");
                showAllReport();
            } else if (source == btnCheckLowStock) {
                showLowStockWarning();
            } else if (source == cboCategoryFilter) {
                if (!updatingCategories) {
                    refreshTable();
                }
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
        searchChanged(e);
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        searchChanged(e);
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        searchChanged(e);
    }

    private void searchChanged(DocumentEvent e) {
        if (txtProblemSearch != null && e.getDocument() == txtProblemSearch.getDocument()) {
            refreshProblemTable();
        } else {
            refreshTable();
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }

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
        loadCategories();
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
        loadCategories();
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
        loadCategories();
        refreshTable();
    }

    private void generateReport() {
        String[] keywords = txtReportKeyword.getText().split(",");
        ArrayList<Equipment> result = new ArrayList<>();
        String notFound = "";
        boolean hasKeyword = false;

        for (int i = 0; i < keywords.length; i++) {
            String keyword = keywords[i].trim();
            if (keyword.isEmpty()) {
                continue;
            }
            hasKeyword = true;

            ArrayList<Equipment> found = inventory.searchEquipment(keyword);
            if (found.isEmpty()) {
                if (!notFound.isEmpty()) {
                    notFound = notFound + ", ";
                }
                notFound = notFound + keyword;
            }

            for (int j = 0; j < found.size(); j++) {
                Equipment e = found.get(j);
                if (!containsEquipment(result, e.getEquipmentID())) {
                    result.add(e);
                }
            }
        }

        if (!hasKeyword) {
            JOptionPane.showMessageDialog(this, "Please enter a keyword.",
                    "No keyword", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No equipment found for: " + notFound,
                    "Not found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        txtReport.setText(inventory.buildStockReport(result));
        txtReport.setCaretPosition(0);

        if (!notFound.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No equipment found for: " + notFound,
                    "Not found", JOptionPane.WARNING_MESSAGE);
        }
    }

    private boolean containsEquipment(ArrayList<Equipment> list, String equipmentID) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getEquipmentID().equalsIgnoreCase(equipmentID)) {
                return true;
            }
        }
        return false;
    }

    private void showAllReport() {
        if (inventory == null) {
            return;
        }
        txtReport.setText(inventory.generateStockReport(""));
        txtReport.setCaretPosition(0);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (e.getSource() == tabs && tabs.getSelectedIndex() == 2) {
            showAllReport();
        }
    }

    private void loadCategories() {
        if (inventory == null) {
            return;
        }
        String selected = "All";
        if (cboCategoryFilter.getSelectedItem() != null) {
            selected = cboCategoryFilter.getSelectedItem().toString();
        }

        updatingCategories = true;
        cboCategoryFilter.removeAllItems();
        cboCategoryFilter.addItem("All");
        ArrayList<Equipment> list = inventory.viewAllEquipment();
        for (int i = 0; i < list.size(); i++) {
            String category = list.get(i).getCategory().trim();
            boolean found = category.isEmpty();
            for (int j = 0; j < cboCategoryFilter.getItemCount(); j++) {
                if (cboCategoryFilter.getItemAt(j).equalsIgnoreCase(category)) {
                    found = true;
                }
            }
            if (!found) {
                cboCategoryFilter.addItem(category);
            }
        }
        cboCategoryFilter.setSelectedIndex(0);
        for (int j = 0; j < cboCategoryFilter.getItemCount(); j++) {
            if (cboCategoryFilter.getItemAt(j).equalsIgnoreCase(selected)) {
                cboCategoryFilter.setSelectedIndex(j);
            }
        }
        updatingCategories = false;
    }

    private void refreshTable() {
        if (inventory == null) {
            return;
        }

        String selectedCategory = "All";
        if (cboCategoryFilter.getSelectedItem() != null) {
            selectedCategory = cboCategoryFilter.getSelectedItem().toString();
        }

        tableModel.setRowCount(0);
        for (Equipment equipment : inventory.viewAllEquipment()) {
            if (!SearchFilter.matchKeyword(equipment.getEquipmentID(),
                    equipment.getEquipmentName(), txtSearch.getText())) {
                continue;
            }
            if (!SearchFilter.matchFilter(equipment.getCategory(), selectedCategory)) {
                continue;
            }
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
            String selectedStatus = "All";
            if (cboStatusFilter != null && cboStatusFilter.getSelectedItem() != null) {
                selectedStatus = cboStatusFilter.getSelectedItem().toString();
            }
            ArrayList<FacilityProblem> list = problemHandler.searchProblems(keyword);
            for (int i = 0; i < list.size(); i++) {
                FacilityProblem p = list.get(i);
                if (!SearchFilter.matchFilter(p.getStatus(), selectedStatus)) {
                    continue;
                }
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

    private void recordDamagedEquipment() throws IOException {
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

        ArrayList<Equipment> equipmentList = inventory.viewAllEquipment();
        if (equipmentList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No equipment available.",
                    "No equipment", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] options = new String[equipmentList.size()];
        for (int i = 0; i < equipmentList.size(); i++) {
            Equipment e = equipmentList.get(i);
            options[i] = e.getEquipmentID() + " - " + e.getEquipmentName();
        }

        String[] detailButtons = {"Continue", "Back", "Cancel"};
        Equipment item = null;
        boolean chosen = false;
        while (!chosen) {
            Object selected = JOptionPane.showInputDialog(this, "Select the damaged equipment:",
                    "Damaged Equipment", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (selected == null) {
                return;
            }

            String choice = selected.toString();
            String equipmentID = choice.substring(0, choice.indexOf(" - "));
            item = inventory.findByID(equipmentID);

            int detailChoice = JOptionPane.showOptionDialog(this,
                    "Equipment ID: " + item.getEquipmentID()
                    + "\nName: " + item.getEquipmentName()
                    + "\nCategory: " + item.getCategory()
                    + "\nCurrent Quantity: " + item.getQty()
                    + "\nMinimum Stock: " + item.getMinStock(),
                    "Equipment Details", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, detailButtons, detailButtons[0]);

            if (detailChoice == 0) {
                chosen = true;
            } else if (detailChoice == 1) {
              
            } else {
                return;
            }
        }

        int damaged = 0;
        boolean valid = false;
        while (!valid) {
            String qtyText = JOptionPane.showInputDialog(this, "How many were damaged?");
            if (qtyText == null) {
                return;
            }
            try {
                damaged = Integer.parseInt(qtyText.trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Damaged quantity must be a whole number.",
                        "Invalid input", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (damaged <= 0) {
                JOptionPane.showMessageDialog(this, "Damaged quantity must be more than 0.",
                        "Invalid input", JOptionPane.WARNING_MESSAGE);
            } else if (damaged > item.getQty()) {
                JOptionPane.showMessageDialog(this,
                        "Damaged quantity cannot be more than the current quantity ("
                        + item.getQty() + ").",
                        "Invalid input", JOptionPane.WARNING_MESSAGE);
            } else {
                valid = true;
            }
        }

        int oldQty = item.getQty();
        inventory.updateEquipment(
                item.getEquipmentID(),
                item.getEquipmentName(),
                item.getCategory(),
                oldQty - damaged,
                item.getRemark(),
                item.getMinStock());
        refreshTable();
        JOptionPane.showMessageDialog(this,
                "Quantity of " + item.getEquipmentID() + " " + item.getEquipmentName()
                + " reduced from " + oldQty + " to " + (oldQty - damaged) + ".",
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
