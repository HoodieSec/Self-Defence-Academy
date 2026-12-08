/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 *
 * @author maximilian richie
 */

/*Page 2: students registered in the chosen session,record/
correct attendance
*/

class StudentListPanel extends AttendancePanel {
    private final Attendance_Home home;
    private final JLabel lblSession=new JLabel("No"
            + "session selecyed.Pick one on the Classes page");
    private final JCheckBox[] statusBoxes=checkBoxes(
    AttendanceDAO.NOT_MARKED,"Present","Late","Absent");
    private String scheduleId;
    
    StudentListPanel(Attendance_Home home){
        super(home.dao(),AttendanceDAO.STUDENT_COLUMNS);
        this.home=home;
        
        JPanel top=new JPanel(new java.awt.FlowLayout(java.awt.
                FlowLayout.LEFT));
        JButton btnSearch=new JButton("Search");
        top.add(lblSession);
        top.add(new JLabel("Search:")); top.add(txtSearch);
        top.add(btnSearch);
        for (JCheckBox b: statusBoxes) top.add(b);
        add(top, java.awt.BorderLayout.NORTH);
        
        JPanel bottom= new JPanel(new java.awt.FlowLayout(
        java.awt.FlowLayout.RIGHT));
        JButton btnAll=new JButton("All Present");
        JButton btnPresent=new JButton("Mark Present");
        JButton btnLate=new JButton("Mark Late");
        JButton btnAbsent=new JButton("Mark Absent");
        bottom.add(btnAll); bottom.add(btnPresent);
        bottom.add(btnLate); bottom.add(btnAbsent);
        add(bottom, java.awt.BorderLayout.SOUTH);
        
        btnSearch.addActionListener(e->search());
        btnAll.addActionListener(e-> mark("Present", true));
        btnPresent.addActionListener(e->mark("Present", false));
        btnLate.addActionListener(e->mark("Late", false));
        btnAbsent.addActionListener(e->mark("Absent", false));
    }
    
    void open(String scheduleId){
        this.scheduleId=scheduleId;
        try{
            String[]s =dao.sessionRow(scheduleId);
            lblSession.setText(s==null ? scheduleId :
                    s[0]+"|"+s[2]+"|"+s[4]+"-"+s[5]+"|"+s[7]);
        }catch (IOException e){
            lblSession.setText(scheduleId);
        }
        refresh();
    }
    
    //Mark every row with status
    private void mark (String status, boolean everyone){
        if(scheduleId==null){
            JOptionPane.showMessageDialog(this,"No sesssion"
            + "selected. Pick one on the Classes page.");
            return;
        }
        List<String> sids=new ArrayList<>();
        if(everyone){
            for (int i=0; i< model.getRowCount();i++)
                sids.add(cell(i,0));
        } else{
            for (int viewRow : table.getSelectedRows())
            sids.add(cell(table.convertRowIndexToModel(viewRow)
                    ,0));
        }
        if (sids.isEmpty()){
            JOptionPane.showMessageDialog(this,
                    everyone? "There are no students in"
                            + "this list": "Select one or more"
                                    + "students frist");
            return;
        }
        try{
            for(String sid :sids) home.officer().
                    recordAttendance(scheduleId,sid,status);
        } catch (IOException|RuntimeException e){
            showError(e);
        }
        refresh();
    }
    
    @Override
    List<String[]>query()throws IOException{
        if(scheduleId==null)return new ArrayList<>();
        return dao.studentsOfSession(scheduleId,
                txtSearch.getText(),ticked(statusBoxes));
    }
    
    @Override
    void onDoubleClick(int row){
        new AttendanceDetailDialog(SwingUtilities
                .getWindowAncestor(this),dao,scheduleId,
                cell(row,0)).setVisible(true);
    }
    
}
