package oodja.self_defense_academy;

import java.io.IOException;
import java.util.List;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
/**
 *
 * @author Shafqat Abishai
 */
public class AdminDashboard extends javax.swing.JFrame {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminDashboard.class.getName());

    //to Create new form AdminDashboard
    public AdminDashboard() {
        initComponents();
        loadStaffTable("", "All Roles");
        loadStudentTable("", "All Disciplines");
        loadPaymentTable();
    }

    //All Tables (Staff, Student and Payment in my 3 panels)
    private void loadStaffTable(String keyword, String roleFilter) {
        DefaultTableModel model = (DefaultTableModel) tblStaff.getModel();
        model.setRowCount(0);

        try {
            List<String[]> list = employeeDAO.getAll();
            String searchLower = keyword.toLowerCase();

            for (String[] row : list) {
                if (row.length < 6) {
                    continue; // skips broken or empty lines
                }
                boolean matchesKeyword = keyword.isEmpty()
                        || row[0].toLowerCase().contains(searchLower)
                        || row[1].toLowerCase().contains(searchLower)
                        || row[2].toLowerCase().contains(searchLower);

                boolean matchesRole = roleFilter.equals("All Roles")
                        || row[5].equalsIgnoreCase(roleFilter);

                if (matchesKeyword && matchesRole) {
                    model.addRow(new Object[]{row[0], row[1], row[2], row[3], row[4], row[5]});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudentTable(String keyword, String disciplineFilter) {
        DefaultTableModel model = (DefaultTableModel) tblStudent.getModel();
        model.setRowCount(0);
        try {
            List<String[]> list = studentDAO.getAll();
            String searchLower = keyword.toLowerCase();

            for (String[] row : list) {
                if (row.length < 8) {
                    continue;
                }

                String discipline = disciplineOf(row);
                boolean matchesKeyword = keyword.isEmpty()
                        || row[0].toLowerCase().contains(searchLower)
                        || row[1].toLowerCase().contains(searchLower)
                        || row[2].toLowerCase().contains(searchLower)
                        || discipline.toLowerCase().contains(searchLower);

                boolean matchesDiscipline = disciplineFilter.equals("All Disciplines")
                        || discipline.equalsIgnoreCase(disciplineFilter);

                if (matchesKeyword && matchesDiscipline) {
                    model.addRow(new Object[]{row[0], row[1], row[2], row[3], row[4], discipline, row[6]});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPaymentTable() {
        DefaultTableModel model = (DefaultTableModel) tblPayment.getModel();
        model.setRowCount(0);

        String keyword = txtPaymentSearch.getText().trim().toLowerCase();
        boolean showPending = chkPending.isSelected();
        boolean showPaid = chkPaid.isSelected();
        double total = 0.0;

        try {
            List<String[]> list = paymentDAO.getAll();
            for (String[] row : list) {
                if (row.length < 8) {
                    continue;
                }

                boolean matchesKeyword = keyword.isEmpty()
                        || row[0].toLowerCase().contains(keyword)
                        || row[1].toLowerCase().contains(keyword)
                        || row[6].toLowerCase().contains(keyword);

                String status = row[4].trim();
                boolean matchesStatus = (!showPending && !showPaid)
                        || (showPending && status.equalsIgnoreCase("Pending"))
                        || (showPaid && status.equalsIgnoreCase("Paid"));

                if (matchesKeyword && matchesStatus) {
                    model.addRow(new Object[]{row[0], row[6], row[1], row[7], row[3], row[2], row[4]});
                    try {
                        total += Double.parseDouble(row[2].trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            lblTotalRevenue.setText(String.format("Total Amount: RM %.2f", total));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading payments: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    // Student.txt: SID|name|email|address|phone_num|role|date_registered|password|discipline
    // The role column is always "Student"; the discipline is the extra last column.
    private static String disciplineOf(String[] row) {
        return row.length > 8 ? row[8].trim() : "";
    }

    // Roles this screen may create/edit. Administrators and the Manager are handled by the Manager.
    private boolean isEditableStaffRole(String role) {
        for (int i = 0; i < cmbStaffRole.getItemCount(); i++) {
            if (cmbStaffRole.getItemAt(i).equalsIgnoreCase(role == null ? "" : role.trim())) {
                return true;
            }
        }
        return false;
    }

    // Shared checks for staff and students. Shows the error and returns false if something is wrong.
   private boolean checkPerson(String name, String email, String address, String phone, String pass, boolean passRequired) {
    if (name.isEmpty() || email.isEmpty() || address.isEmpty() || phone.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Name, email, address and phone cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    if (passRequired && pass.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    if (name.contains("|") || email.contains("|") || address.contains("|") || phone.contains("|") || pass.contains("|")) {
        JOptionPane.showMessageDialog(this, "Fields cannot contain the | character.", "Validation Error", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
        JOptionPane.showMessageDialog(this, "Please enter a valid email (e.g. name@mail.com).", "Validation Error", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    String digitsOnly = phone.replaceAll("[\\s-]", "");
    if (!digitsOnly.matches("\\d{9,12}")) {
        JOptionPane.showMessageDialog(this, "Please enter a valid phone number (9-12 digits, e.g. 012-3456789).", "Validation Error", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    return true;
}

    // true if another record (not ownId) in the file already uses this email
    private static boolean emailTaken(BaseDAO dao, String email, String ownId) throws IOException {
        for (String[] r : dao.getAll()) {
            if (r.length > 2 && r[2].trim().equalsIgnoreCase(email.trim())
                    && (ownId == null || !r[0].trim().equalsIgnoreCase(ownId))) {
                return true;
            }
        }
        return false;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        ManageStaff = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtStaffSearch = new javax.swing.JTextField();
        cmbStaffFilterRole = new javax.swing.JComboBox<>();
        btnStaffSearch = new javax.swing.JButton();
        btnStaffReset = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtStaffId = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtStaffName = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbStaffRole = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtStaffEmail = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtStaffPhone = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtStaffPassword = new javax.swing.JTextField();
        btnStaffAdd = new javax.swing.JButton();
        btnStaffView = new javax.swing.JButton();
        btnStaffUpdate = new javax.swing.JButton();
        btnStaffDelete = new javax.swing.JButton();
        btnStaffClear = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        jLabel16 = new javax.swing.JLabel();
        txtStaffAddress = new javax.swing.JTextField();
        ManageStudents = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtStudentId = new javax.swing.JTextField();
        txtStudentName = new javax.swing.JTextField();
        txtStudentEmail = new javax.swing.JTextField();
        txtStudentPhone = new javax.swing.JTextField();
        txtStudentPassword = new javax.swing.JTextField();
        cmbStudentDiscipline = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStudent = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        txtStudentSearch = new javax.swing.JTextField();
        cmbStudentFilterDiscipline = new javax.swing.JComboBox<>();
        btnStudentSearch = new javax.swing.JButton();
        btnStudentReset = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        btnStudentDelete = new javax.swing.JButton();
        btnStudentView = new javax.swing.JButton();
        btnStudentClear = new javax.swing.JButton();
        btnStudentAdd = new javax.swing.JButton();
        btnStudentUpdate = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        txtStudentAddress = new javax.swing.JTextField();
        PaymentRecords = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        txtPaymentSearch = new javax.swing.JTextField();
        chkPaid = new javax.swing.JCheckBox();
        chkPending = new javax.swing.JCheckBox();
        btnPaymentSearch = new javax.swing.JButton();
        btnPaymentReset = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPayment = new javax.swing.JTable();
        lblTotalRevenue = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblWelcome = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jLabel1.setText("Search:");

        cmbStaffFilterRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Roles", "Instructor", "Facilities Officer", "Attendance Officer" }));

        btnStaffSearch.setText("Search");
        btnStaffSearch.addActionListener(this::btnStaffSearchActionPerformed);

        btnStaffReset.setText("Reset");
        btnStaffReset.addActionListener(this::btnStaffResetActionPerformed);

        jLabel2.setText("Staff ID:");

        jLabel3.setText("Full Name:");

        jLabel4.setText("Role:");

        cmbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Instructor", "Facilities Officer", "Attendance Officer" }));

        jLabel5.setText("Email:");

        jLabel6.setText("Phone:");

        jLabel7.setText("Password:");

        btnStaffAdd.setText("Add");
        btnStaffAdd.addActionListener(this::btnStaffAddActionPerformed);

        btnStaffView.setText("View");
        btnStaffView.addActionListener(this::btnStaffViewActionPerformed);

        btnStaffUpdate.setText("Update");
        btnStaffUpdate.addActionListener(this::btnStaffUpdateActionPerformed);

        btnStaffDelete.setText("Delete");
        btnStaffDelete.addActionListener(this::btnStaffDeleteActionPerformed);

        btnStaffClear.setText("Clear");
        btnStaffClear.addActionListener(this::btnStaffClearActionPerformed);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Staff ID", "Full Name", "Email", "Address", "Phone", "Role"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblStaff);

        jLabel16.setText("Address:");

        javax.swing.GroupLayout ManageStaffLayout = new javax.swing.GroupLayout(ManageStaff);
        ManageStaff.setLayout(ManageStaffLayout);
        ManageStaffLayout.setHorizontalGroup(
            ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ManageStaffLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ManageStaffLayout.createSequentialGroup()
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtStaffName, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, ManageStaffLayout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(cmbStaffRole, 0, 156, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, ManageStaffLayout.createSequentialGroup()
                                    .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtStaffId, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 577, Short.MAX_VALUE)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(ManageStaffLayout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(40, 40, 40)
                                .addComponent(cmbStaffFilterRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(ManageStaffLayout.createSequentialGroup()
                                .addComponent(btnStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(119, 119, 119)
                                .addComponent(btnStaffReset, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(72, 72, 72))))
                    .addGroup(ManageStaffLayout.createSequentialGroup()
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(ManageStaffLayout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(btnStaffAdd)
                                .addGap(39, 39, 39)
                                .addComponent(btnStaffView)
                                .addGap(41, 41, 41)
                                .addComponent(btnStaffUpdate)
                                .addGap(31, 31, 31)
                                .addComponent(btnStaffDelete)
                                .addGap(47, 47, 47)
                                .addComponent(btnStaffClear))
                            .addGroup(ManageStaffLayout.createSequentialGroup()
                                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 67, Short.MAX_VALUE)
                                        .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtStaffPhone, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 199, Short.MAX_VALUE)
                                    .addComponent(txtStaffEmail, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtStaffPassword)
                                    .addComponent(txtStaffAddress))))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 721, Short.MAX_VALUE)))
                .addGap(29, 29, 29))
        );

        ManageStaffLayout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnStaffAdd, btnStaffClear, btnStaffDelete, btnStaffUpdate, btnStaffView});

        ManageStaffLayout.setVerticalGroup(
            ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ManageStaffLayout.createSequentialGroup()
                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ManageStaffLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(ManageStaffLayout.createSequentialGroup()
                                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel2)
                                    .addComponent(txtStaffId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtStaffName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel1)
                                .addComponent(txtStaffSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbStaffFilterRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(27, 27, 27)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(cmbStaffRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(ManageStaffLayout.createSequentialGroup()
                        .addGap(94, 94, 94)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnStaffReset)
                            .addComponent(btnStaffSearch))))
                .addGap(21, 21, 21)
                .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ManageStaffLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 387, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(ManageStaffLayout.createSequentialGroup()
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtStaffEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(27, 27, 27)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtStaffPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(34, 34, 34)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtStaffPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(23, 23, 23)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel16)
                            .addComponent(txtStaffAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(ManageStaffLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnStaffAdd)
                            .addComponent(btnStaffView)
                            .addComponent(btnStaffUpdate)
                            .addComponent(btnStaffDelete)
                            .addComponent(btnStaffClear))
                        .addGap(33, 33, 33)))
                .addGap(16, 16, 16))
        );

        ManageStaffLayout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btnStaffAdd, btnStaffClear, btnStaffDelete, btnStaffUpdate, btnStaffView});

        jTabbedPane1.addTab("Manage Staff", ManageStaff);

        jLabel8.setText("Student ID:");

        jLabel9.setText("Full Name:");

        jLabel10.setText("Discipline:");

        jLabel11.setText("Email:");

        jLabel12.setText("Phone:");

        jLabel13.setText("Password:");

        cmbStudentDiscipline.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Karate", "Judo", "Taekwondo", "MMA" }));

        tblStudent.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Student ID", "Full Name", "Email", "Address", "Phone", "Discipline", "Date_Registered"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblStudent);

        jLabel14.setText("Search:");

        cmbStudentFilterDiscipline.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Disciplines", "Karate", "Judo", "Taekwondo", "MMA" }));

        btnStudentSearch.setText("Search");
        btnStudentSearch.addActionListener(this::btnStudentSearchActionPerformed);

        btnStudentReset.setText("Reset");
        btnStudentReset.addActionListener(this::btnStudentResetActionPerformed);

        btnStudentDelete.setText("Delete");
        btnStudentDelete.addActionListener(this::btnStudentDeleteActionPerformed);

        btnStudentView.setText("View");
        btnStudentView.addActionListener(this::btnStudentViewActionPerformed);

        btnStudentClear.setText("Clear");
        btnStudentClear.addActionListener(this::btnStudentClearActionPerformed);

        btnStudentAdd.setText("Add");
        btnStudentAdd.addActionListener(this::btnStudentAddActionPerformed);

        btnStudentUpdate.setText("Update");
        btnStudentUpdate.addActionListener(this::btnStudentUpdateActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnStudentAdd)
                .addGap(18, 18, 18)
                .addComponent(btnStudentView)
                .addGap(18, 18, 18)
                .addComponent(btnStudentUpdate)
                .addGap(36, 36, 36)
                .addComponent(btnStudentDelete)
                .addGap(18, 18, 18)
                .addComponent(btnStudentClear)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStudentAdd)
                    .addComponent(btnStudentView)
                    .addComponent(btnStudentUpdate)
                    .addComponent(btnStudentDelete)
                    .addComponent(btnStudentClear))
                .addContainerGap())
        );

        jLabel17.setText("Address:");

        javax.swing.GroupLayout ManageStudentsLayout = new javax.swing.GroupLayout(ManageStudents);
        ManageStudents.setLayout(ManageStudentsLayout);
        ManageStudentsLayout.setHorizontalGroup(
            ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ManageStudentsLayout.createSequentialGroup()
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ManageStudentsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(ManageStudentsLayout.createSequentialGroup()
                                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 72, Short.MAX_VALUE)
                                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtStudentName)
                            .addComponent(cmbStudentDiscipline, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtStudentAddress)
                            .addComponent(txtStudentPhone)
                            .addComponent(txtStudentPassword)
                            .addGroup(ManageStudentsLayout.createSequentialGroup()
                                .addComponent(txtStudentEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(txtStudentId))
                        .addGap(254, 254, 254))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ManageStudentsLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)))
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(ManageStudentsLayout.createSequentialGroup()
                        .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(ManageStudentsLayout.createSequentialGroup()
                                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(15, 15, 15)
                        .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbStudentFilterDiscipline, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ManageStudentsLayout.createSequentialGroup()
                                .addComponent(btnStudentReset, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(17, 17, 17))))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 777, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        ManageStudentsLayout.setVerticalGroup(
            ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ManageStudentsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtStudentId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtStudentName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(cmbStudentDiscipline, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtStudentEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(txtStudentPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtStudentPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(txtStudentAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ManageStudentsLayout.createSequentialGroup()
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(txtStudentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStudentFilterDiscipline, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addGroup(ManageStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStudentSearch)
                    .addComponent(btnStudentReset))
                .addGap(26, 26, 26)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Manage Students", ManageStudents);

        jLabel15.setText("Search:");

        chkPaid.setSelected(true);
        chkPaid.setText("Paid");
        chkPaid.addActionListener(this::chkPaidActionPerformed);

        chkPending.setSelected(true);
        chkPending.setText("Pending");

        btnPaymentSearch.setText("Search");
        btnPaymentSearch.addActionListener(this::btnPaymentSearchActionPerformed);

        btnPaymentReset.setText("Reset");
        btnPaymentReset.addActionListener(this::btnPaymentResetActionPerformed);

        tblPayment.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Payment ID", "Student ID", "Student Name", "Discipline/Class", "Date", "Amount (RM)", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblPayment);

        lblTotalRevenue.setText("Total Amount: RM 0.00");

        javax.swing.GroupLayout PaymentRecordsLayout = new javax.swing.GroupLayout(PaymentRecords);
        PaymentRecords.setLayout(PaymentRecordsLayout);
        PaymentRecordsLayout.setHorizontalGroup(
            PaymentRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PaymentRecordsLayout.createSequentialGroup()
                .addComponent(jScrollPane3)
                .addContainerGap())
            .addGroup(PaymentRecordsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PaymentRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PaymentRecordsLayout.createSequentialGroup()
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(chkPending)
                        .addGap(33, 33, 33)
                        .addComponent(chkPaid)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 510, Short.MAX_VALUE)
                        .addComponent(btnPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(79, 79, 79)
                        .addComponent(btnPaymentReset, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(17, 17, 17))
                    .addGroup(PaymentRecordsLayout.createSequentialGroup()
                        .addComponent(lblTotalRevenue, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        PaymentRecordsLayout.setVerticalGroup(
            PaymentRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PaymentRecordsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PaymentRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PaymentRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel15)
                        .addComponent(txtPaymentSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(chkPending)
                        .addComponent(chkPaid))
                    .addGroup(PaymentRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnPaymentSearch)
                        .addComponent(btnPaymentReset)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(lblTotalRevenue)
                .addGap(29, 29, 29)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Payment Records", PaymentRecords);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        lblWelcome.setText("Welcome Admin");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 579, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jTabbedPane1.getAccessibleContext().setAccessibleName("Manage Staff");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnStaffResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffResetActionPerformed
        txtStaffSearch.setText("");
        cmbStaffFilterRole.setSelectedIndex(0);
        loadStaffTable("", "All Roles");
    }//GEN-LAST:event_btnStaffResetActionPerformed

    private void btnStudentResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentResetActionPerformed
        txtStudentSearch.setText("");
        cmbStudentFilterDiscipline.setSelectedIndex(0);
        loadStudentTable("", "All Disciplines");
    }//GEN-LAST:event_btnStudentResetActionPerformed

    private void btnStudentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentSearchActionPerformed
        loadStudentTable(txtStudentSearch.getText().trim(), (String) cmbStudentFilterDiscipline.getSelectedItem());
    }//GEN-LAST:event_btnStudentSearchActionPerformed

    private void chkPaidActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkPaidActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkPaidActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            new Login().setVisible(true);
            this.dispose();
        }

    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnStaffAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffAddActionPerformed
        String Name = txtStaffName.getText().trim();
        String Email = txtStaffEmail.getText().trim();
        String Phone_Num = txtStaffPhone.getText().trim();
        String Address = txtStaffAddress.getText().trim();
        String Role = cmbStaffRole.getSelectedItem().toString();
        String Pass = txtStaffPassword.getText().trim();

        if (!checkPerson(Name, Email, Address, Phone_Num, Pass, true)) {
            return;
        }
        String row = String.join("|", Name, Email, Address, Phone_Num, Role, Pass);
        try {
            if (emailTaken(employeeDAO, Email, null)) {
                JOptionPane.showMessageDialog(this, "Another staff member already uses " + Email, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            employeeDAO.addNewEntry(row);
            btnStaffClearActionPerformed(evt);
            loadStaffTable("", "All Roles");
            JOptionPane.showMessageDialog(this, "Staff added successfully!");
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnStaffAddActionPerformed

    private void btnStaffViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffViewActionPerformed
        int row = tblStaff.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a staff row first.");
            return;
        }
        String role = String.valueOf(tblStaff.getValueAt(row, 5));
        if (!isEditableStaffRole(role)) {
            JOptionPane.showMessageDialog(this, role + " accounts are managed by the Manager and cannot be edited here.", "Not allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        txtStaffId.setText((String) tblStaff.getValueAt(row, 0));
        txtStaffName.setText((String) tblStaff.getValueAt(row, 1));
        txtStaffEmail.setText((String) tblStaff.getValueAt(row, 2));
        txtStaffAddress.setText((String) tblStaff.getValueAt(row, 3));
        txtStaffPhone.setText((String) tblStaff.getValueAt(row, 4));
        txtStaffPassword.setText("");   // leave blank to keep the current password
        cmbStaffRole.setSelectedItem(role);
    }//GEN-LAST:event_btnStaffViewActionPerformed

    private void btnStaffUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffUpdateActionPerformed
        String id = txtStaffId.getText().trim();
        String Name = txtStaffName.getText().trim();
        String Email = txtStaffEmail.getText().trim();
        String Phone_Num = txtStaffPhone.getText().trim();
        String Address = txtStaffAddress.getText().trim();
        String Role = cmbStaffRole.getSelectedItem().toString();
        String pass = txtStaffPassword.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a staff member and press View first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Password may be left blank: the current one is kept
        if (!checkPerson(Name, Email, Address, Phone_Num, pass, false)) {
            return;
        }
        try {
            String[] old = employeeDAO.getById(id);
            if (old == null || old.length < 6) {
                JOptionPane.showMessageDialog(this, "Staff ID " + id + " not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isEditableStaffRole(old[5])) {
                JOptionPane.showMessageDialog(this, old[5].trim() + " accounts are managed by the Manager and cannot be edited here.", "Not allowed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (emailTaken(employeeDAO, Email, id)) {
                JOptionPane.showMessageDialog(this, "Another staff member already uses " + Email, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pass.isEmpty()) {
                pass = old.length > 6 ? old[6].trim() : "";
            }
            String updatedRow = String.join("|", old[0].trim(), Name, Email, Address, Phone_Num, Role, pass);
            employeeDAO.updateById(id, updatedRow);
            JOptionPane.showMessageDialog(this, "Staff updated successfully.");
            btnStaffClearActionPerformed(evt);
            loadStaffTable("", "All Roles");
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error updating staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnStaffUpdateActionPerformed

    private void btnStaffDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffDeleteActionPerformed
        int row = tblStaff.getSelectedRow();
        String id = (row != -1) ? (String) tblStaff.getValueAt(row, 0) : txtStaffId.getText().trim();
        if (id == null || id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a staff member or enter Staff ID to delete.");
            return;
        }
        try {
            String[] old = employeeDAO.getById(id);
            if (old == null || old.length < 6) {
                JOptionPane.showMessageDialog(this, "Staff ID " + id + " not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isEditableStaffRole(old[5])) {
                JOptionPane.showMessageDialog(this, old[5].trim() + " accounts are managed by the Manager and cannot be deleted here.", "Not allowed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete staff " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            employeeDAO.deleteById(id);
            btnStaffClearActionPerformed(evt);
            loadStaffTable("", "All Roles");
            JOptionPane.showMessageDialog(this, "Staff " + id + " deleted.");
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnStaffDeleteActionPerformed

    private void btnStaffClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffClearActionPerformed
        txtStaffId.setText("");
        txtStaffName.setText("");
        txtStaffEmail.setText("");
        txtStaffPhone.setText("");
        txtStaffPassword.setText("");
        txtStaffAddress.setText("");
        cmbStaffRole.setSelectedIndex(0);

    }//GEN-LAST:event_btnStaffClearActionPerformed

    private void btnStaffSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffSearchActionPerformed
        loadStaffTable(txtStaffSearch.getText().trim(), (String) cmbStaffFilterRole.getSelectedItem());
    }//GEN-LAST:event_btnStaffSearchActionPerformed

    private void btnPaymentSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentSearchActionPerformed
        loadPaymentTable();
    }//GEN-LAST:event_btnPaymentSearchActionPerformed

    private void btnPaymentResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentResetActionPerformed
        txtPaymentSearch.setText("");
        chkPending.setSelected(true);
        chkPaid.setSelected(true);
        loadPaymentTable();
    }//GEN-LAST:event_btnPaymentResetActionPerformed

    private void btnStudentUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentUpdateActionPerformed
        String id = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String email = txtStudentEmail.getText().trim();
        String phone = txtStudentPhone.getText().trim();
        String pass = txtStudentPassword.getText().trim();
        String discipline = cmbStudentDiscipline.getSelectedItem().toString();
        String address = txtStudentAddress.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a student and press View first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Password may be left blank: the current one is kept
        if (!checkPerson(name, email, address, phone, pass, false)) {
            return;
        }
        try {
            String[] old = studentDAO.getById(id);
            if (old == null || old.length < 8) {
                JOptionPane.showMessageDialog(this, "Student ID " + id + " not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (emailTaken(studentDAO, email, id)) {
                JOptionPane.showMessageDialog(this, "Another student already uses " + email, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pass.isEmpty()) {
                pass = old[7].trim();
            }
            // Keep the role ("Student") and the original registration date
            String updatedRow = String.join("|", old[0].trim(), name, email, address, phone, old[5].trim(), old[6].trim(), pass, discipline);
            studentDAO.updateById(id, updatedRow);
            JOptionPane.showMessageDialog(this, "Student updated successfully.");
            btnStudentClearActionPerformed(evt);
            loadStudentTable("", "All Disciplines");
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnStudentUpdateActionPerformed

    private void btnStudentAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentAddActionPerformed
        String name = txtStudentName.getText().trim();
        String email = txtStudentEmail.getText().trim();
        String phone_Num = txtStudentPhone.getText().trim();
        String address = txtStudentAddress.getText().trim();
        String discipline = cmbStudentDiscipline.getSelectedItem().toString();
        String pass = txtStudentPassword.getText().trim();
        String today = LocalDate.now().toString();

        if (!checkPerson(name, email, address, phone_Num, pass, true)) {
            return;
        }
        String row = String.join("|", name, email, address, phone_Num, "Student", today, pass, discipline);
        try {
            if (emailTaken(studentDAO, email, null)) {
                JOptionPane.showMessageDialog(this, "Another student already uses " + email, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            studentDAO.addNewEntry(row);
            btnStudentClearActionPerformed(evt);
            loadStudentTable("", "All Disciplines");
            JOptionPane.showMessageDialog(this, "Student added successfully!");
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnStudentAddActionPerformed

    private void btnStudentClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentClearActionPerformed
        txtStudentId.setText("");
        txtStudentName.setText("");
        txtStudentEmail.setText("");
        txtStudentPhone.setText("");
        txtStudentPassword.setText("");
        txtStudentAddress.setText("");
        cmbStudentDiscipline.setSelectedIndex(0);
    }//GEN-LAST:event_btnStudentClearActionPerformed

    private void btnStudentViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentViewActionPerformed
        int row = tblStudent.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student row first.");
            return;
        }
        // Table columns: 0 ID, 1 Name, 2 Email, 3 Address, 4 Phone, 5 Discipline, 6 Date
        txtStudentId.setText((String) tblStudent.getValueAt(row, 0));
        txtStudentName.setText((String) tblStudent.getValueAt(row, 1));
        txtStudentEmail.setText((String) tblStudent.getValueAt(row, 2));
        txtStudentAddress.setText((String) tblStudent.getValueAt(row, 3));
        txtStudentPhone.setText((String) tblStudent.getValueAt(row, 4));
        txtStudentPassword.setText("");   // leave blank to keep the current password
        String discipline = String.valueOf(tblStudent.getValueAt(row, 5));
        if (discipline.isBlank()) {
            cmbStudentDiscipline.setSelectedIndex(0);
        } else {
            cmbStudentDiscipline.setSelectedItem(discipline);
        }
    }//GEN-LAST:event_btnStudentViewActionPerformed

    private void btnStudentDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentDeleteActionPerformed
        int row = tblStudent.getSelectedRow();
        String id = (row != -1) ? (String) tblStudent.getValueAt(row, 0) : txtStudentId.getText().trim();
        if (id == null || id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a student or enter Student ID to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete student " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                studentDAO.deleteById(id);
                btnStudentClearActionPerformed(evt);
                loadStudentTable("", "All Disciplines");
                JOptionPane.showMessageDialog(this, "Student " + id + " deleted.");
            } catch (IOException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnStudentDeleteActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new AdminDashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel ManageStaff;
    private javax.swing.JPanel ManageStudents;
    private javax.swing.JPanel PaymentRecords;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPaymentReset;
    private javax.swing.JButton btnPaymentSearch;
    private javax.swing.JButton btnStaffAdd;
    private javax.swing.JButton btnStaffClear;
    private javax.swing.JButton btnStaffDelete;
    private javax.swing.JButton btnStaffReset;
    private javax.swing.JButton btnStaffSearch;
    private javax.swing.JButton btnStaffUpdate;
    private javax.swing.JButton btnStaffView;
    private javax.swing.JButton btnStudentAdd;
    private javax.swing.JButton btnStudentClear;
    private javax.swing.JButton btnStudentDelete;
    private javax.swing.JButton btnStudentReset;
    private javax.swing.JButton btnStudentSearch;
    private javax.swing.JButton btnStudentUpdate;
    private javax.swing.JButton btnStudentView;
    private javax.swing.JCheckBox chkPaid;
    private javax.swing.JCheckBox chkPending;
    private javax.swing.JComboBox<String> cmbStaffFilterRole;
    private javax.swing.JComboBox<String> cmbStaffRole;
    private javax.swing.JComboBox<String> cmbStudentDiscipline;
    private javax.swing.JComboBox<String> cmbStudentFilterDiscipline;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblTotalRevenue;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JTable tblPayment;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTable tblStudent;
    private javax.swing.JTextField txtPaymentSearch;
    private javax.swing.JTextField txtStaffAddress;
    private javax.swing.JTextField txtStaffEmail;
    private javax.swing.JTextField txtStaffId;
    private javax.swing.JTextField txtStaffName;
    private javax.swing.JTextField txtStaffPassword;
    private javax.swing.JTextField txtStaffPhone;
    private javax.swing.JTextField txtStaffSearch;
    private javax.swing.JTextField txtStudentAddress;
    private javax.swing.JTextField txtStudentEmail;
    private javax.swing.JTextField txtStudentId;
    private javax.swing.JTextField txtStudentName;
    private javax.swing.JTextField txtStudentPassword;
    private javax.swing.JTextField txtStudentPhone;
    private javax.swing.JTextField txtStudentSearch;
    // End of variables declaration//GEN-END:variables
}
