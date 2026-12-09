/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;



/**
 *
 * @author Leonardo
 */
public class ClassDAO_Student extends BaseDAO{
    @Override
    public String fileName(){
        return "Classes.txt";
    }
    
    @Override
    public String IdPrefix(){
        return "C";
    }
    
    @Override
    public String[] columnNames(){
        return new String[]{
            "CID", "EID", "class_name", "start_time", "end_time", "capacity", "fee", "FID" //CID(Class ID), E(Employee), F(Fee)
        };
    }
    
}
