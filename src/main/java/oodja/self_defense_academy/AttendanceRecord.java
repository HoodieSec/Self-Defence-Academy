/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.Serializable;

/**
 *
 * @author maximilian richie
 */

/*One attendance entry (one student in one class session)
*Serializable so AttendanceDAO can save it with ObjectOutputStream
*/

public class AttendanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String aid;
    private final String scheduleId;
    private final String sid;
    private String status;
    
    public AttendanceRecord(String aid, String scheduleId, String sid,
            String status){
        this.aid =aid;
        this.scheduleId=scheduleId;
        this.sid=sid;
        this.status=status;
    }
    
    public String getAid() {return aid;}
    public String getScheduleId() {return scheduleId;}
    public String getSid() {return sid;}
    public String getStatus() {return status;}
    public void setStatus(String status) {this.status=status;}
    
    @Override
    public String toString(){
        return aid + "|" +scheduleId + "|" +sid +"|" +status;
    }
    
}
