package sdams.facilities;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import sdams.instructor.FacilityProblem;
import sdams.login.AuthenticationService;
import sdams.login.LoginFrame;
import sdams.student.User;

public class FacilitiesOfficerFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FacilitiesOfficerFrame.class.getName());

    private EquipmentInventory inventory;
    private AuthenticationService auth;
    private User officer;
    private LowStockAlert low;
    private FacilitiesProblemHandler problemHandler;
    private boolean updatingCategories = false;
    private DefaultTableModel tableModel;
    private DefaultTableModel problemModel;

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

        initComponents();

        String who = "Facilities Officer";
        if (officer != null) {
            who = who + " - " + officer.getName();
        }
        lblWho.setText("  " + who);
        btnLogout.setVisible(auth != null);

        tableModel = (DefaultTableModel) table.getModel();
        problemModel = (DefaultTableModel) problemTable.getModel();

        DocumentListener searchListener = new DocumentListener() {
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
        };
        txtSearch.getDocument().addDocumentListener(searchListener);
        txtProblemSearch.getDocument().addDocumentListener(searchListener);
        table.getSelectionModel().addListSelectionListener(this::tableSelectionChanged);

        loadCategories();
        refreshTable();
        refreshProblemTable();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblWho = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabs = new javax.swing.JTabbedPane();
        pnlEquipment = new javax.swing.JPanel();
        pnlSearchRow = new javax.swing.JPanel();
        pnlSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        lblCategory = new javax.swing.JLabel();
        cboCategoryFilter = new javax.swing.JComboBox<>();
        pnlLowStock = new javax.swing.JPanel();
        btnCheckLowStock = new javax.swing.JButton();
        scrEquipment = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlBottom = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblID = new javax.swing.JLabel();
        txtID = new javax.swing.JTextField();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblCategoryField = new javax.swing.JLabel();
        txtCategory = new javax.swing.JTextField();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblRemark = new javax.swing.JLabel();
        txtRemark = new javax.swing.JTextField();
        lblMinStock = new javax.swing.JLabel();
        txtMinStock = new javax.swing.JTextField();
        pnlButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        pnlProblem = new javax.swing.JPanel();
        pnlProblemTop = new javax.swing.JPanel();
        lblProblemSearch = new javax.swing.JLabel();
        txtProblemSearch = new javax.swing.JTextField();
        lblStatusFilter = new javax.swing.JLabel();
        cboStatusFilter = new javax.swing.JComboBox<>();
        scrProblem = new javax.swing.JScrollPane();
        problemTable = new javax.swing.JTable();
        pnlProblemBottom = new javax.swing.JPanel();
        lblNewStatus = new javax.swing.JLabel();
        cboStatus = new javax.swing.JComboBox<>();
        btnUpdateStatus = new javax.swing.JButton();
        pnlReport = new javax.swing.JPanel();
        pnlReportTop = new javax.swing.JPanel();
        lblKeyword = new javax.swing.JLabel();
        txtReportKeyword = new javax.swing.JTextField();
        btnGenerate = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        scrReport = new javax.swing.JScrollPane();
        txtReport = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("SDAMS - Facilities Officer");
        setPreferredSize(new java.awt.Dimension(820, 640));

        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblWho.setText("  Facilities Officer");
        pnlHeader.add(lblWho, java.awt.BorderLayout.WEST);

        btnLogout.setText("Log out");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        pnlHeader.add(btnLogout, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        tabs.addChangeListener(this::tabsStateChanged);

        pnlEquipment.setLayout(new java.awt.BorderLayout());

        pnlSearchRow.setLayout(new java.awt.BorderLayout());

        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblSearch.setText("Search (ID or name):");
        pnlSearch.add(lblSearch);

        txtSearch.setColumns(20);
        pnlSearch.add(txtSearch);

        lblCategory.setText("Category:");
        pnlSearch.add(lblCategory);

        cboCategoryFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All" }));
        cboCategoryFilter.addActionListener(this::cboCategoryFilterActionPerformed);
        pnlSearch.add(cboCategoryFilter);

        pnlSearchRow.add(pnlSearch, java.awt.BorderLayout.WEST);

        pnlLowStock.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnCheckLowStock.setText("Check Low Stock");
        btnCheckLowStock.addActionListener(this::btnCheckLowStockActionPerformed);
        pnlLowStock.add(btnCheckLowStock);

        pnlSearchRow.add(pnlLowStock, java.awt.BorderLayout.EAST);

        pnlEquipment.add(pnlSearchRow, java.awt.BorderLayout.NORTH);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Name", "Category", "Quantity", "Remark", "Minimum Stock"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrEquipment.setViewportView(table);

        pnlEquipment.add(scrEquipment, java.awt.BorderLayout.CENTER);

        pnlBottom.setLayout(new java.awt.BorderLayout());

        pnlForm.setLayout(new java.awt.GridLayout(6, 2, 5, 5));

        lblID.setText("Equipment ID:");
        pnlForm.add(lblID);

        txtID.setEditable(false);
        txtID.setText("(auto-generated)");
        pnlForm.add(txtID);

        lblName.setText("Name:");
        pnlForm.add(lblName);
        pnlForm.add(txtName);

        lblCategoryField.setText("Category:");
        pnlForm.add(lblCategoryField);
        pnlForm.add(txtCategory);

        lblQuantity.setText("Quantity:");
        pnlForm.add(lblQuantity);
        pnlForm.add(txtQuantity);

        lblRemark.setText("Remark:");
        pnlForm.add(lblRemark);
        pnlForm.add(txtRemark);

        lblMinStock.setText("Minimum Stock:");
        pnlForm.add(lblMinStock);
        pnlForm.add(txtMinStock);

        pnlBottom.add(pnlForm, java.awt.BorderLayout.CENTER);

        btnAdd.setText("Add");
        btnAdd.addActionListener(this::btnAddActionPerformed);
        pnlButtons.add(btnAdd);

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);
        pnlButtons.add(btnUpdate);

        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);
        pnlButtons.add(btnDelete);

        btnClear.setText("Clear");
        btnClear.addActionListener(this::btnClearActionPerformed);
        pnlButtons.add(btnClear);

        pnlBottom.add(pnlButtons, java.awt.BorderLayout.SOUTH);

        pnlEquipment.add(pnlBottom, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Equipment", pnlEquipment);

        pnlProblem.setLayout(new java.awt.BorderLayout());

        pnlProblemTop.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblProblemSearch.setText("Search (ID or description):");
        pnlProblemTop.add(lblProblemSearch);

        txtProblemSearch.setColumns(20);
        pnlProblemTop.add(txtProblemSearch);

        lblStatusFilter.setText("Status:");
        pnlProblemTop.add(lblStatusFilter);

        cboStatusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "REPORTED", "IN PROGRESS", "RESOLVED" }));
        cboStatusFilter.addActionListener(this::cboStatusFilterActionPerformed);
        pnlProblemTop.add(cboStatusFilter);

        pnlProblem.add(pnlProblemTop, java.awt.BorderLayout.NORTH);

        problemTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Description", "Date", "Reporter", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrProblem.setViewportView(problemTable);

        pnlProblem.add(scrProblem, java.awt.BorderLayout.CENTER);

        lblNewStatus.setText("New status:");
        pnlProblemBottom.add(lblNewStatus);

        cboStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "REPORTED", "IN PROGRESS", "RESOLVED" }));
        pnlProblemBottom.add(cboStatus);

        btnUpdateStatus.setText("Update Status");
        btnUpdateStatus.addActionListener(this::btnUpdateStatusActionPerformed);
        pnlProblemBottom.add(btnUpdateStatus);

        pnlProblem.add(pnlProblemBottom, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Facilities Problem", pnlProblem);

        pnlReport.setLayout(new java.awt.BorderLayout());

        pnlReportTop.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblKeyword.setText("Keyword(s) (ID or name, separate with comma):");
        pnlReportTop.add(lblKeyword);

        txtReportKeyword.setColumns(20);
        pnlReportTop.add(txtReportKeyword);

        btnGenerate.setText("Generate");
        btnGenerate.addActionListener(this::btnGenerateActionPerformed);
        pnlReportTop.add(btnGenerate);

        btnShowAll.setText("Show All");
        btnShowAll.addActionListener(this::btnShowAllActionPerformed);
        pnlReportTop.add(btnShowAll);

        pnlReport.add(pnlReportTop, java.awt.BorderLayout.NORTH);

        txtReport.setEditable(false);
        txtReport.setFont(new java.awt.Font("Monospaced", 0, 13)); // NOI18N
        scrReport.setViewportView(txtReport);

        pnlReport.add(scrReport, java.awt.BorderLayout.CENTER);

        tabs.addTab("Stock Report", pnlReport);

        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void tabsStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabsStateChanged
        if (tabs.getSelectedIndex() == 2) {
            showAllReport();
        }
    }//GEN-LAST:event_tabsStateChanged

    private void cboCategoryFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCategoryFilterActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_cboCategoryFilterActionPerformed

    private void btnCheckLowStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckLowStockActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnCheckLowStockActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnClearActionPerformed

    private void cboStatusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboStatusFilterActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_cboStatusFilterActionPerformed

    private void btnUpdateStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateStatusActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnUpdateStatusActionPerformed

    private void btnGenerateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnGenerateActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        handleAction(evt.getSource());
    }//GEN-LAST:event_btnShowAllActionPerformed

    private void handleAction(Object source) {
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

    private void searchChanged(DocumentEvent e) {
        if (e.getDocument() == txtProblemSearch.getDocument()) {
            refreshProblemTable();
        } else {
            refreshTable();
        }
    }

    private void tableSelectionChanged(ListSelectionEvent e) {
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
        if (inventory == null || tableModel == null) {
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
            String keyword = txtProblemSearch.getText();
            String selectedStatus = "All";
            if (cboStatusFilter.getSelectedItem() != null) {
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

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FacilitiesOfficerFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnCheckLowStock;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnGenerate;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnUpdateStatus;
    private javax.swing.JComboBox<String> cboCategoryFilter;
    private javax.swing.JComboBox<String> cboStatus;
    private javax.swing.JComboBox<String> cboStatusFilter;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblCategoryField;
    private javax.swing.JLabel lblID;
    private javax.swing.JLabel lblKeyword;
    private javax.swing.JLabel lblMinStock;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblNewStatus;
    private javax.swing.JLabel lblProblemSearch;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblRemark;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatusFilter;
    private javax.swing.JLabel lblWho;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlEquipment;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlLowStock;
    private javax.swing.JPanel pnlProblem;
    private javax.swing.JPanel pnlProblemBottom;
    private javax.swing.JPanel pnlProblemTop;
    private javax.swing.JPanel pnlReport;
    private javax.swing.JPanel pnlReportTop;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlSearchRow;
    private javax.swing.JTable problemTable;
    private javax.swing.JScrollPane scrEquipment;
    private javax.swing.JScrollPane scrProblem;
    private javax.swing.JScrollPane scrReport;
    private javax.swing.JTable table;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTextField txtCategory;
    private javax.swing.JTextField txtID;
    private javax.swing.JTextField txtMinStock;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtProblemSearch;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtRemark;
    private javax.swing.JTextArea txtReport;
    private javax.swing.JTextField txtReportKeyword;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
