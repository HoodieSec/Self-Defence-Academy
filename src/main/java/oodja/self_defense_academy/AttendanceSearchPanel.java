/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import oodja.self_defense_academy.AttendanceDAO.SearchField;

/**
 *
 * @author maximilian richie
 */

//Page 3: search engine for all attendance records
class AttendanceSearchPanel extends AttendancePanel {
    private final JCheckBox[] fieldBoxes= checkBoxes("Student","Class",
            "Instructor","Discipline","Date");
    private final JCheckBox[] statusBoxes=checkBoxes("Present","Late","Absent");
    
    AttendanceSearchPanel(Attendance_Home home){
        super(home.dao(),AttendanceDAO.DETAIL_COLUMNS);
        JPanel top=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        JButton btnSearch=new JButton("Search");
        top.add(new JLabel("Search:")); top.add(txtSearch); top.add(btnSearch);
        top.add(new JLabel(" By:"));
        for (JCheckBox b: fieldBoxes) top.add(b);
        top.add(new JLabel( " Status:"));
        for(JCheckBox b:statusBoxes) top.add(b);
        add(top, java.awt.BorderLayout.NORTH);
        add(new JLabel("Double-click a row for attendance details and history",
        SwingConstants.RIGHT),java.awt.BorderLayout.SOUTH);
        btnSearch.addActionListener(e -> search());
        refresh();
    }
    
    @Override
    List<String[]>query()throws IOException{
        Set<SearchField> fields=EnumSet.noneOf(SearchField.class);
        for(int i=0;i<fieldBoxes.length;i++){
            if(fieldBoxes[i].isSelected()) fields.add(SearchField.values()[i]);
        }
        return dao.search(txtSearch.getText(), fields, ticked(statusBoxes));
    }
    
    @Override
    void onDoubleClick(int row){
        new AttendanceDetailDialog(SwingUtilities.getWindowAncestor(this),dao,
        cell(row,1),cell(row,6)).setVisible(true);
    }
}
