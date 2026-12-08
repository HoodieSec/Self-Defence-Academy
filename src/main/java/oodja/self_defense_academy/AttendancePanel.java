/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author maximilian richie
 */
abstract class AttendancePanel extends JPanel {
    protected final AttendanceDAO dao;
    protected final DefaultTableModel model;
    protected final JTable table= new JTable();
    protected final JTextField txtSearch=new JTextField(16);
    
    AttendancePanel(AttendanceDAO dao, String[] columns){
        super (new BorderLayout(8,8));
        this.dao=dao;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        model = new DefaultTableModel(columns, 0){
            @Override
            public boolean isCellEditable(int r, int c){return false;}
        };
        table.setModel(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        //Typing in the search box
        txtSearch.getDocument().addDocumentListener(new DocumentListener(){
            @Override
            public void insertUpdate(DocumentEvent e){refresh();}
            @Override
            public void removeUpdate(DocumentEvent e){refresh();}
            @Override
            public void changedUpdate(DocumentEvent e){refresh();}
        });
        //Double Click on a row opens the overlay page
         table.addMouseListener(new java.awt.event.MouseAdapter(){
             @Override public void mouseClicked(java.awt.event.MouseEvent e){
                 int viewRow = table.getSelectedRow();
                 if (e.getClickCount() ==2 && viewRow !=-1){
                     onDoubleClick(table.convertRowIndexToModel(viewRow));
                 }
             }
         });
    }
    
    //Rows ro show with the current search text and filters
    abstract List<String[]> query() throws IOException;
    
    void onDoubleClick(int modelRow){}
    
    //Reload the table
    void refresh(){
        try{
            fill(query());
        }catch (IOException | RuntimeException e){
            fill(new ArrayList<>());
            showError (e);
        }
    }
    
    //Search Button reload and tell user nothing found
    void search(){
        try{
            List<String[]>rows=query();
            fill(rows);
            if (rows.isEmpty()){
                JOptionPane.showMessageDialog(this, "No matching records found"
                ,"Search",JOptionPane.INFORMATION_MESSAGE);
            }
        }catch (IOException | RuntimeException e){
            fill(new ArrayList<>());
            showError(e);
        }
    }
    
    void fill(List<String[]> rows){
        model.setRowCount(0);
        for(String[]r:rows)model.addRow(r);
    }
    
    String cell(int modelRow, int col){return String.valueOf(model
            .getValueAt(modelRow, col));
    }
    
    void showError(Exception e){
        JOptionPane.showMessageDialog(this, e.getMessage(),"Attendance",
                JOptionPane.ERROR_MESSAGE);
    }
    
    JCheckBox[] checkBoxes(String... labels){
        JCheckBox[] boxes = new JCheckBox[labels.length];
        for (int i=0; i <labels.length; i++){
            boxes[i]=new JCheckBox(labels[i]);
            boxes[i].addActionListener(e->refresh());
        }
        return boxes;
    }
    
    static Set<String> ticked(JCheckBox[] boxes){
        Set<String> s = new LinkedHashSet<>();
        for (JCheckBox b : boxes) if (b.isSelected()) s.add(b.getText());
        return s;
    }
}
