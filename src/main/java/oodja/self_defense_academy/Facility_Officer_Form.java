package oodja.self_defense_academy;

import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author divin
 */
//pls capek bgt
public class Facility_Officer_Form extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Facility_Officer_Form.class.getName());

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final FacilityReportDAO reportDAO = new FacilityReportDAO();

    /**
     * Creates new form Facility_Officer_Form
     */
    public Facility_Officer_Form() {
    initComponents();
    btnUpdateReport.addActionListener(this::btnViewReportActionPerformed);
    setLocationRelativeTo(null);
    loadReports(false);
    loadItems(false);
}
        private void openItemWindow(String mode, String[] item) {
        Item window = new Item(this, true);
        window.setData(mode, item);
        window.setLocationRelativeTo(this);
        window.setVisible(true);
        loadItems(false);   
        }
        private void loadItems(boolean showAlert) {
        try {
            String keyword = txtSearchItem.getText();
            boolean byName = btnNameItem.isSelected();
            boolean byQuantity = btnQuantity.isSelected();
            boolean byCategory = btnCategory.isSelected();
 
            List<String[]> rows = equipmentDAO.search(keyword, byName, byQuantity, byCategory);
 
            DefaultTableModel model = (DefaultTableModel) tblItem.getModel();
            model.setRowCount(0);
            for (String[] row : rows) {
                model.addRow(row);
            }
 
            if (rows.isEmpty() && showAlert) {
                JOptionPane.showMessageDialog(this, "Cannnot be found");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + e.getMessage());
        }
    }
 
    private String[] getSelectedItem() {
        int row = tblItem.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return null;
        }
        String[] data = new String[5];
        for (int i = 0; i < 5; i++) {
            data[i] = String.valueOf(tblItem.getValueAt(row, i));
        }
        return data;
    }

    private void loadReports(boolean showAlert) {
        try {
            String keyword = txtSearchIssues.getText().trim().toLowerCase();
            boolean byName = chkNameIssues.isSelected();
            boolean byDate = chkDate.isSelected();
            boolean searchAll = !byName && !byDate;
 
            boolean pending = chkPending.isSelected();
            boolean reviewed = chkReviewed.isSelected();
            boolean approved = chkApproved.isSelected();     
            boolean anyStatusTicked = pending || reviewed || approved;
 
            DefaultTableModel model = (DefaultTableModel) tblIssues.getModel();
            model.setRowCount(0);
 
            for (String[] r : reportDAO.getAll()) {
                if (r.length < 6) continue;                    
                String status = r[5].trim();
 
                if (anyStatusTicked) {
                    boolean statusOk = (pending && status.equalsIgnoreCase("Pending"))
                            || (reviewed && status.equalsIgnoreCase("Reviewed"))
                            || (approved && status.equalsIgnoreCase("Solved"));
                    if (!statusOk) continue;
                }
                String facilityName = reportDAO.SearchFacilityNameById(r[1]);
                if (facilityName == null) facilityName = r[1];
 
                boolean match = keyword.isEmpty();
                if ((byName || searchAll) && facilityName.toLowerCase().contains(keyword)) match = true;
                if ((byDate || searchAll) && r[2].toLowerCase().contains(keyword)) match = true;
                if (searchAll && (r[0].toLowerCase().contains(keyword) || r[3].toLowerCase().contains(keyword))) match = true;
                if (!match) continue;
 
                model.addRow(new String[]{r[0], facilityName, r[2], r[3], status});
            }
 
            if (model.getRowCount() == 0 && showAlert) {
                JOptionPane.showMessageDialog(this, "Cannot be found");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + e.getMessage());
        }
    }
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Main = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        pnlIssues = new javax.swing.JPanel();
        txtSearchIssues = new javax.swing.JTextField();
        btnSearchIssues = new javax.swing.JButton();
        chkNameIssues = new javax.swing.JCheckBox();
        chkDate = new javax.swing.JCheckBox();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblIssues = new javax.swing.JTable();
        btnViewReport = new javax.swing.JButton();
        btnUpdateReport = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        chkPending = new javax.swing.JCheckBox();
        chkReviewed = new javax.swing.JCheckBox();
        chkApproved = new javax.swing.JCheckBox();
        jLabel5 = new javax.swing.JLabel();
        pnlInventory = new javax.swing.JPanel();
        txtSearchItem = new javax.swing.JTextField();
        btnSearchItem = new javax.swing.JButton();
        btnNameItem = new javax.swing.JCheckBox();
        btnQuantity = new javax.swing.JCheckBox();
        btnCategory = new javax.swing.JCheckBox();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblItem = new javax.swing.JTable();
        btnAddItem = new javax.swing.JButton();
        btnUpdateItem = new javax.swing.JButton();
        btnDeleteItem = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        txtSearchIssues.addActionListener(this::txtSearchIssuesActionPerformed);

        btnSearchIssues.setText("Search");
        btnSearchIssues.addActionListener(this::btnSearchIssuesActionPerformed);

        chkNameIssues.setText("Name");
        chkNameIssues.addActionListener(this::chkNameIssuesActionPerformed);

        chkDate.setText("Date");
        chkDate.addActionListener(this::chkDateActionPerformed);

        tblIssues.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "RF_ID", "Facility", "Date", "Category", "Status"
            }
        ));
        tblIssues.setToolTipText("");
        jScrollPane2.setViewportView(tblIssues);

        btnViewReport.setText("View Report");
        btnViewReport.addActionListener(this::btnViewReportActionPerformed);

        btnUpdateReport.setText("Update Report");

        jLabel3.setText("Search :");
        jLabel3.setToolTipText("");

        jLabel4.setText("Filter By:");

        chkPending.setText("Pending");

        chkReviewed.setText("Reviewed");
        chkReviewed.addActionListener(this::chkReviewedActionPerformed);

        chkApproved.setText("Solved");
        chkApproved.addActionListener(this::chkApprovedActionPerformed);

        jLabel5.setText("Status");

        javax.swing.GroupLayout pnlIssuesLayout = new javax.swing.GroupLayout(pnlIssues);
        pnlIssues.setLayout(pnlIssuesLayout);
        pnlIssuesLayout.setHorizontalGroup(
            pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIssuesLayout.createSequentialGroup()
                .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(pnlIssuesLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnViewReport, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUpdateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlIssuesLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 735, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlIssuesLayout.createSequentialGroup()
                                .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlIssuesLayout.createSequentialGroup()
                                        .addComponent(chkPending, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(chkReviewed, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(chkApproved, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(pnlIssuesLayout.createSequentialGroup()
                                        .addComponent(txtSearchIssues, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnSearchIssues, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 58, Short.MAX_VALUE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(chkNameIssues, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(chkDate, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(184, 184, 184)))))))
                .addContainerGap(11, Short.MAX_VALUE))
        );
        pnlIssuesLayout.setVerticalGroup(
            pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIssuesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchIssues, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchIssues)
                    .addComponent(chkNameIssues)
                    .addComponent(chkDate)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkPending)
                    .addComponent(chkReviewed)
                    .addComponent(chkApproved)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlIssuesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnViewReport)
                    .addComponent(btnUpdateReport))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlIssues, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlIssues, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        Main.addTab("Facility Issues", jPanel2);

        txtSearchItem.addActionListener(this::txtSearchItemActionPerformed);

        btnSearchItem.setText("Search");
        btnSearchItem.addActionListener(this::btnSearchItemActionPerformed);

        btnNameItem.setText("Name");
        btnNameItem.addActionListener(this::btnNameItemActionPerformed);

        btnQuantity.setText("Quantity");

        btnCategory.setText("Category");
        btnCategory.addActionListener(this::btnCategoryActionPerformed);

        tblItem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "E_ID", "Name", "Category", "Stock ", "Facility ID"
            }
        ));
        tblItem.setToolTipText("");
        jScrollPane1.setViewportView(tblItem);

        btnAddItem.setText("Add");
        btnAddItem.addActionListener(this::btnAddItemActionPerformed);

        btnUpdateItem.setText("Update");
        btnUpdateItem.addActionListener(this::btnUpdateItemActionPerformed);

        btnDeleteItem.setText("Delete");
        btnDeleteItem.addActionListener(this::btnDeleteItemActionPerformed);

        jLabel1.setText("Search :");
        jLabel1.setToolTipText("");

        jLabel2.setText("Filter By:");

        javax.swing.GroupLayout pnlInventoryLayout = new javax.swing.GroupLayout(pnlInventory);
        pnlInventory.setLayout(pnlInventoryLayout);
        pnlInventoryLayout.setHorizontalGroup(
            pnlInventoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlInventoryLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAddItem, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnUpdateItem, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDeleteItem, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34))
            .addGroup(pnlInventoryLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInventoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 735, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlInventoryLayout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSearchItem, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSearchItem, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnNameItem, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(57, 57, 57)))
                .addContainerGap(68, Short.MAX_VALUE))
        );
        pnlInventoryLayout.setVerticalGroup(
            pnlInventoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInventoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchItem)
                    .addComponent(btnNameItem)
                    .addComponent(btnQuantity)
                    .addComponent(btnCategory)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlInventoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddItem)
                    .addComponent(btnUpdateItem)
                    .addComponent(btnDeleteItem))
                .addContainerGap(41, Short.MAX_VALUE))
        );

        Main.addTab("Equiment Inventory", pnlInventory);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Main)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(Main)
                .addContainerGap())
        );

        Main.getAccessibleContext().setAccessibleName("Equiment");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoryActionPerformed

    }//GEN-LAST:event_btnCategoryActionPerformed

    private void btnNameItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNameItemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnNameItemActionPerformed

    private void btnSearchItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchItemActionPerformed
        loadItems(true);
    }//GEN-LAST:event_btnSearchItemActionPerformed

    private void txtSearchItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchItemActionPerformed
        loadItems(true);
    }//GEN-LAST:event_txtSearchItemActionPerformed

    private void txtSearchIssuesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchIssuesActionPerformed
        loadReports(true);
    }//GEN-LAST:event_txtSearchIssuesActionPerformed

    private void btnSearchIssuesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchIssuesActionPerformed
        loadReports(true);
    }//GEN-LAST:event_btnSearchIssuesActionPerformed

    private void chkNameIssuesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkNameIssuesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkNameIssuesActionPerformed

    private void chkDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkDateActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkDateActionPerformed

    private void chkReviewedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkReviewedActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkReviewedActionPerformed

    private void btnViewReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewReportActionPerformed
        int row = tblIssues.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a report first.");
            return;
        }
        String id = String.valueOf(tblIssues.getValueAt(row, 0));    

        try {
            String[] report = reportDAO.getById(id);               
            if (report == null || report.length < 6) {
                JOptionPane.showMessageDialog(this, "Report not found.");
                return;
            }
            Issue window = new Issue(this, true);
            window.setData(report);
            window.setLocationRelativeTo(this);
            window.setVisible(true);
            loadReports(false);                                      
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + e.getMessage());
        }
    }//GEN-LAST:event_btnViewReportActionPerformed

    private void btnAddItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddItemActionPerformed
         openItemWindow("ADD", null);                  
    
    }//GEN-LAST:event_btnAddItemActionPerformed

    private void btnUpdateItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateItemActionPerformed
           String[] item = getSelectedItem();
        if (item != null) {
            openItemWindow("UPDATE", item);
        }
    }//GEN-LAST:event_btnUpdateItemActionPerformed

    private void btnDeleteItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteItemActionPerformed
        String[] item = getSelectedItem();
        if (item != null) {
            openItemWindow("DELETE", item);
        }
    }//GEN-LAST:event_btnDeleteItemActionPerformed

    private void chkApprovedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkApprovedActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkApprovedActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Facility_Officer_Form().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane Main;
    private javax.swing.JButton btnAddItem;
    private javax.swing.JCheckBox btnCategory;
    private javax.swing.JButton btnDeleteItem;
    private javax.swing.JCheckBox btnNameItem;
    private javax.swing.JCheckBox btnQuantity;
    private javax.swing.JButton btnSearchIssues;
    private javax.swing.JButton btnSearchItem;
    private javax.swing.JButton btnUpdateItem;
    private javax.swing.JButton btnUpdateReport;
    private javax.swing.JButton btnViewReport;
    private javax.swing.JCheckBox chkApproved;
    private javax.swing.JCheckBox chkDate;
    private javax.swing.JCheckBox chkNameIssues;
    private javax.swing.JCheckBox chkPending;
    private javax.swing.JCheckBox chkReviewed;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel pnlInventory;
    private javax.swing.JPanel pnlIssues;
    private javax.swing.JTable tblIssues;
    private javax.swing.JTable tblItem;
    private javax.swing.JTextField txtSearchIssues;
    private javax.swing.JTextField txtSearchItem;
    // End of variables declaration//GEN-END:variables
}
