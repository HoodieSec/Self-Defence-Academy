package oodja.self_defense_academy;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes facility_report.txt.
 * Format: FR_ID|FID|EID|Report_Date|Title|Report Content|status
 *         (EID = the employee who wrote the report)
 *
 * Add     -> addReport(eid, fid, title, content)
 * View    -> getAll()  (from BaseDAO, every report)
 *            getByReporter(eid)  (only one employee's reports)
 * Status  -> updateStatus(id, newStatus)
 * Delete  -> deleteById(id)  (from BaseDAO)
 */
public class FacilityReportDAO extends BaseDAO {

    @Override
    public String fileName() { return "facility_report.txt"; }

    @Override
    public String IdPrefix() { return "FR"; }

    @Override
    public String[] columnNames() {
        return new String[]{"Report ID", "FID", "Reported By", "Date", "Title", "Content", "Status"};
    }

    /** New report from the given employee, dated today, with status Pending. */
    public void addReport(String eid, String fid, String title, String content) throws IOException {
        if (isBlank(eid) || isBlank(fid) || isBlank(title) || isBlank(content)) {
            throw new IllegalArgumentException("Reporter, facility, title and content must be filled");
        }
        if (eid.contains("|") || fid.contains("|") || title.contains("|") || content.contains("|")) {
            throw new IllegalArgumentException("Fields cannot contain the | character");
        }
        String row = String.join("|", fid.trim(), eid.trim(), LocalDate.now().toString(), title.trim(), content.trim(), "Pending");
        addNewEntry(row);
    }

    /** Reports written by one employee (column 2 = EID). */
    public List<String[]> getByReporter(String eid) throws IOException {
        List<String[]> result = new ArrayList<>();
        for (String[] row : getAll()) {
            if (row.length > 2 && row[2].trim().equalsIgnoreCase(eid.trim())) {
                result.add(row);
            }
        }
        return result;
    }

    /** Changes only the status (column 6) of one report. Allowed: Pending, Reviewed, Solved. */
    public void updateStatus(String id, String newStatus) throws IOException {
        String status;
        if (newStatus == null) {
            status = null;
        } else if (newStatus.trim().equalsIgnoreCase("Pending")) {
            status = "Pending";
        } else if (newStatus.trim().equalsIgnoreCase("Reviewed")) {
            status = "Reviewed";
        } else if (newStatus.trim().equalsIgnoreCase("Solved")) {
            status = "Solved";
        } else {
            status = null;
        }
        if (status == null) {
            throw new IllegalArgumentException("Status must be Pending, Reviewed or Solved");
        }

        String[] row = getById(id);
        if (row == null || row.length < 7) {
            throw new IllegalArgumentException("Report ID not found: " + id);
        }
        row[6] = status;
        updateById(id, String.join("|", row));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
