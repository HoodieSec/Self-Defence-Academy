/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.awt.BorderLayout;
import java.awt.Window;
import java.io.IOException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author maximilian richie
 */

/*Overlay page(opened by double click): attendance details, student's
*attendance history and instructor' class history
*/

class AttendanceDetailDialog extends JDialog {
    
    AttendanceDetailDialog(Window owner, AttendanceDAO dao, String scheduleId, 
            String studentId){
        super(owner,"Attendance Details", ModalityType.APPLICATION_MODAL);
        JTabbedPane tabs = new JTabbedPane();
        try{
            tabs.addTab("Details", new JScrollPane(details(dao, scheduleId,
                    studentId)));
            tabs.addTab("Student History", studentId==null ? new JLabel(
            "Open a student row to see the student's history.",
            SwingConstants.CENTER)
                    :table(AttendanceDAO.DETAIL_COLUMNS,
                            dao.getByStudent(studentId)));
            String eid=dao.instructorOfSession(scheduleId);
            tabs.addTab("Instructor Class History", eid==null || eid.isEmpty()
                    ? new JLabel("Instructor not found.", SwingConstants.CENTER)
                    :table(new String[]{"Schedule ID", "Date", "Class", "Status"
                            , "Registered", "Present", "Late", "Absent"}, 
                            dao.instructorHistory(eid)));
        }catch (IOException | RuntimeException e){
            tabs.addTab("Error", new JLabel(String.valueOf(e.getMessage()),
            SwingConstants.CENTER));
        }
        JButton btnClose=new JButton("Close");
        btnClose.addActionListener(e->dispose());
        JPanel bottom=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        bottom.add(btnClose);
        
        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        setSize(760, 400);
        setLocationRelativeTo(owner);
    }
    
    private JTextArea details(AttendanceDAO dao, String scheduleId, String sid)
            throws IOException{
        StringBuilder sb= new StringBuilder();
        String[] s= dao.sessionRow(scheduleId);
        if (s==null){
            sb.append("Session not found: ").append(scheduleId);
        } else{
            sb.append("Session: ").append(s[0]).append("\n");
            sb.append("Class: ").append(s[2]).append(" (").append(s[1])
                    .append(")\n");
            sb.append("Instructor: ").append(s[3]).append("\n");
            sb.append("Time: ").append(s[4]).append(" - ").append(s[5])
                    .append("\n");
            sb.append("Facility: ").append(s[6]).append("\n");
            sb.append("Status: ").append(s[7]).append("\n");
            sb.append("Registered: ").append(s[8]).append(" Marked:")
                    .append(s[9]).append("\n");
        }
        if(sid!=null){
            AttendanceRecord r = dao.find(scheduleId, sid);
            sb.append("\nStudent:   ").append(dao.studentName(sid)).append("(")
                    .append(sid).append(")\n");
            sb.append("Attendance:  ").append(r==null ? AttendanceDAO.NOT_MARKED:
                    r.getStatus());
            if (r!=null) sb.append("  [").append(r.getAid()).append("]");
            sb.append("\n");
        }
        JTextArea area= new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font
        .PLAIN, 13));
        area.setMargin(new java.awt.Insets(10,10,10,10));
        return area;
    }
    
    private JScrollPane table(String[] cols, List<String[]> rows){
        DefaultTableModel m = new DefaultTableModel(cols, 0){
            @Override public boolean isCellEditable(int r, int c){return false; }
        };
        for (String[] r: rows) m.addRow(r);
        JTable t= new JTable(m);
        t.setRowHeight(24);
        t.setAutoCreateRowSorter(true);
        return new JScrollPane(t);
    }
}
