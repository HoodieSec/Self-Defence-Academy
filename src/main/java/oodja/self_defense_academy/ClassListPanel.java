/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;

/**
 *
 * @author maximilian richie
 */

//Page 1: all class sessions on one day
class ClassListPanel extends AttendancePanel{
    private final Attendance_Home home;
    private final JTextField txtDate = new JTextField(LocalDate
            .now().toString(),9);
    private final JCheckBox[] statusBoxes =checkBoxes("Scheduled",
            "Completed","Cancelled");
    private LocalDate currentDate = LocalDate.now();
    
    ClassListPanel(Attendance_Home home){
        super(home.dao(), AttendanceDAO.SESSION_COLUMNS);
        this.home=home;
        JPanel top=new JPanel(new java.awt.FlowLayout(
        java.awt.FlowLayout.LEFT));
        JButton btnGo = new JButton("Go");
        JButton btnToday = new JButton("Today");
        JButton btnSearch = new JButton("Search");
        top.add(new JLabel("Date (YYYY-MM-DD):")); top.add(
        txtDate); top.add(btnGo); top.add(btnToday);
        top.add(new JLabel("Search:")); top.add(txtSearch);
        top.add(btnSearch);
        for (JCheckBox b: statusBoxes) top.add(b);
        add(top, java.awt.BorderLayout.NORTH);
        
        JButton btnTake = new JButton("Take Attendance \u2192");
        JPanel bottom=new JPanel(new java.awt.FlowLayout(
        java.awt.FlowLayout.RIGHT));
        bottom.add(new JLabel("Double-click a row for details"));
        bottom.add(btnTake);
        add(bottom, java.awt.BorderLayout.SOUTH);
        
        btnGo.addActionListener(e->changeDate(txtDate.getText()));
        btnToday.addActionListener(e->changeDate(LocalDate.now()
        .toString()));
        txtDate.addActionListener(e->changeDate(txtDate.getText()));
        btnSearch.addActionListener(e->search());
        btnTake.addActionListener(e->{
            int r=table.getSelectedRow();
            if(r==-1){
                JOptionPane.showMessageDialog(this,
                        "Select a class session first");
                return;
            }
            home.openStudents(cell(table.convertRowIndexToModel(r),0));
        });
        refresh();
    }
            
    private void changeDate(String text){
        try{
            currentDate=LocalDate.parse(text.trim());
            txtDate.setText(currentDate.toString());
            search();
        }catch(DateTimeException e){
            JOptionPane.showMessageDialog(this, "Date must be in"
                    + "YYYY-MM-DD format, e.g. "
                    + "2026-12-07", "Invalid date",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @Override
    List<String[]> query() throws IOException{
        return dao.sessionsOn(currentDate, txtSearch.getText(),
                ticked(statusBoxes));
    }
    
    @Override
    void onDoubleClick(int row){
        new AttendanceDetailDialog(SwingUtilities
                .getWindowAncestor(this),dao, cell(row,0),
        null).setVisible(true);
    }
    
}
