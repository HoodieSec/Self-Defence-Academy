/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import oodja.self_defense_academy.AttendanceDAO.SearchField;

/**
 *
 * @author maximilian richie
 */

public class AttendanceDAOTest {
    
    interface Step {void run() throws Exception;}
    
    private static final Path TEMP_DIR = Path.of("test_temp");   // inside the project (working directory)
    private static final Path TEMP_FILE = TEMP_DIR.resolve("test_attendance.txt");
    
    private static AttendanceDAO dao;
    private static String path;
    
    private static void eq(Object expected, Object actual){
        if (!java.util.Objects.equals(expected, actual)){
            throw new AssertionError("expected <"+expected+"> but was<" +actual+
                    ">");
        }
    }
    
    private static void isTrue(boolean condition){
        if(!condition) throw new AssertionError("expected true");
    }
    
    private static void isFalse(boolean condition){
        if (condition) throw new AssertionError("expected false");
    }
    
    private static void rejects(Step step){
        try{
            step.run();
        } catch (IllegalArgumentException expected){
            return;
        } catch (Exception other){
            throw new AssertionError("wrong exception:" + other);
        }
        throw new AssertionError("expected IllegalArgumentException but "
                + "nothing was thrown");
    }
    
    private static void setUp() throws Exception{
        Files.createDirectories(TEMP_DIR);
        Files.deleteIfExists(TEMP_FILE);   // every test starts with an empty file
        path = TEMP_FILE.toString();
        dao = new AttendanceDAO(path);
        dao.setToday(LocalDate.of(2026, 12, 5));
    }
    
    public static void main(String[] args){
        Map<String, Step> tests = new LinkedHashMap<>();
                tests.put("addStoresRecordWithGeneratedId", AttendanceDAOTest::addStoresRecordWithGeneratedId);
        tests.put("dataSurvivesReloadFromTextFile", AttendanceDAOTest::dataSurvivesReloadFromTextFile);
        tests.put("plainTextLinesAreReadAndKept", AttendanceDAOTest::plainTextLinesAreReadAndKept);
        tests.put("duplicateRecordIsRejected", AttendanceDAOTest::duplicateRecordIsRejected);
        tests.put("invalidStatusIsRejected", AttendanceDAOTest::invalidStatusIsRejected);
        tests.put("blankOrUnknownIdsAreRejected", AttendanceDAOTest::blankOrUnknownIdsAreRejected);
        tests.put("unregisteredStudentIsRejected", AttendanceDAOTest::unregisteredStudentIsRejected);
        tests.put("futureAndCancelledSessionsAreRejected", AttendanceDAOTest::futureAndCancelledSessionsAreRejected);
        tests.put("updateChangesStatusAndRejectsBadInput", AttendanceDAOTest::updateChangesStatusAndRejectsBadInput);
        tests.put("markAddsThenUpdates", AttendanceDAOTest::markAddsThenUpdates);
        tests.put("registeredStudentsComeFromPayments", AttendanceDAOTest::registeredStudentsComeFromPayments);
        tests.put("sessionsOnADateAreListedAndFiltered", AttendanceDAOTest::sessionsOnADateAreListedAndFiltered);
        tests.put("searchByFieldsAndStatus", AttendanceDAOTest::searchByFieldsAndStatus);
        tests.put("summaryCountsByStudentAndClass", AttendanceDAOTest::summaryCountsByStudentAndClass);
        tests.put("historyForStudentAndInstructor", AttendanceDAOTest::historyForStudentAndInstructor);
        tests.put("officerDelegatesToDao", AttendanceDAOTest::officerDelegatesToDao);
        
        int passed = 0, failed = 0;
        for (Map.Entry<String, Step> t : tests.entrySet()) {
            try {
                setUp();
                t.getValue().run();
                passed++;
                System.out.println("PASS  " + t.getKey());
            } catch (Throwable e) {
                failed++;
                System.out.println("FAIL  " + t.getKey() + " -> " + e);
            }
        }
        try {   // remove the temporary file and folder
            Files.deleteIfExists(TEMP_FILE);
            Files.deleteIfExists(TEMP_DIR);
        } catch (Exception e) {
            System.out.println("Could not delete " + TEMP_DIR + ": " + e);
        }
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
    
    //tests
        
    static void addStoresRecordWithGeneratedId() throws Exception {
        AttendanceRecord r = dao.add("SCH2", "S1", "present");
        eq("A1", r.getAid());
        eq("Present", r.getStatus());
        eq("A2", dao.add("SCH2", "S2", "Late").getAid());
    }

    static void dataSurvivesReloadFromTextFile() throws Exception {
        dao.add("SCH2", "S1", "Absent");
        AttendanceDAO again = new AttendanceDAO(path);
        eq(1, again.getAll().size());
        eq("Absent", again.getById("A1").getStatus());
    }

    static void plainTextLinesAreReadAndKept() throws Exception {
        Files.writeString(TEMP_FILE, "A1|SCH1|S2|Absent\nA2|SCH2|S1|Late\n");
        eq(2, dao.getAll().size());
        eq("Late", dao.getById("A2").getStatus());
        eq("A3", dao.add("SCH3", "S1", "Present").getAid());
        eq(3, new AttendanceDAO(path).getAll().size());
        // the file stays readable | separated text
        isTrue(Files.readString(TEMP_FILE).contains("A3|SCH3|S1|Present"));
    }

    static void duplicateRecordIsRejected() throws Exception {
        dao.add("SCH2", "S1", "Present");
        rejects(() -> dao.add("SCH2", "S1", "Late"));
    }

    static void invalidStatusIsRejected() {
        rejects(() -> dao.add("SCH2", "S1", "Sleeping"));
        rejects(() -> dao.add("SCH2", "S1", ""));
    }

    static void blankOrUnknownIdsAreRejected() {
        rejects(() -> dao.add("", "S1", "Present"));
        rejects(() -> dao.add("SCH2", " ", "Present"));
        rejects(() -> dao.add("SCH999", "S1", "Present"));
        rejects(() -> dao.add("SCH2|", "S1", "Present"));
    }

    static void unregisteredStudentIsRejected() {
        // S3 never booked class C1
        rejects(() -> dao.add("SCH2", "S3", "Present"));
    }

    static void futureAndCancelledSessionsAreRejected() {
        rejects(() -> dao.add("SCH4", "S1", "Present"));   // 2026-12-07, not happened yet
        rejects(() -> dao.add("SCH6", "S1", "Present"));   // cancelled
    }

    static void updateChangesStatusAndRejectsBadInput() throws Exception {
        dao.add("SCH2", "S1", "Present");
        eq("Late", dao.update("A1", "Late").getStatus());
        eq("Late", new AttendanceDAO(path).getById("A1").getStatus());
        rejects(() -> dao.update("A99", "Late"));
        rejects(() -> dao.update("A1", "Nope"));
    }

    static void markAddsThenUpdates() throws Exception {
        dao.mark("SCH2", "S1", "Present");
        dao.mark("SCH2", "S1", "Absent");
        eq(1, dao.getAll().size());
        eq("Absent", dao.find("SCH2", "S1").getStatus());
    }

    static void registeredStudentsComeFromPayments() throws Exception {
        isTrue(dao.registeredIds("C1").contains("S1"));
        isTrue(dao.registeredIds("C1").contains("S2"));
        isFalse(dao.registeredIds("C1").contains("S3"));
        List<String[]> rows = dao.studentsOfSession("SCH2", "", Set.of());
        eq(2, rows.size());
        eq(AttendanceDAO.NOT_MARKED, rows.get(0)[3]);
    }

    static void sessionsOnADateAreListedAndFiltered() throws Exception {
        List<String[]> day = dao.sessionsOn(LocalDate.of(2026, 12, 7), "", Set.of());
        eq(1, day.size());
        eq("SCH4", day.get(0)[0]);
        isTrue(dao.sessionsOn(LocalDate.of(2026, 12, 7), "", Set.of("Cancelled")).isEmpty());
        isTrue(dao.sessionsOn(LocalDate.of(2000, 1, 1), "", Set.of()).isEmpty());
    }

    static void searchByFieldsAndStatus() throws Exception {
        dao.add("SCH2", "S1", "Present");
        dao.add("SCH2", "S2", "Absent");
        eq(2, dao.search("", EnumSet.noneOf(SearchField.class), Set.of()).size());
        eq(1, dao.search("ahmad", EnumSet.of(SearchField.STUDENT), Set.of()).size());
        eq(2, dao.search("cursed", EnumSet.of(SearchField.DISCIPLINE), Set.of()).size());
        eq(2, dao.search("itadori", EnumSet.of(SearchField.INSTRUCTOR), Set.of()).size());
        eq(2, dao.search("2026-11-10", EnumSet.of(SearchField.DATE), Set.of()).size());
        eq(1, dao.search("", EnumSet.noneOf(SearchField.class), Set.of("Absent")).size());
        isTrue(dao.search("zzz", EnumSet.noneOf(SearchField.class), Set.of()).isEmpty());
        // a student name must not match when only INSTRUCTOR is ticked
        isTrue(dao.search("ahmad", EnumSet.of(SearchField.INSTRUCTOR), Set.of()).isEmpty());
    }

    static void summaryCountsByStudentAndClass() throws Exception {
        dao.add("SCH2", "S1", "Present");
        dao.add("SCH2", "S2", "Late");
        dao.add("SCH1", "S2", "Absent");   // class C2
        List<String[]> byStudent = dao.summary(true, "");
        eq(2, byStudent.size());
        String[] s2 = null;
        for (String[] r : byStudent) if (r[0].equals("S2")) s2 = r;
        isTrue(s2 != null);
        eq("0", s2[2]);   // attended
        eq("1", s2[3]);   // late
        eq("1", s2[4]);   // absent
        eq("2", s2[5]);   // total
        List<String[]> byClass = dao.summary(false, "C1");
        eq(1, byClass.size());
        eq("2", byClass.get(0)[5]);
        isTrue(dao.summary(true, "nobody").isEmpty());
    }

    static void historyForStudentAndInstructor() throws Exception {
        dao.add("SCH2", "S1", "Present");
        eq(1, dao.getByStudent("S1").size());
        isTrue(dao.getByStudent("S5").isEmpty());
        eq("E10", dao.instructorOfSession("SCH2"));
        List<String[]> hist = dao.instructorHistory("E10");
        eq(2, hist.size());                       // SCH2 and SCH4 are both class C1
        String[] sch2 = null;
        for (String[] r : hist) if (r[0].equals("SCH2")) sch2 = r;
        isTrue(sch2 != null);
        eq("1", sch2[5]);                         // one Present
    }

    static void officerDelegatesToDao() throws Exception {
        Attendance_Officer ao = new Attendance_Officer("E5", "Jonas", "j@mail.com", "addr", "012", "pw", dao);
        eq("Attendance Officer", ao.getRole());
        ao.recordAttendance("SCH2", "S1", "Present");
        eq("Present", ao.viewAttendance("A1").getStatus());
        ao.updateAttendance("A1", "Late");
        eq(1, ao.searchAttendance("ahmad", EnumSet.of(SearchField.STUDENT), Set.of("Late")).size());
        eq(1, ao.createAttendanceSummary(true, "").size());
        isTrue(ao.viewAttendance("A404") == null);
    }
}