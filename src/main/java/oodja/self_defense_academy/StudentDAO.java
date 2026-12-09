/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

/**
 *
 * @author Shafqat Abishai
 */
public class StudentDAO extends BaseDAO {
    @Override
      public String fileName(){
        return "Student.txt";
    }
    
    @Override
    public String IdPrefix(){
        return "S";
    }
    
    @Override
    public String[] columnNames(){
        return new String[]{
            "sid", "name", "email", "address", "phone_num", "role", "date_registered", "password", "discipline"
        };
    }
}

