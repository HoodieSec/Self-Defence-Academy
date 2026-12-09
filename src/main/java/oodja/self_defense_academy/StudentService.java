/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;


import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Leonardo
 */
public class StudentService {
    private final ClassDAO classDAO = new ClassDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final RatingDAO ratingDAO = new RatingDAO();

    // --- CLASSES & BOOKINGS ---
    public List<String[]> getAllClasses() throws IOException {
        return classDAO.getAll();
    }

    public List<String[]> searchClasses(String keyword) throws IOException {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        List<String[]> results = new ArrayList<>();
        for (String[] row : classDAO.getAll()) {
            if (q.isEmpty() || matchesAny(row, q)) {
                results.add(row);
            }
        }
        return results;
    }

    public List<String[]> getStudentBookings(String sid) throws IOException {
        return bookingDAO.getByStudent(sid);
    }

    public void bookClass(Student student, String[] classRow, String date, String time) throws IOException {
        // classRow: CID(0), EID(1), Class_Name(2), Start_Time(3), End_Time(4), Capacity(5), Fee(6), FID(7)
        String cid = classRow[0].trim();
        String className = classRow[2].trim();
        String chosenTime = (time == null || time.isBlank())
                ? (classRow[3].trim() + "-" + classRow[4].trim())
                : time.trim();
        String chosenDate = (date == null || date.isBlank())
                ? LocalDate.now().toString()
                : date.trim();

        String payload = String.join("|",
                student.getSid(),
                cid,
                className,
                chosenDate,
                chosenTime,
                "Booked"
        );
        bookingDAO.addNewEntry(payload);
    }

    public void rescheduleBooking(String bid, String newDate, String newTime) throws IOException {
        String[] existing = bookingDAO.getById(bid);
        if (existing == null) {
            throw new IllegalArgumentException("Booking ID not found: " + bid);
        }
        // existing: BID(0), SID(1), CID(2), Class_Name(3), Date(4), Time(5), Status(6)
        String updated = String.join("|",
                existing[0].trim(),
                existing[1].trim(),
                existing[2].trim(),
                existing[3].trim(),
                newDate.trim(),
                newTime.trim(),
                "Rescheduled"
        );
        bookingDAO.updateById(bid, updated);
    }

    public void cancelBooking(String bid) throws IOException {
        bookingDAO.deleteById(bid);
    }

    // --- PAYMENTS ---
    public List<String[]> getStudentPayments(String sid) throws IOException {
        List<String[]> list = new ArrayList<>();
        for (String[] row : paymentDAO.getAll()) {
            if (row.length >= 7 && row[6].trim().equalsIgnoreCase(sid)) {
                list.add(row);
            }
        }
        return list;
    }

    public List<String[]> searchStudentPayments(String sid, String keyword) throws IOException {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        List<String[]> list = new ArrayList<>();
        for (String[] row : getStudentPayments(sid)) {
            if (q.isEmpty() || matchesAny(row, q)) {
                list.add(row);
            }
        }
        return list;
    }

    public void addPayment(Student student, String amount, String date, String status, String method, String cid) throws IOException {
        // PaymentDAO columns after PID: Student_Name, Ammount, Date, Status, Method, SID, CID
        String payload = String.join("|",
                student.getname().trim(),
                amount.trim(),
                date.trim(),
                status.trim(),
                method.trim(),
                student.getSid().trim(),
                cid.trim()
        );
        paymentDAO.addNewEntry(payload);
    }

    // --- INSTRUCTOR RATINGS ---
    public List<String[]> getAllRatings() throws IOException {
        return ratingDAO.getAll();
    }

    public void addRating(String sid, String eid, String score) throws IOException {
        // RatingDAO columns after RID: EID, Score, SID
        String payload = String.join("|", eid.trim(), score.trim(), sid.trim());
        ratingDAO.addNewEntry(payload);
    }

    private boolean matchesAny(String[] row, String query) {
        for (String cell : row) {
            if (cell != null && cell.toLowerCase().contains(query)) {
                return true;
            }
        }
        return false;
    }
}
