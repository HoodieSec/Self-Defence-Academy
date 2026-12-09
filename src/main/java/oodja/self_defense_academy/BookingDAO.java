/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Leonardo
 */
public class BookingDAO extends BaseDAO{
    @Override
    public String fileName(){
        return "booking.txt";
    }
    
    @Override
    public String IdPrefix(){
        return "B";
    }
    
    @Override
    public String[] columnNames(){
        return new String[]{"BID", "SID", "CID", "class_name", "Date", "Time", "Status"};
    }
    
    
    public List<String[]> getByStudent(String sid) throws IOException{
        List<String[]> result = new ArrayList<>();
        for(String[] row : getAll()){
            if (row.length >= 2 && row[1].trim().equalsIgnoreCase(sid)){
                result.add(row);
            }
        }
        return result;
    }
}
