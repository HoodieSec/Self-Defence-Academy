/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

/**
 *
 * @author Leonardo
 */
public class RatingDAO extends BaseDAO{
    @Override
    public String fileName(){
        return "instructor_rating.txt";
    }
    
    @Override
    public String IdPrefix(){
        return "R";
    }
    
    @Override
    public String[] columnNames(){
        return new String[]{
            "RID", "EID", "Score", "SID"
        };
    }
}
