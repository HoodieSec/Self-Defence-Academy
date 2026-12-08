/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import javax.swing.*;
/**
 *
 * @author maximilian richie
 */

/*Attendance Officer main window
*Pages(CardLayout):Classes -> Class Students -> Attendance Search -> Attendance Report.
*/

public class Attendance_Home extends JFrame {
    private final Attendance_Officer officer;
    private final CardLayout cards=new CardLayout();
    private final JPanel content= new JPanel(cards);
    private final ClassListPanel classPage;
    private final StudentListPanel studentPage;
    private final AttendanceSearchPanel searchPage;
    private final AttendanceReportPanel reportPage;
    
    public Attendance_Home(Attendance_Officer officer){
        super("SDA - Attendance Officer");
        this.officer =officer;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        classPage=new ClassListPanel(this);
        studentPage=new StudentListPanel(this);
        searchPage=new AttendanceSearchPanel(this);
        reportPage=new AttendanceReportPanel(this);
        content.add(classPage, "classes");
        content.add(studentPage, "students");
        content.add(searchPage, "search");
        content.add(reportPage, "report");
                
        JPanel nav =new JPanel(new FlowLayout(FlowLayout.LEFT));
        nav.add(navButton("Classes", "classes"));
        nav.add(navButton("Class Students", "students"));
        nav.add(navButton("Attendance Search", "search"));
        nav.add(navButton("Attendance Report", "report"));
        nav.add(new JLabel("    "+ officer.getName()+"("+officer.getEID()+")"));
        JButton btnSignOut=new JButton ("Sign Out");
        btnSignOut.addActionListener(e->signOut());
        nav.add(btnSignOut);
        
        add(nav, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        setSize(1000,560);
        setLocationRelativeTo(null);
    }
    
    Attendance_Officer officer(){return officer;}
    AttendanceDAO dao(){return officer.getDAO();}
    
    private JButton navButton(String text, String card){
        JButton b = new JButton(text);
        b.addActionListener(e->show(card));
        return b;
    }
    
    private void show(String card){
        switch(card){
            case "classes": classPage.refresh(); break;
            case "students": studentPage.refresh(); break;
            case "search": searchPage.refresh(); break;
            default: reportPage.refresh();
        }
        cards.show(content, card);
    }
    
    //Show the students of one session
    void openStudents(String scheduleId){
        studentPage.open(scheduleId);
        cards.show(content, "students");
    }
    
    private void signOut(){
        if(JOptionPane.showConfirmDialog(this, "Sign out?", "Sign Out",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            dispose();
            new Login().setVisible(true);
        }
    }
    
    //Ouick manual run without login
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            Attendance_Officer ao = new Attendance_Officer("E5", "Jonas Berg",
            "jonas@mail.com","76 Hazel Close", "0123456791", "pass1234");
            new Attendance_Home(ao).setVisible(true);
        });
    }
}
