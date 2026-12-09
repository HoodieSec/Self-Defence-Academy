/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package oodja.self_defense_academy;
import java.io.IOException;
import oodja.self_defense_academy.ClassDAO;
import oodja.self_defense_academy.ScheduleDAO;
import oodja.self_defense_academy.FacilityReportDAO;
import oodja.self_defense_academy.InstructorRatingDAO;
/**
 *
 * @author David Christian
 */
public class Instructor_Home extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Instructor_Home.class.getName());

    // The instructor who is logged in. Other buttons can use this, e.g. currentUser.getEID()
    private instructor currentUser;

    private final ClassDAO classDAO = new ClassDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final FacilityReportDAO reportDAO = new FacilityReportDAO();
    private final InstructorRatingDAO ratingDAO = new InstructorRatingDAO();

    /**
     * Opens the form for the given instructor (call this from Login).
     */
    public Instructor_Home(instructor user) {
        initComponents();          // must come first: it creates the labels
        currentUser = user;
        showUserDetails();
        loadClasses(tblClasses);

        // Row clicks: fill the text fields from the clicked row (needed before Update)
        tblSchedule.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                fillScheduleFields();
            }
        });
        tblReport.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                fillReportFields();
            }
        });

        // Sign Out: close this window and go back to the Login screen
        btnSignOut.addActionListener(evt -> signOut());

        // Status choices must match exactly what ScheduleDAO accepts.
        // (Set here so a wrong list in the designer, e.g. "Finished", can't corrupt Schedule.txt.)
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Scheduled", "Completed", "Cancelled" }));

        // Rating table: column 1 shows the instructor's name, not the EID
        tblRating.getColumnModel().getColumn(1).setHeaderValue("Instructor Name");
    }

    private void signOut() {
        int answer = javax.swing.JOptionPane.showConfirmDialog(this, "Sign out?", "Sign Out", javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        dispose();                       // close the Instructor window
        new Login().setVisible(true);    // open the Login window again
    }

    // Schedule table columns: 0 ID | 1 Class Name | 2 Date | 3 Start | 4 End | 5 Facility (FID) | 6 Status
    private void fillScheduleFields() {
        int row = tblSchedule.getSelectedRow();
        if (row == -1) {
            return;
        }
        txtClass_Name.setText(String.valueOf(tblSchedule.getValueAt(row, 1)));
        txtClassDate.setText(String.valueOf(tblSchedule.getValueAt(row, 2)));
        txtStartClass.setText(String.valueOf(tblSchedule.getValueAt(row, 3)));
        txtClassEnd.setText(String.valueOf(tblSchedule.getValueAt(row, 4)));
        cmbStatus.setSelectedItem(String.valueOf(tblSchedule.getValueAt(row, 6)));

        // The table shows the FID (F4), but the field expects the facility NAME (Boxing Bay)
        txtFaciltyName.setText(facilityNameOf(String.valueOf(tblSchedule.getValueAt(row, 5))));
    }

    // Report table columns: 0 ID | 1 Facility (FID) | 2 Date | 3 Title | 4 Content | 5 Status
    private void fillReportFields() {
        int row = tblReport.getSelectedRow();
        if (row == -1) {
            return;
        }
        txtTitle.setText(String.valueOf(tblReport.getValueAt(row, 3)));
        txtReportContent.setText(String.valueOf(tblReport.getValueAt(row, 4)));

        // FID -> name, so Update can turn it back into the FID with SearchFacilityByName
        txtFacility_name.setText(facilityNameOf(String.valueOf(tblReport.getValueAt(row, 1))));
    }

    // "F4" -> "Boxing Bay". If the name can't be found, show the FID itself.
    private String facilityNameOf(String fid) {
        try {
            String name = reportDAO.SearchFacilityNameById(fid);
            if (name != null) {
                return name;
            }
        } catch (IOException e) {
            // file could not be read: fall back to the FID below
        }
        return fid;
    }

    // "Boxing Bay" -> "F4". Shows an error and returns null if the facility doesn't exist.
    private String facilityIdOrError(String facilityName) throws IOException {
        String fid = reportDAO.SearchFacilityByName(facilityName);
        if (fid == null) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Facility " + facilityName + " does not exist",
                    "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return fid;
    }

    /**
     * Opens the form with a test instructor, so the NetBeans designer and "Run File" still work.
     * E10 is a real instructor in Employee.txt.
     */
    public Instructor_Home() {
        this(new instructor("E10", "Yuji Itadori", "Itadori@mail.com", "12 Tokyou Street", "04655321189", ""));
    }

    // Copies the instructor's attributes into the labels
    private void showUserDetails() {
        lblWelcome.setText("Welcome, " + currentUser.getName());
        lblEID.setText("EID: " + currentUser.getEID());
        lblName.setText("Name: " + currentUser.getName());
    }
    
    private void loadClasses(javax.swing.JTable table){
        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();

            model.setRowCount(0);

            for(String[] row : classDAO.getByInstructor(currentUser.getEID())){
                if (row.length < 8) continue;   // skip broken lines
                model.addRow(new Object[]{
                    row[0],// Class ID
                    row[2],// Class Name
                    currentUser.getName(),// Instructor Name
                    row[3],// Time Start
                    row[4],// Time End
                    row[5],// Number of Students
                    row[6], // Price
                    facilityNameOf(row[7]) });// Facility Name (FID -> name)
            }
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read Classes.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSchedule(javax.swing.JTable table){
        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();

            model.setRowCount(0);

            for(String[] row : scheduleDAO.getByInstructor(currentUser.getEID())){
                if (row.length < 7) {
                    continue;
                }   
                String[] ClassRow = classDAO.getById(row[1]);
                
                String className = row[1];
                if(ClassRow != null){
                    className = ClassRow[2];
                }
                model.addRow(new Object[] {
                    row[0],
                    className,
                    row[2],
                    row[3],
                    row[4],
                    row[5],
                    row[6],
                });
            }
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read Schedule.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadRating(javax.swing.JTable table){
        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();

            model.setRowCount(0);

            // 4 values for the 4 columns: Rating ID | Instructor Name | Rating | Rated By
            for (String[] row : ratingDAO.getByInstructor(currentUser.getEID())){
                if (row.length < 4) continue;   // skip broken lines
                model.addRow(new Object[]{
                    row[0],                  // Rating ID
                    currentUser.getName(),   // Instructor Name
                    row[2],                  // Rating
                    row[3] });               // Rated By (student ID)
            }
            
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read instructor_rating.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadReport(javax.swing.JTable table){
        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();

            model.setRowCount(0);

            for (String[] row : reportDAO.getAll()){
                if (row.length < 6) continue;   // skip broken lines
                model.addRow(new Object[]{
                    row[0],
                    row[1],
                    row[2],
                    row[3],
                    row[4],
                    row[5] });
            }
            
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read facility_report.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        lblEID = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        btnManageClass = new javax.swing.JButton();
        btnManageFacility = new javax.swing.JButton();
        btnManageInstructorRating = new javax.swing.JButton();
        btnSignOut = new javax.swing.JButton();
        pnlContent = new javax.swing.JPanel();
        pnlClasses = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClasses = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        btnClassUpdate = new javax.swing.JButton();
        btnClassAdd = new javax.swing.JButton();
        btnDeleteClass = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel12 = new javax.swing.JLabel();
        txtClassSearch = new javax.swing.JTextField();
        btnClassSearch = new javax.swing.JButton();
        txtClassName = new javax.swing.JTextField();
        txtTimeStart = new javax.swing.JTextField();
        txtStudentNum = new javax.swing.JTextField();
        txtTimeEnd = new javax.swing.JTextField();
        txtFacilityName = new javax.swing.JTextField();
        txtClassPrice = new javax.swing.JTextField();
        btnShowAllClass = new javax.swing.JButton();
        pnlFacilityReport = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        txtSearchReport = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        btnSearchReport = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblReport = new javax.swing.JTable();
        txtReportContent = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        txtFacility_name = new javax.swing.JTextField();
        btnUpdateReport = new javax.swing.JButton();
        btnAddReport = new javax.swing.JButton();
        btnDeleteReport = new javax.swing.JButton();
        btnShowReports = new javax.swing.JButton();
        jLabel42 = new javax.swing.JLabel();
        txtTitle = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        pnlInstructorRating = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        txtRatingSearch = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        btnSearchRating = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRating = new javax.swing.JTable();
        jSeparator3 = new javax.swing.JSeparator();
        btnShowAllRating = new javax.swing.JButton();
        pnlSchedule = new javax.swing.JPanel();
        jLabel33 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblSchedule = new javax.swing.JTable();
        jLabel34 = new javax.swing.JLabel();
        txtSearchSchedule = new javax.swing.JTextField();
        btnSearchSchedule = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        jLabel35 = new javax.swing.JLabel();
        txtClass_Name = new javax.swing.JTextField();
        jLabel36 = new javax.swing.JLabel();
        txtClassDate = new javax.swing.JTextField();
        jLabel37 = new javax.swing.JLabel();
        txtClassEnd = new javax.swing.JTextField();
        jLabel38 = new javax.swing.JLabel();
        txtStartClass = new javax.swing.JTextField();
        txtFaciltyName = new javax.swing.JTextField();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        btnAddNewSchedule = new javax.swing.JButton();
        btnUpdateSchedule = new javax.swing.JButton();
        btnCancelClass = new javax.swing.JButton();
        cmbStatus = new javax.swing.JComboBox<>();
        btnManageSchedule = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(102, 102, 102));

        jLabel1.setFont(new java.awt.Font("Franklin Gothic Demi Cond", 0, 48)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Instructor Dashboard");

        lblWelcome.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        lblWelcome.setText("Welcome, user");

        lblEID.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        lblEID.setText("EID: <placeholder>");

        lblName.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        lblName.setText("Name: <placeholder>");

        jLabel5.setFont(new java.awt.Font("Dubai Medium", 0, 24)); // NOI18N
        jLabel5.setText("Role: Instructor");

        btnManageClass.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnManageClass.setText("Manage Classes");
        btnManageClass.addActionListener(this::btnManageClassActionPerformed);

        btnManageFacility.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnManageFacility.setText("Manage Facilty Report");
        btnManageFacility.addActionListener(this::btnManageFacilityActionPerformed);

        btnManageInstructorRating.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        btnManageInstructorRating.setText("Manage Instructor Rating");
        btnManageInstructorRating.addActionListener(this::btnManageInstructorRatingActionPerformed);

        btnSignOut.setText("Sign Out");
        btnSignOut.setToolTipText("");

        pnlContent.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 3, true));
        pnlContent.setLayout(new java.awt.CardLayout());

        pnlClasses.setMaximumSize(new java.awt.Dimension(2147483647, 2147483647));

        tblClasses.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 5));
        tblClasses.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Class ID", "Class Name", "Instructor Name", "Time Start", "Time End", "Number of Students", "Price", "Facility Name"
            }
        ));
        tblClasses.setRowHeight(36);
        tblClasses.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClassesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClasses);

        jLabel2.setFont(new java.awt.Font("Franklin Gothic Demi Cond", 1, 36)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("CLASS DASHBOARD");

        jLabel4.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel4.setText("Class name");

        jLabel7.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel7.setText("Time Start");

        jLabel8.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel8.setText("Time End");

        jLabel9.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel9.setText("Number of Students");

        jLabel10.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel10.setText("Price");

        jLabel11.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel11.setText("Facility Name");

        btnClassUpdate.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnClassUpdate.setText("Update Class");
        btnClassUpdate.addActionListener(this::btnClassUpdateActionPerformed);

        btnClassAdd.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnClassAdd.setText("Add New Class");
        btnClassAdd.addActionListener(this::btnClassAddActionPerformed);

        btnDeleteClass.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnDeleteClass.setText("Delete Class");
        btnDeleteClass.addActionListener(this::btnDeleteClassActionPerformed);

        jLabel12.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel12.setText("Search: ");

        btnClassSearch.setText("Search");
        btnClassSearch.addActionListener(this::btnClassSearchActionPerformed);

        btnShowAllClass.setText("Show All");
        btnShowAllClass.addActionListener(this::btnShowAllClassActionPerformed);

        javax.swing.GroupLayout pnlClassesLayout = new javax.swing.GroupLayout(pnlClasses);
        pnlClasses.setLayout(pnlClassesLayout);
        pnlClassesLayout.setHorizontalGroup(
            pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClassesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(pnlClassesLayout.createSequentialGroup()
                        .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlClassesLayout.createSequentialGroup()
                                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtClassName, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTimeStart, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtClassPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(114, 114, 114)
                                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtStudentNum, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtFacilityName, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTimeEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(pnlClassesLayout.createSequentialGroup()
                                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(pnlClassesLayout.createSequentialGroup()
                                        .addComponent(jLabel12)
                                        .addGap(4, 4, 4)
                                        .addComponent(txtClassSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnClassSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnShowAllClass, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlClassesLayout.createSequentialGroup()
                                .addComponent(btnClassAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(128, 128, 128)
                                .addComponent(btnClassUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 475, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 154, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(pnlClassesLayout.createSequentialGroup()
                .addGap(154, 154, 154)
                .addComponent(btnDeleteClass, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlClassesLayout.setVerticalGroup(
            pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClassesLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtClassSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClassSearch)
                    .addComponent(btnShowAllClass))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlClassesLayout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtClassName, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtClassPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTimeStart, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlClassesLayout.createSequentialGroup()
                        .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlClassesLayout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTimeEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(39, 39, 39))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlClassesLayout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(9, 9, 9)))
                        .addComponent(txtStudentNum, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFacilityName, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlClassesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnClassAdd)
                    .addComponent(btnClassUpdate))
                .addGap(18, 18, 18)
                .addComponent(btnDeleteClass)
                .addContainerGap(86, Short.MAX_VALUE))
        );

        pnlContent.add(pnlClasses, "classes");

        pnlFacilityReport.setMaximumSize(new java.awt.Dimension(2147483647, 2147483647));
        pnlFacilityReport.setPreferredSize(new java.awt.Dimension(965, 769));

        jLabel13.setFont(new java.awt.Font("Franklin Gothic Demi Cond", 1, 36)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Facility Report Dashboard");

        jLabel14.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel14.setText("Search: ");

        btnSearchReport.setText("Search");
        btnSearchReport.addActionListener(this::btnSearchReportActionPerformed);

        tblReport.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 5));
        tblReport.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Report ID", "Facilty Name", "Date", "Title", "Content", "Status"
            }
        ));
        tblReport.setRowHeight(36);
        jScrollPane2.setViewportView(tblReport);

        jLabel18.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel18.setText("Content");

        btnUpdateReport.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnUpdateReport.setText("Update Report");
        btnUpdateReport.addActionListener(this::btnUpdateReportActionPerformed);

        btnAddReport.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnAddReport.setText("Add New Report");
        btnAddReport.addActionListener(this::btnAddReportActionPerformed);

        btnDeleteReport.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnDeleteReport.setText("Delete Report");
        btnDeleteReport.addActionListener(this::btnDeleteReportActionPerformed);

        btnShowReports.setText("show all");
        btnShowReports.addActionListener(this::btnShowReportsActionPerformed);

        jLabel42.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel42.setText("Title:");

        jLabel19.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        jLabel19.setText("Facility Name");

        javax.swing.GroupLayout pnlFacilityReportLayout = new javax.swing.GroupLayout(pnlFacilityReport);
        pnlFacilityReport.setLayout(pnlFacilityReportLayout);
        pnlFacilityReportLayout.setHorizontalGroup(
            pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2)
                            .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addGap(4, 4, 4)
                                .addComponent(txtSearchReport, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnSearchReport, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnShowReports, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 161, Short.MAX_VALUE))))
                    .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                        .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                                .addGap(247, 247, 247)
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtFacility_name, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnAddReport, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnUpdateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnDeleteReport, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(40, 40, 40)
                                .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtReportContent, javax.swing.GroupLayout.PREFERRED_SIZE, 685, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlFacilityReportLayout.setVerticalGroup(
            pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(txtSearchReport, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchReport)
                    .addComponent(btnShowReports))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFacilityReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFacilityReportLayout.createSequentialGroup()
                        .addComponent(txtFacility_name, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(3, 3, 3)
                        .addComponent(txtTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnAddReport)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUpdateReport)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnDeleteReport))
                    .addComponent(txtReportContent, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(132, Short.MAX_VALUE))
        );

        pnlContent.add(pnlFacilityReport, "facility_report");

        jLabel23.setFont(new java.awt.Font("Franklin Gothic Demi Cond", 1, 36)); // NOI18N
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Instructor Rating Dashboard");

        jLabel24.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel24.setText("Search: ");

        btnSearchRating.setText("Search");
        btnSearchRating.addActionListener(this::btnSearchRatingActionPerformed);

        tblRating.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 5));
        tblRating.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Rating ID", "Instructor ID", "Rating", "Rated By"
            }
        ));
        tblRating.setRowHeight(36);
        jScrollPane3.setViewportView(tblRating);

        btnShowAllRating.setText("Show All");
        btnShowAllRating.addActionListener(this::btnShowAllRatingActionPerformed);

        javax.swing.GroupLayout pnlInstructorRatingLayout = new javax.swing.GroupLayout(pnlInstructorRating);
        pnlInstructorRating.setLayout(pnlInstructorRatingLayout);
        pnlInstructorRatingLayout.setHorizontalGroup(
            pnlInstructorRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInstructorRatingLayout.createSequentialGroup()
                .addGap(181, 181, 181)
                .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 434, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlInstructorRatingLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInstructorRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addGroup(pnlInstructorRatingLayout.createSequentialGroup()
                        .addComponent(jLabel24)
                        .addGap(4, 4, 4)
                        .addComponent(txtRatingSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSearchRating, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnShowAllRating, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jSeparator3, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
        );
        pnlInstructorRatingLayout.setVerticalGroup(
            pnlInstructorRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInstructorRatingLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlInstructorRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(txtRatingSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchRating)
                    .addComponent(btnShowAllRating))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 307, Short.MAX_VALUE)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(114, 114, 114))
        );

        pnlContent.add(pnlInstructorRating, "instructor_rating");

        jLabel33.setFont(new java.awt.Font("Franklin Gothic Demi Cond", 1, 24)); // NOI18N
        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel33.setText("SCHEDULE MANAGER");

        tblSchedule.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Schedule_ID", "Class Name", "Date", "Time start", "Time End", "Facility", "status"
            }
        ));
        jScrollPane4.setViewportView(tblSchedule);

        jLabel34.setFont(new java.awt.Font("Dubai", 0, 18)); // NOI18N
        jLabel34.setText("Search: ");

        btnSearchSchedule.setText("Search");
        btnSearchSchedule.addActionListener(this::btnSearchScheduleActionPerformed);

        btnShowAll.setText("Show All");
        btnShowAll.addActionListener(this::btnShowAllActionPerformed);

        jLabel35.setFont(new java.awt.Font("Dubai", 1, 18)); // NOI18N
        jLabel35.setText("Class name:");

        jLabel36.setFont(new java.awt.Font("Dubai", 1, 18)); // NOI18N
        jLabel36.setText("Date:");

        jLabel37.setFont(new java.awt.Font("Dubai", 1, 18)); // NOI18N
        jLabel37.setText("Time End:");

        jLabel38.setFont(new java.awt.Font("Dubai", 1, 18)); // NOI18N
        jLabel38.setText("Time Start:");

        jLabel39.setFont(new java.awt.Font("Dubai", 1, 18)); // NOI18N
        jLabel39.setText("Status:");

        jLabel40.setFont(new java.awt.Font("Dubai", 1, 18)); // NOI18N
        jLabel40.setText("Facility:");

        btnAddNewSchedule.setText("Add New");
        btnAddNewSchedule.addActionListener(this::btnAddNewScheduleActionPerformed);

        btnUpdateSchedule.setText("Update Schedule");
        btnUpdateSchedule.addActionListener(this::btnUpdateScheduleActionPerformed);

        btnCancelClass.setText("Cancell Class");
        btnCancelClass.addActionListener(this::btnCancelClassActionPerformed);

        cmbStatus.setFont(new java.awt.Font("Dialog", 1, 11)); // NOI18N
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Scheduled", "Finished", "Cancelled", " " }));

        javax.swing.GroupLayout pnlScheduleLayout = new javax.swing.GroupLayout(pnlSchedule);
        pnlSchedule.setLayout(pnlScheduleLayout);
        pnlScheduleLayout.setHorizontalGroup(
            pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlScheduleLayout.createSequentialGroup()
                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane4))
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlScheduleLayout.createSequentialGroup()
                                .addGap(331, 331, 331)
                                .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 298, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlScheduleLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel34)
                                .addGap(2, 2, 2)
                                .addComponent(txtSearchSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 377, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(28, 28, 28)
                                .addComponent(btnSearchSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnShowAll, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlScheduleLayout.createSequentialGroup()
                                .addGap(284, 284, 284)
                                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtClass_Name, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtStartClass, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtFaciltyName, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(54, 54, 54)
                                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtClassEnd, javax.swing.GroupLayout.DEFAULT_SIZE, 162, Short.MAX_VALUE)
                                    .addComponent(jLabel39, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtClassDate, javax.swing.GroupLayout.DEFAULT_SIZE, 162, Short.MAX_VALUE)
                                    .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(pnlScheduleLayout.createSequentialGroup()
                                .addGap(172, 172, 172)
                                .addComponent(btnAddNewSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(222, 222, 222)
                                .addComponent(btnUpdateSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 189, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(pnlScheduleLayout.createSequentialGroup()
                .addGap(378, 378, 378)
                .addComponent(btnCancelClass, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlScheduleLayout.setVerticalGroup(
            pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlScheduleLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtSearchSchedule)
                    .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel34)
                        .addComponent(btnSearchSchedule)
                        .addComponent(btnShowAll)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 294, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addComponent(jLabel35)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtClass_Name, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addComponent(jLabel36)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtClassDate, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addComponent(jLabel38)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtStartClass, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addComponent(jLabel37)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtClassEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addComponent(jLabel40)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFaciltyName, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlScheduleLayout.createSequentialGroup()
                        .addComponent(jLabel39)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbStatus)))
                .addGap(35, 35, 35)
                .addGroup(pnlScheduleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnUpdateSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddNewSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(btnCancelClass, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(198, 198, 198))
        );

        pnlContent.add(pnlSchedule, "schedule");

        btnManageSchedule.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnManageSchedule.setText("Manage Schedule");
        btnManageSchedule.addActionListener(this::btnManageScheduleActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnManageClass, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnManageFacility, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnManageInstructorRating, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSignOut, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEID, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnManageSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addComponent(pnlContent, javax.swing.GroupLayout.PREFERRED_SIZE, 971, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblEID, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(32, 32, 32)
                        .addComponent(btnManageClass, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnManageSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnManageFacility, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnManageInstructorRating, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 274, Short.MAX_VALUE)
                        .addComponent(btnSignOut, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlContent, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(29, 29, 29))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDeleteClassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteClassActionPerformed
    int selectedRow = tblClasses.getSelectedRow();
    if (selectedRow == -1) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a class in the table first", "No class selected", javax.swing.JOptionPane.WARNING_MESSAGE);
        return;
    }
    String cid = String.valueOf(tblClasses.getValueAt(selectedRow, 0));         // column 0 = Class ID
    String className = String.valueOf(tblClasses.getValueAt(selectedRow, 1));   // column 1 = Class Name

    try {
        // A class that still has sessions in Schedule.txt can't be deleted,
        // otherwise those sessions would point to a class that no longer exists
        for (String[] session : scheduleDAO.getAll()) {
            if (session.length > 1 && session[1].trim().equalsIgnoreCase(cid)) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Cannot delete " + cid + " because it still has sessions in the schedule.",
                        "Cannot delete", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Ask first: deleting cannot be undone
        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "Delete class " + cid + " - " + className + "?\nThis cannot be undone.",
                "Confirm delete", javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        classDAO.deleteById(cid);   // BaseDAO shows the "Deleted" popup

        loadClasses(tblClasses);
        txtClassName.setText("");
        txtClassPrice.setText("");
        txtTimeStart.setText("");
        txtTimeEnd.setText("");
        txtStudentNum.setText("");
        txtFacilityName.setText("");
        tblClasses.clearSelection();

    } catch (java.io.IOException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Cannot update Classes.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnDeleteClassActionPerformed

    private void btnShowAllClassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllClassActionPerformed
        loadClasses(tblClasses);
        tblClasses.clearSelection();
    }//GEN-LAST:event_btnShowAllClassActionPerformed

    private void btnCancelClassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelClassActionPerformed
        int selectedRow = tblSchedule.getSelectedRow();
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Select a session in the table first", "No session selected", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ScheduleID = String.valueOf(tblSchedule.getValueAt(selectedRow, 0));
        String status = String.valueOf(tblSchedule.getValueAt(selectedRow, 6));   // column 6 = Status

        // Only an upcoming session can be cancelled (not one that is already Completed or Cancelled)
        if (!status.equalsIgnoreCase("Scheduled")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Only Scheduled sessions can be cancelled (" + ScheduleID + " is " + status + ")", "Cannot cancel", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Ask first
        int answer = javax.swing.JOptionPane.showConfirmDialog(this, "Cancel session " + ScheduleID + "?", "Confirm cancel", javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try{
            scheduleDAO.cancelSession(ScheduleID);

            // Show the new status and clear the form
            loadSchedule(tblSchedule);
            txtClass_Name.setText("");
            txtClassDate.setText("");
            txtStartClass.setText("");
            txtClassEnd.setText("");
            txtFaciltyName.setText("");
            cmbStatus.setSelectedIndex(0);
            tblSchedule.clearSelection();
        } catch (IllegalArgumentException e){
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.IOException e){
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to Schedule.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnCancelClassActionPerformed

    private void btnManageClassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageClassActionPerformed
        java.awt.CardLayout c1 = (java.awt.CardLayout) pnlContent.getLayout();
        c1.show(pnlContent, "classes");
        loadClasses(tblClasses);
    }//GEN-LAST:event_btnManageClassActionPerformed

    private void btnManageScheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageScheduleActionPerformed
        java.awt.CardLayout c2 = (java.awt.CardLayout) pnlContent.getLayout();
        c2.show(pnlContent, "schedule");
        loadSchedule(tblSchedule);
    }//GEN-LAST:event_btnManageScheduleActionPerformed

    private void btnManageFacilityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageFacilityActionPerformed
        java.awt.CardLayout c3 = (java.awt.CardLayout) pnlContent.getLayout();
        c3.show(pnlContent, "facility_report");
        loadReport(tblReport);
    }//GEN-LAST:event_btnManageFacilityActionPerformed

    private void btnManageInstructorRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageInstructorRatingActionPerformed
        java.awt.CardLayout c4 = (java.awt.CardLayout) pnlContent.getLayout();
        c4.show(pnlContent, "instructor_rating");
        loadRating(tblRating);
    }//GEN-LAST:event_btnManageInstructorRatingActionPerformed

    private void btnClassSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassSearchActionPerformed
        String keyword = txtClassSearch.getText().trim();
        
        try {
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblClasses.getModel();

            model.setRowCount(0);


            for(String[] row : classDAO.search(keyword)){

                if(row.length < 8 || !row[1].trim().equalsIgnoreCase(currentUser.getEID())){
                    continue;
                }
                
                 model.addRow(new Object[]{
                    row[0], // Class ID
                    row[2],// Class Name
                    currentUser.getName(),// Instructor Name
                    row[3],// Time Start
                    row[4],// Time End
                    row[5],// Number of Students
                    row[6],// Price
                    facilityNameOf(row[7]) });// Facility Name (FID -> name)
            }
        } catch (IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read Classes.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnClassSearchActionPerformed

    private void btnClassUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassUpdateActionPerformed
        int selectedRow = tblClasses.getSelectedRow();
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Select a class in the table first", "No class selected", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cid = String.valueOf(tblClasses.getValueAt(selectedRow, 0));   
        
        try{ 
            // Parsing the values from the txt fields
            String class_name = txtClassName.getText().trim();
            String Instructor_name = currentUser.getEID();
            String class_price = txtClassPrice.getText().trim();
            String start_time = txtTimeStart.getText().trim();
            String end_time = txtTimeEnd.getText().trim();
            String numberofStudents = txtStudentNum.getText().trim();
            // The box holds the facility NAME; Classes.txt stores the FID
            String fid = facilityIdOrError(txtFacilityName.getText().trim());
            if (fid == null) {
                return;
            }

            classDAO.updateClass(cid, Instructor_name, class_name, start_time, end_time, numberofStudents, class_price, fid);
           
            loadClasses(tblClasses);
            txtClassName.setText("");
            txtClassPrice.setText("");
            txtTimeStart.setText("");
            txtTimeEnd.setText("");
            txtStudentNum.setText("");
            txtFacilityName.setText("");
            tblClasses.clearSelection();
            
        } catch (IllegalArgumentException e){
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.IOException e){
        javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to Classes.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnClassUpdateActionPerformed

    private void btnClassAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClassAddActionPerformed
        try{ 
            // Parsing the values from the txt fields
            String class_name = txtClassName.getText().trim();
            String Instructor_name = currentUser.getEID();
            String class_price = txtClassPrice.getText().trim();
            String start_time = txtTimeStart.getText().trim();
            String end_time = txtTimeEnd.getText().trim();
            String numberofStudents = txtStudentNum.getText().trim();
            // The box holds the facility NAME; Classes.txt stores the FID
            String fid = facilityIdOrError(txtFacilityName.getText().trim());
            if (fid == null) {
                return;
            }

            classDAO.CreateNewClass(Instructor_name, class_name, start_time, end_time, numberofStudents, class_price, fid);
           
            loadClasses(tblClasses);
            txtClassName.setText("");
            txtClassPrice.setText("");
            txtTimeStart.setText("");
            txtTimeEnd.setText("");
            txtStudentNum.setText("");
            txtFacilityName.setText("");
            tblClasses.clearSelection();
            
        } catch (IllegalArgumentException e){
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.IOException e){
        javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to Classes.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_btnClassAddActionPerformed

    private void tblClassesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClassesMouseClicked
        // Select the Row first
        int SelectedRow = tblClasses.getSelectedRow();
        
        if (SelectedRow == -1){
            return;
        }
        
        txtClassName.setText(String.valueOf(tblClasses.getValueAt(SelectedRow, 1)));
        txtTimeStart.setText(String.valueOf(tblClasses.getValueAt(SelectedRow, 3)));
        txtTimeEnd.setText(String.valueOf(tblClasses.getValueAt(SelectedRow, 4)));
        txtStudentNum.setText(String.valueOf(tblClasses.getValueAt(SelectedRow, 5)));
        txtClassPrice.setText(String.valueOf(tblClasses.getValueAt(SelectedRow, 6)));
        txtFacilityName.setText(String.valueOf(tblClasses.getValueAt(SelectedRow, 7)));
    }//GEN-LAST:event_tblClassesMouseClicked

    private void btnDeleteReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteReportActionPerformed
        int selectedRow = tblReport.getSelectedRow();
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Select a Report in the table first", "No Report selected", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rid = String.valueOf(tblReport.getValueAt(selectedRow, 0));
        
        int answer = javax.swing.JOptionPane.showConfirmDialog(this, "Delete Report: "+ rid + "? This action cannot be undone", "confirm delete", javax.swing.JOptionPane.YES_NO_OPTION);
        if(answer != javax.swing.JOptionPane.YES_OPTION){
            return;
        }
        
        try{
            reportDAO.deleteReport(rid); // NOTE: this only works on pending reports
            
            loadReport(tblReport);
            txtFacility_name.setText("");
            txtTitle.setText("");
            txtReportContent.setText("");
            tblReport.clearSelection();
            
        } catch (IllegalArgumentException e) { 
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot update facility_report.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnDeleteReportActionPerformed

    private void btnShowReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowReportsActionPerformed
        loadReport(tblReport);
        tblReport.clearSelection();
    }//GEN-LAST:event_btnShowReportsActionPerformed

    private void btnAddReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddReportActionPerformed
        String facility_name = txtFacility_name.getText().trim();
        String Title = txtTitle.getText().trim();
        String content = txtReportContent.getText().trim();
        
        try{
            String fid = reportDAO.SearchFacilityByName(facility_name);
            if(fid == null){
                javax.swing.JOptionPane.showMessageDialog(this, "Facility " + facility_name + " does not exist", "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            reportDAO.addReport(fid, Title, content);
            
            loadReport(tblReport);
            txtFacility_name.setText("");
            txtTitle.setText("");
            txtReportContent.setText("");
            tblReport.clearSelection();
        } catch (IllegalArgumentException e) { 
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to facility_report.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddReportActionPerformed

    private void btnSearchReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchReportActionPerformed
        String keyword = txtSearchReport.getText().trim();   // reportDAO.search lowercases it itself

        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblReport.getModel();
            model.setRowCount(0);

            // Matches Report ID, FID or Title
            for(String[] row : reportDAO.search(keyword)){
                model.addRow(new Object[] {
                    row[0],   // Report ID
                    row[1],   // FID
                    row[2],   // Date
                    row[3],   // Title
                    row[4],   // Content
                    row[5]    // Status
                });
            }
            tblReport.clearSelection();
        } catch (IOException ex){
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read facility_report.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSearchReportActionPerformed

    private void btnUpdateReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateReportActionPerformed
        int selectedRow = tblReport.getSelectedRow();
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Select a Report in the table first", "No Report selected", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rid = String.valueOf(tblReport.getValueAt(selectedRow, 0));
        
        try{
            String facility_name = txtFacility_name.getText().trim();
            String ReportTitle = txtTitle.getText().trim();
            String ReportContent = txtReportContent.getText().trim();
            String fid = reportDAO.SearchFacilityByName(facility_name);
            if(fid == null){
                javax.swing.JOptionPane.showMessageDialog(this, "Facility " + facility_name + " not found", "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            reportDAO.updateReport(rid, fid, ReportTitle, ReportContent);
            
            loadReport(tblReport);
            
            txtFacility_name.setText("");
            txtTitle.setText("");
            txtReportContent.setText("");
            tblReport.clearSelection();
            
        } catch (IllegalArgumentException e){
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.IOException e){
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to facility_report.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
            
    }//GEN-LAST:event_btnUpdateReportActionPerformed

    private void btnSearchRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchRatingActionPerformed
        String keyword = txtRatingSearch.getText().trim().toLowerCase();   // the data is lowercased too
        
        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblRating.getModel();
            model.setRowCount(0);
            
            for(String[] row : ratingDAO.getByInstructor(currentUser.getEID())){
                if(row.length < 4){
                    continue;
                }
                
                // row[1] (the EID) is not searched: every row has the same one
                if(keyword.isEmpty() || row[0].toLowerCase().contains(keyword) || row[3].toLowerCase().contains(keyword)){
                    model.addRow(new Object[]{
                        row[0],
                        currentUser.getName(),
                        row[2],
                        row[3]
                    });
                }
            }   
        }  catch (java.io.IOException e){
        javax.swing.JOptionPane.showMessageDialog(this, "Cannot read instructor_rating.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnSearchRatingActionPerformed

    private void btnShowAllRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllRatingActionPerformed
        loadRating(tblRating);
        tblRating.clearSelection();
    }//GEN-LAST:event_btnShowAllRatingActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        loadSchedule(tblSchedule);
        tblSchedule.clearSelection();
    }//GEN-LAST:event_btnShowAllActionPerformed

    private void btnSearchScheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchScheduleActionPerformed
        String keyword = txtSearchSchedule.getText().trim().toLowerCase();   // the data is lowercased too
        
        try{
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblSchedule.getModel();
            model.setRowCount(0);
            
            for(String[] row : scheduleDAO.getByInstructor(currentUser.getEID())){
                if(row.length < 7){
                    continue;
                }
                
                String ClassName = row[1];
                // we change the Class ID into it's name
                String[] classRow = classDAO.getById(row[1]);
                if(classRow != null){
                    ClassName = classRow[2];   // Classes.txt column 2 = class name (3 is the start time)
                }
                
                if(row[0].toLowerCase().contains(keyword) || row[1].toLowerCase().contains(keyword) || ClassName.toLowerCase().contains(keyword) || row[2].toLowerCase().contains(keyword) || row[6].toLowerCase().contains(keyword)){
                    model.addRow(new Object[]{
                        row[0],
                        ClassName,
                        row[2],
                        row[3],
                        row[4],
                        row[5],
                        row[6]  
                    });
                }
            }
        } catch (java.io.IOException e){
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot read Schedule.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSearchScheduleActionPerformed

    private void btnAddNewScheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddNewScheduleActionPerformed
        // Parse the values first
        String Class_name = txtClass_Name.getText().trim();
        String Date = txtClassDate.getText().trim();
        String TimeStart = txtStartClass.getText().trim();
        String TimeEnd = txtClassEnd.getText().trim();
        String Facility_name = txtFaciltyName.getText().trim();   // Schedule panel's facility field
        
        // Change the Class Name and Facility name into their respective IDs before storing
        try{
            String cid = classDAO.findIdByName(currentUser.getEID(), Class_name);
            if(cid == null){
                javax.swing.JOptionPane.showMessageDialog(this, "You have no class called " + Class_name, "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String fid = reportDAO.SearchFacilityByName(Facility_name);
            if(fid == null){
                javax.swing.JOptionPane.showMessageDialog(this, "Facility " + Facility_name + " not found", "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            scheduleDAO.addSession(cid, Date, TimeStart, TimeEnd, fid);
            loadSchedule(tblSchedule);
            txtClass_Name.setText("");
            txtClassDate.setText("");
            txtStartClass.setText("");
            txtClassEnd.setText("");
            txtFaciltyName.setText("");
            tblSchedule.clearSelection();
            
        }catch (IllegalArgumentException e){
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
    } catch (java.io.IOException e){
        javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to Schedule.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnAddNewScheduleActionPerformed

    private void btnUpdateScheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateScheduleActionPerformed
        int selectedRow = tblSchedule.getSelectedRow();
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Select a session in the table first", "No session selected", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ScheduleID = String.valueOf(tblSchedule.getValueAt(selectedRow, 0));

        // Parse the values first
        String Class_name = txtClass_Name.getText().trim();
        String Date = txtClassDate.getText().trim();
        String TimeStart = txtStartClass.getText().trim();
        String TimeEnd = txtClassEnd.getText().trim();
        String Facility_name = txtFaciltyName.getText().trim();   // Schedule panel's facility field
        String status = (String) cmbStatus.getSelectedItem();
        
        // Change the Class Name and Facility name into their respective IDs before storing
        try{
            String cid = classDAO.findIdByName(currentUser.getEID(), Class_name);
            if(cid == null){
                javax.swing.JOptionPane.showMessageDialog(this, "You have no class called " + Class_name, "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String fid = reportDAO.SearchFacilityByName(Facility_name);
            if(fid == null){
                javax.swing.JOptionPane.showMessageDialog(this, "Facility " + Facility_name + " not found", "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Details and status are saved together: one write, one popup
            scheduleDAO.updateSession(ScheduleID, cid, Date, TimeStart, TimeEnd, fid, status);
            loadSchedule(tblSchedule);
            txtClass_Name.setText("");
            txtClassDate.setText("");
            txtStartClass.setText("");
            txtClassEnd.setText("");
            txtFaciltyName.setText("");
            cmbStatus.setSelectedIndex(0);
            tblSchedule.clearSelection();
            
        }catch (IllegalArgumentException e){
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", javax.swing.JOptionPane.ERROR_MESSAGE);
    } catch (java.io.IOException e){
            javax.swing.JOptionPane.showMessageDialog(this, "Cannot save to Schedule.txt", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUpdateScheduleActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SEtxtFaciltyNameailable, stay with the default look and feel.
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
        java.awt.EventQueue.invokeLater(() -> new Instructor_Home().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddNewSchedule;
    private javax.swing.JButton btnAddReport;
    private javax.swing.JButton btnCancelClass;
    private javax.swing.JButton btnClassAdd;
    private javax.swing.JButton btnClassSearch;
    private javax.swing.JButton btnClassUpdate;
    private javax.swing.JButton btnDeleteClass;
    private javax.swing.JButton btnDeleteReport;
    private javax.swing.JButton btnManageClass;
    private javax.swing.JButton btnManageFacility;
    private javax.swing.JButton btnManageInstructorRating;
    private javax.swing.JButton btnManageSchedule;
    private javax.swing.JButton btnSearchRating;
    private javax.swing.JButton btnSearchReport;
    private javax.swing.JButton btnSearchSchedule;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JButton btnShowAllClass;
    private javax.swing.JButton btnShowAllRating;
    private javax.swing.JButton btnShowReports;
    private javax.swing.JButton btnSignOut;
    private javax.swing.JButton btnUpdateReport;
    private javax.swing.JButton btnUpdateSchedule;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JLabel lblEID;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel pnlClasses;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlFacilityReport;
    private javax.swing.JPanel pnlInstructorRating;
    private javax.swing.JPanel pnlSchedule;
    private javax.swing.JTable tblClasses;
    private javax.swing.JTable tblRating;
    private javax.swing.JTable tblReport;
    private javax.swing.JTable tblSchedule;
    private javax.swing.JTextField txtClassDate;
    private javax.swing.JTextField txtClassEnd;
    private javax.swing.JTextField txtClassName;
    private javax.swing.JTextField txtClassPrice;
    private javax.swing.JTextField txtClassSearch;
    private javax.swing.JTextField txtClass_Name;
    private javax.swing.JTextField txtFacilityName;
    private javax.swing.JTextField txtFacility_name;
    private javax.swing.JTextField txtFaciltyName;
    private javax.swing.JTextField txtRatingSearch;
    private javax.swing.JTextField txtReportContent;
    private javax.swing.JTextField txtSearchReport;
    private javax.swing.JTextField txtSearchSchedule;
    private javax.swing.JTextField txtStartClass;
    private javax.swing.JTextField txtStudentNum;
    private javax.swing.JTextField txtTimeEnd;
    private javax.swing.JTextField txtTimeStart;
    private javax.swing.JTextField txtTitle;
    // End of variables declaration//GEN-END:variables
}
