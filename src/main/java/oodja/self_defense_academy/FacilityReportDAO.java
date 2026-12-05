package oodja.self_defense_academy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacilityReportDAO extends BaseDAO {

    @Override
    public String fileName() { return "facility_report.txt"; }

    @Override
    public String IdPrefix() { return "FR"; }

    @Override
    public String[] columnNames() {
        return new String[]{"Report ID", "FID", "Date", "Title", "Content", "Status"};
    }

    /** New report, dated today, with status Pending. */
    public void addReport(String fid, String title, String content) throws IOException {
        validateReport(fid, title, content);

        String row = String.join("|", fid.trim(), LocalDate.now().toString(), title.trim(), content.trim(), "Pending");
        addNewEntry(row);
    }

    /** Changes the facility, title and content of a Pending report. The ID, date and status are kept. */
    public void updateReport(String id, String fid, String title, String content) throws IOException {
        String[] oldRow = getPendingReport(id);
        validateReport(fid, title, content);

        String updatedRow = String.join("|", oldRow[0].trim(), fid.trim(), oldRow[2].trim(), title.trim(), content.trim(), oldRow[5].trim());
        updateById(oldRow[0].trim(), updatedRow);
    }

    // Deletes a Pending report. 
    public void deleteReport(String id) throws IOException {
        String[] row = getPendingReport(id);
        deleteById(row[0].trim());
    }

    /** Reports whose report ID, facility ID or title contains the keyword (case is ignored). */
    public List<String[]> search(String keyword) throws IOException {
        String k = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<String[]> result = new ArrayList<>();
        for (String[] row : getAll()) {
            if (row.length < 6) continue;   // skip broken lines
            if (row[0].toLowerCase().contains(k) || row[1].toLowerCase().contains(k)|| row[3].toLowerCase().contains(k)) {
                result.add(row);
            }
        }
        return result;
    }
    
    // Facility Search by ID for lookup purposes
    public String SearchFacilityByName(String name) throws IOException{
        // use the filepath to search for file
        Path facilityPath = Path.of("facility.txt");
        
        if(!Files.exists(facilityPath)){
            throw new IllegalArgumentException("File facility.txt does not exist");
        }
        
        for(String row : Files.readAllLines(facilityPath)){
            String[] line = row.split("\\|");
            if (line.length > 1 && line[1].trim().equalsIgnoreCase(name.trim())){
                return line[0].trim();
            }
        }
        return null;
    }

    // Facility lookup the other way round: "F4" -> "Boxing Bay". Returns null if not found.
    // Used when a table row (which shows the FID) is copied into a facility NAME text field.
    public String SearchFacilityNameById(String fid) throws IOException{
        Path facilityPath = Path.of("facility.txt");
        if(fid == null || !Files.exists(facilityPath)){
            return null;
        }

        for(String line : Files.readAllLines(facilityPath)){
            String[] row = line.split("\\|");
            if (row.length > 1 && row[0].trim().equalsIgnoreCase(fid.trim())){   // compare column 0 (FID)
                return row[1].trim();                                             // return column 1 (name)
            }
        }
        return null;
    }

    /** Changes only the status (column 5) of one report. Allowed: Pending, Reviewed, Solved. */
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
        if (row == null || row.length < 6) {
            throw new IllegalArgumentException("Report ID not found: " + id);
        }
        row[5] = status;
        updateById(id, String.join("|", row));
    }

    // Finds a report and makes sure it can still be changed (status Pending)
    private String[] getPendingReport(String id) throws IOException {
        if (isBlank(id)) {
            throw new IllegalArgumentException("Select a report first");
        }
        String[] row = getById(id.trim());
        if (row == null || row.length < 6) {
            throw new IllegalArgumentException("Report ID not found: " + id);
        }
        if (!row[5].trim().equalsIgnoreCase("Pending")) {
            throw new IllegalArgumentException("This report is already " + row[5].trim() + " and can no longer be changed");
        }
        return row;
    }

    // Checks shared by addReport and updateReport
    private void validateReport(String fid, String title, String content) {
        if (isBlank(fid) || isBlank(title) || isBlank(content)) {
            throw new IllegalArgumentException("Facility, title and content must be filled");
        }
        if (fid.contains("|") || title.contains("|") || content.contains("|")) {
            throw new IllegalArgumentException("Fields cannot contain the | character");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
