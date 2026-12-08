package oodja.self_defense_academy;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import oodja.self_defense_academy.AttendanceDAO.SearchField;

//The logged-in Attendance Officer, extends employee and delegates storage work to AttendanceDAO

public class Attendance_Officer extends Employee{
    private final AttendanceDAO dao;
    
    public Attendance_Officer(String eid, String name, String email, String address, String phonenum, String password){
        this(eid, name, email, address, phonenum, password, new AttendanceDAO());
    }

    //test other code pass their own DAO
    public Attendance_Officer(String eid, String name, String email, String address, String phoneum, String password, AttendanceDAO dao){
        super(eid, name, email, address, phoneum, "Attendance Officer", password);
        this.dao=dao;
    }
    
    //For Login: build from an Employee.txt row
    public static Attendance_Officer fromRow(String[] row){
        return new Attendance_Officer(row[0],row[1],row[2],row[3],row[4],row[6]);
    }
    
    public AttendanceDAO getDAO(){return dao;}
    
    //Manage Class Attendance: Add, view, search, update
    public AttendanceRecord addAttendance (String scheduleId, String sid, String status) throws IOException{
        return dao.add(scheduleId, sid, status);
    }
    
    public AttendanceRecord viewAttendance(String aid) throws IOException{
        return dao.getById(aid);
    } 
    
    public AttendanceRecord updateAttendance(String aid, String status) throws IOException{
        return dao.update(aid,status);
    }
    
    //Add or update when it already exists
    public AttendanceRecord recordAttendance(String scheduleId, String sid, String status) throws IOException{
        return dao.mark(scheduleId, sid, status);
    }
    
    //Attendance Records: search by student, class, instructor, discipline, date
    public List<String[]> searchAttendance(String query, Set<SearchField> fields, Set<String> statuses) throws IOException{
        return dao.search(query, fields, statuses);
    }
    
    //Attendance Report
    public List<String[]> createAttendanceSummary(boolean byStudent, String filter) throws IOException{
        return dao.summary(byStudent, filter);
    }     
}
