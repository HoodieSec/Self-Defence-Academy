/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

/**
 *
 * @author maximilian richie
 */

import java.io.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.*;

public class AttendanceDAO {
    
    public static final String PRESENT = "Present";
    public static final String LATE= "Late";
    public static final String ABSENT = "Absent";
    public static final String[] STATUSES = {PRESENT, LATE, ABSENT};
    
    public enum SearchField { STUDENT, CLASS, INSTRUCTOR, DISCIPLINE, DATE }
    
    public static final String[] DETAIL_COLUMNS = {"AID", "Schedule ID", "Date",
        "CID", "Discipline", "Instructor", "SID", "Student","Status"};
    
    public static final String[] SESSION_COLUMNS= {"Schedule ID", "CID", "Class",
        "Instructor", "Start", "End", "FID", "Status", "Registered", "Marked"};
    
    public static final String[] STUDENT_COLUMNS = {"SID", "Name", "Email",
        "Status", "AID"};
    
    public static final String NOT_MARKED = "Not marked";
    
    private static class StudentFile extends BaseDAO {
        @Override
        public String fileName() {return "Student.txt";}
        @Override
        public String IdPrefix() {return "S";}
        @Override
        public String[] columnNames() { return new String[]{"SID", "Name", "Email"
        };}
    }

    private final File file;
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final ClassDAO classDAO= new ClassDAO();
    private final EmployeeDAO employeeDAO= new EmployeeDAO();
    private final PaymentDAO paymentDAO= new PaymentDAO();
    private final BookingDAO bookingDAO= new BookingDAO();
    private final StudentFile studentFile = new StudentFile();
    private LocalDate today = LocalDate.now();
    
    public AttendanceDAO(){
        this.file = new File ("attendance.txt");
    }
    
    public AttendanceDAO(String fileName){
        this.file = new File(fileName);
    }
    
    public void setToday(LocalDate date){this.today=date;}
    
    //----text I/O: one record per line, AID|Schedule_ID|SID|status (see README)
    
    @SuppressWarnings("unchecked")
    public synchronized List<AttendanceRecord> getAll() throws IOException{
        if (!file.exists() || file.length()==0){
            List<AttendanceRecord> empty = new ArrayList<>();
            save(empty);
            return empty;
        }
        
        // Older versions saved the list as a Java object file; read it once and rewrite it as text
        if (isBinary()){
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))){
                List<AttendanceRecord> old = new ArrayList<>((List<AttendanceRecord>) in.readObject());
                save(old);
                return old;
            }catch (ClassNotFoundException | ClassCastException e){
                throw new IOException("Attendance file is corrupted: "+file.getName(),e);
            }
        }
        return readText();
    }
    
    private synchronized void save(List<AttendanceRecord> records) throws IOException{
        List<String> lines = new ArrayList<>();
        for (AttendanceRecord r : records){
            lines.add(String.join("|", r.getAid(), r.getScheduleId(), r.getSid(), r.getStatus()));
        }
        java.nio.file.Files.write(file.toPath(), lines);
    }
    
    private boolean isBinary() throws IOException{
        try (InputStream in = new FileInputStream(file)){
            return in.read() == 0xAC && in.read() == 0xED;
        }
    }
    
    private List<AttendanceRecord> readText() throws IOException {
        List<AttendanceRecord> list = new ArrayList<>();
        for (String line : java.nio.file.Files.readAllLines(file.toPath())){
            String[] p= line.split("\\|",-1);
            if (!line.isBlank()&& p.length >=4 && canonicalStatus(p[3]) !=null){
                list.add(new AttendanceRecord(p[0].trim(),p[1].trim(),p[2].trim(),
                canonicalStatus(p[3])));
            }
        }
        return list;
    }
            
    //---- add/update
    
    public synchronized String nextId() throws IOException{
        int max =0;
        for (AttendanceRecord r: getAll()){
            try{
                max=Math.max(max, Integer.parseInt(r.getAid().substring(1)));
            }catch (NumberFormatException|StringIndexOutOfBoundsException ignored){}
        }
        return "A" + (max+1);
    }
    
    public synchronized AttendanceRecord getById(String aid) throws IOException{
        for (AttendanceRecord r : getAll()){
            if(r.getAid().equalsIgnoreCase(aid==null ? "" : aid.trim())) return r;
        }
        return null;
    }
    
    public synchronized AttendanceRecord find(String scheduleId, String sid) throws 
            IOException{
        for (AttendanceRecord r:getAll()){
            if (r.getScheduleId().equalsIgnoreCase(scheduleId.trim()) &&
                    r.getSid().equalsIgnoreCase(sid.trim())) return r;
        }
        return null;
    }
    
    //Add a new record
    public synchronized AttendanceRecord add(String scheduleId, String sid,
            String status) throws IOException{
        String st = validate(scheduleId, sid, status);
        if (find(scheduleId, sid) != null){
            throw new IllegalArgumentException("Attendance for " + sid + " in "
            + scheduleId +" is already recorded. Use update.");
        }
        List<AttendanceRecord>all = getAll();
        AttendanceRecord rec= new AttendanceRecord(nextId(),scheduleId.trim()
                .toUpperCase(),sid.trim().toUpperCase(),st);
        all.add(rec);
        save(all);
        return rec;
    }
    
    //Update the status of an existing record
    public synchronized AttendanceRecord update(String aid, String status) throws
            IOException{
        String st = canonicalStatus(status);
        if (st==null) throw new IllegalArgumentException("Status must be Present"
                + ", Late or Absent");
        List<AttendanceRecord> all=getAll();
        for(AttendanceRecord r:all){
            if (r.getAid().equalsIgnoreCase(aid==null ? "":aid.trim())){
                validate(r.getScheduleId(), r.getSid(), st);
                r.setStatus(st);
                save(all);
                return r;
            }
        }
        throw new IllegalArgumentException("Attendance ID not found: " +aid);
    }
    
    //Add if not recorded yet, otherwise update
    public synchronized AttendanceRecord mark(String scheduleId, String sid,
            String status) throws IOException{
        AttendanceRecord existing= find(scheduleId, sid);
        return existing == null ? add(scheduleId, sid, status) : 
                update(existing.getAid(),status);
    }
    
    public static String canonicalStatus(String s){
        if (s==null) return null;
        for (String st: STATUSES) if (st.equalsIgnoreCase(s.trim())) return st;
        return null;
    }
    
    private String validate(String scheduleId, String sid, String status)
            throws IOException{
        if (scheduleId==null ||scheduleId.isBlank()||sid==null||sid.isBlank()){
            throw new IllegalArgumentException("Schedule ID and Student ID"
                    + " cannot be blank.");
        }
        if (scheduleId.contains("|")||sid.contains("|")){
            throw new IllegalArgumentException("Fields cannot contain the |"
                    + " character");
        }
        String st= canonicalStatus(status);
        if (st==null) throw new IllegalArgumentException("Status must be"
                + " Present, Late or Absent");
        
        String[]sch=scheduleDAO.getById(scheduleId.trim());
        if (sch== null || sch.length <5){
            throw new IllegalArgumentException("Schedule ID not found: "
                    +scheduleId);
        }
        if (statusOf(sch).equalsIgnoreCase("Cancelled")){
            throw new IllegalArgumentException("Session "+sch[0]+
                    " was cancelled. Attendance cannot be recorded.");
        }
        try{
            if(LocalDate.parse(sch[2].trim()).isAfter(today)){
                throw new IllegalArgumentException("Session "+sch[0]+
                        " has not taken place yet ("+ sch[2]+").");
            }
        } catch (DateTimeException e){
            throw new IllegalArgumentException("Session "+sch[0]+
                    " has an invalid date in Schedule.txt");
        }
        if (!registeredIds(sch[1]).contains(sid.trim().toUpperCase())){
            throw new IllegalArgumentException("Student "+sid+
                    " is not registered in class "+sch[1]);
        }
        return st;
    }
    
    private static String statusOf(String[] sch){
        return sch.length > 6 && !sch[6].isBlank() ? sch[6].trim():
                "Scheduled";
    }
    
    //Student IDs registered in this class: they paid for it (payment.txt)
    //or booked it from the Student screen (booking.txt)
    public Set<String> registeredIds(String cid) throws IOException{
        Set<String> ids=new LinkedHashSet<>();
        for(String[]p : paymentDAO.getAll()){
            if (p.length >7 && p[7].trim().equalsIgnoreCase(cid.trim()))
                ids.add(p[6].trim().toUpperCase());
        }
        for(String[]b : bookingDAO.getAll()){
            if (b.length >2 && b[2].trim().equalsIgnoreCase(cid.trim()))
                ids.add(b[1].trim().toUpperCase());
        }
        return ids;
    }
    
    //Everything needed to turn IDs into names
    private class Lookup{
        final Map<String, String[]> schedules = new HashMap<>();
        final Map<String, String[]> classes = new HashMap<>();
        final Map<String, String> employees = new HashMap<>();
        final Map<String, String[]> students = new HashMap<>();
        final List<AttendanceRecord> records;
        
        Lookup() throws IOException{
            for (String[] r: scheduleDAO.getAll()) if (r.length>4)
                schedules.put(r[0].trim().toUpperCase(),r);
            for (String[] r: classDAO.getAll()) if (r.length>2)
                classes.put(r[0].trim().toUpperCase(),r);
            for (String[] r: employeeDAO.getAll()) if (r.length>1)
                employees.put(r[0].trim().toUpperCase(),r[1]);
            for (String[] r: studentFile.getAll()) if (r.length>2)
                students.put(r[0].trim().toUpperCase(),r);
            records = getAll();
        }
        String className(String cid) { String[] c = classes.
                get(cid.trim().toUpperCase()); return c== null ? "?"
                        :c[2];}
        String instructorId(String cid) { String[] c = classes.
                get(cid.trim().toUpperCase()); return c== null ||
                        c.length <2 ? "" :c[1].trim();}
        String instructorName(String cid) { String n = employees.
                get(instructorId(cid).toUpperCase()); return n== null ? "?"
                        : n;}
        String studentName(String sid) { String[] s = students.
                get(sid.trim().toUpperCase()); return s== null ? "?"
                        :s[1];}
        
        String[] detailRow(AttendanceRecord r){
            String[] sch = schedules.get(r.getScheduleId().toUpperCase());
            String cid = sch ==null ? "?" :sch[1].trim();
            String date = sch == null ? "?" : sch[2].trim();
            return new String[]{r.getAid(), r.getScheduleId(), date, cid,
                className(cid), instructorName(cid),r.getSid(),
                studentName(r.getSid()), r.getStatus()};
        }
        
        String[] sessionRow(String[] sch) throws IOException{
            String cid = sch[1].trim();
            int marked = 0;
            for (AttendanceRecord r : records) if
                    (r.getScheduleId().equalsIgnoreCase(sch[0].trim())) 
                marked++;
            return new String[]{sch[0].trim(), cid, className(cid),
                instructorName(cid), sch[3].trim(), sch[4].trim(),
                sch.length>5 ? sch[5].trim() : "", statusOf(sch),
                String.valueOf(registeredIds(cid).size()),
                String.valueOf(marked)};
        }
    }
    
    public String studentName(String sid) throws IOException{
        return new Lookup().studentName(sid);}
    
    //--Pages
    //Page 1:sessions on a date
    public List<String[]> sessionsOn(LocalDate date, String keyword,
            Set<String> statuses)throws IOException{
        Lookup lk= new Lookup();
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        List<String[]> out= new ArrayList<>();
        for (String[] sch : scheduleDAO.getAll()){
            if (sch.length<5 || !sch[2].trim().equals(date.toString()))
                continue; 
            String [] row =lk.sessionRow(sch);
            if (!statuses.isEmpty()&& statuses.stream().
                    noneMatch(s->s.equalsIgnoreCase(row[7])))continue;
            if (matches(row,key,0,1,2,3)) out.add(row);
        }
        return out;
    }
    
    public String[] sessionRow(String scheduleId) throws IOException{
        String[] sch = scheduleDAO.getById(scheduleId.trim());
        return sch == null || sch.length < 5 ? null : new Lookup()
                .sessionRow(sch);
    }
    
    //Page 2: students registered in a session with their attendance status
    public List<String[]> studentsOfSession(String scheduleId, String keyword
    , Set<String> statuses) throws IOException{
        String[] sch = scheduleDAO.getById(scheduleId.trim());
        if (sch==null || sch.length<5) throw new IllegalArgumentException(
        "schedule ID not found: " +scheduleId);
        Lookup lk =new Lookup();
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        List<String[]> out= new ArrayList<>();
        for (String sid : registeredIds(sch[1])){
            String[] st=lk.students.get(sid);
            AttendanceRecord rec =find(scheduleId,sid);
            String[] row ={sid, st == null ? "?": st[1], st==null? "":st[2],
                rec == null ? NOT_MARKED: rec.getStatus(), rec ==null ?"":
                    rec.getAid()};
            if(!statuses.isEmpty()&&statuses.stream().noneMatch(s->s
            .equalsIgnoreCase(row[3]))) continue;
            if(matches(row, key, 0,1,2)) out.add(row);
        }
        return out;
    }
    
    //Page 3: search engine, fields=things that query is matched against
    public List<String[]> search(String query, Set<SearchField> fields,
            Set<String> statuses) throws IOException{
        Lookup lk =new Lookup();
        String key = query == null ? "" : query.trim().toLowerCase();
        Set<SearchField> use= (fields ==null || fields.isEmpty())?
                EnumSet.allOf(SearchField.class):EnumSet.copyOf(fields);
        List<String[]> out= new ArrayList<>();
        for (AttendanceRecord r : lk.records){
            String[]row=lk.detailRow(r);
            if(statuses!=null&&!statuses.isEmpty()&& statuses.stream().
                    noneMatch(s->s.equalsIgnoreCase(row[8])))continue;
            boolean ok=key.isEmpty();
            for(SearchField f:use){
                if(!ok && matches(row,key,columnsOf(f))) ok=true;
            }
            if (ok) out.add(row);
        }
        if (fields!=null && !fields.isEmpty()){
            int sortCol=sortColumn(EnumSet.copyOf(fields).iterator()
                    .next());
            out.sort(Comparator.comparing((String[] r) -> 
            r[sortCol].toLowerCase()));
        }
        return out;
    }
        
    private static int[] columnsOf(SearchField f){
        switch (f){
            case STUDENT: return new int[]{6,7};
            case CLASS: return new int[]{1,3};
            case INSTRUCTOR: return new int[]{5};
            case DISCIPLINE: return new int[]{4};
            default:      return new int[]{2};
                }
    }
    
    private static int sortColumn(SearchField f){
        switch (f){
            case STUDENT: return 7;
            case CLASS: return 3;
            case INSTRUCTOR: return 5;
            case DISCIPLINE: return 4;
            default:      return 2;
        }
    }
    
    private static boolean matches(String[] row, String lowerKey,
            int...  cols){
        if(lowerKey.isEmpty()) return true;
        for (int c:cols) if (row[c].toLowerCase().contains(lowerKey))
            return true;
        return false;
    }
    
    //Overlay: one student's whole history
    public List<String[]> getByStudent (String sid) throws IOException{
        Lookup lk=new Lookup();
        List<String[]> out=new ArrayList<>();
        for (AttendanceRecord r: lk.records) if (r.getSid().
                equalsIgnoreCase(sid.trim())) out.add(
                lk.detailRow(r));
        return out;
    }
    
    public String instructorOfSession(String scheduleId) throws
            IOException{
        Lookup lk=new Lookup();
        String[] sch =lk.schedules.get(scheduleId.trim().toUpperCase());
        return sch ==null ? null : lk.instructorId(sch[1]);
    }
    
    //Overlay:sessions of one instructor with attendance counts
    public List<String[]> instructorHistory(String eid) throws IOException{
        Lookup lk=new Lookup();
        List<String[]> out=new ArrayList<>();
        for (String[] sch : scheduleDAO.getAll()){
            if (sch.length < 5 || !lk.instructorId(sch[1])
                    .equalsIgnoreCase(eid.trim())) continue;
            int[] c=new int[3];
            for(AttendanceRecord r: lk.records){
                if (!r.getScheduleId().equalsIgnoreCase(sch[0].trim()))
                    continue;
                for(int i=0; i<3; i++) if (STATUSES[i].equals(r.getStatus()))
                    c[i]++;
            }
            out.add(new String[]{sch[0].trim(), sch[2].trim(),
                lk.className(sch[1]),statusOf(sch),
                String.valueOf(registeredIds(sch[1]).size()),
                        String.valueOf(c[0]),String.valueOf(c[1]),
                        String.valueOf(c[2])});
        }
        return out;
    }
    
    public String instructorName(String eid) throws IOException{
        String n = new Lookup().employees.get(eid.trim().toUpperCase());
        return n==null ? "?" : n;
    }
    
    //Page 4: Summary by student or by class
    //Rate = (Present + Late) / Total , keyword filters on ID/name
    public List<String[]> summary(boolean byStudent, String keyword)
            throws IOException{
        Lookup lk= new Lookup();
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        Map<String, int []> counts = new LinkedHashMap<>();
        Map<String, String> names= new HashMap<>();
        for (AttendanceRecord r : lk.records){
            String id;
            String name;
            if(byStudent){
                id=r.getSid().toUpperCase();
                name=lk.studentName(id);
            }else{
                String[] sch=lk.schedules.get(r.getScheduleId().toUpperCase());
                if (sch==null) continue;
                id=sch[1].trim().toUpperCase();
                name=lk.className(id);
            }
            int[] c = counts.computeIfAbsent(id, k -> new int[3]);
            for (int i=0; i<3; i++) if (STATUSES[i].equals(r.getStatus())) 
                c[i]++;
            names.put(id, name);
        }
        List<String[]> out = new ArrayList<>();
        for (Map.Entry<String,int[]> e: counts.entrySet()){
            int[]c = e.getValue();
            int total = c[0]+c[1]+c[2];
            String[] row = {e.getKey(), names.get(e.getKey()), 
                String.valueOf(c[0]), String.valueOf(c[1]),
                String.valueOf(c[2]), String.valueOf(total),
                String.format("%.0f", 100.0* (c[0]+c[1])/total)};
            if (matches(row,key,0,1)) out.add(row);
        }
        return out;
    }
}
