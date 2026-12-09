/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.IOException;
import java.util.List;
import javax.swing.*;

/**
 *
 * @author maximilian richie
 */

//Page 4: attendance summary
class AttendanceReportPanel extends AttendancePanel {
    private final JRadioButton rbStudent = new JRadioButton("By Student", true);
    private final JRadioButton rbClass=new JRadioButton("By Class");
    private final JLabel lblTotals=new JLabel(" ");
    
    AttendanceReportPanel(Attendance_Home home){
        super(home.dao(), new String[]{"SID", "Student","Attended", "Late",
            "Absent","Total","Rate %"});
        ButtonGroup group = new ButtonGroup();
        group.add(rbStudent); group.add(rbClass);
        JPanel top=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        JButton btnSearch=new JButton("Search");
        top.add(rbStudent); top.add(rbClass);
        top.add(new JLabel(" Search:")); top.add(txtSearch); top.add(btnSearch);
        add(top, java.awt.BorderLayout.NORTH);
        add(lblTotals, java.awt.BorderLayout.SOUTH);
        
        btnSearch.addActionListener(e->search());
        rbStudent.addActionListener(e->switchMode());
        rbClass.addActionListener(e->switchMode());
        refresh();
    }
    
    private void switchMode(){
        boolean s=rbStudent.isSelected();
        model.setColumnIdentifiers(new String[]{s ? "SID" : "CID", s ? "Student":
                "Class", "Attended", "Late", "Absent", "Total", "Rate %"});
        refresh();
    }
    
    
    @Override
    List<String[]>query() throws IOException{
        List<String[]> rows = dao.summary(rbStudent.isSelected(),
                txtSearch.getText());
        int a=0, l=0, ab=0;
        for(String[] r : rows){
            a += Integer.parseInt(r[2]); l+=Integer.parseInt(r[3]);
            ab+=Integer.parseInt(r[4]);
        }
        lblTotals.setText(" Totals: Attended "+a+" | Late "+l+" | Absent "+ab+
                " | Records "+(a+l+ab)+" (Rate=attended+late out of total)");
        return rows;
    }
    
}
