package oodja.self_defense_academy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class InstructorRatingDAO extends BaseDAO {

    @Override
    public String fileName() { return "instructor_rating.txt"; }

    @Override
    public String IdPrefix() { return "R"; }

    @Override
    public String[] columnNames() {
        return new String[]{"Rating ID", "Instructor ID", "Rating", "Rated By"};
    }

    // Create new rating 
    public void addRating(String eid, String rating, String ratedBy) throws IOException {
        if (eid == null || eid.isBlank() || ratedBy == null || ratedBy.isBlank()) {
            throw new IllegalArgumentException("Instructor and rater must be filled");
        }
        int score = parseRating(rating);
        addNewEntry(String.join("|", eid.trim(), String.valueOf(score), ratedBy.trim()));
    }

    // Update rating value
    public void updateRating(String id, String newRating) throws IOException {
        int score = parseRating(newRating);
        String[] row = getById(id);
        if (row == null || row.length < 4) {
            throw new IllegalArgumentException("ID not found: " + id);
        }
        row[2] = String.valueOf(score);
        updateById(id, String.join("|", row));
    }

    // Search Rating by Instructor
    public List<String[]> getByInstructor(String eid) throws IOException {
        List<String[]> result = new ArrayList();
        for (String[] row : getAll()) {
            if (row.length > 1 && row[1].trim().equalsIgnoreCase(eid.trim())) {
                result.add(row);
            }
        }
        return result;
    }

    // Find Average Rating 
    public double averageRating(String eid) throws IOException {
        int total = 0, count = 0;
        for (String[] row : getByInstructor(eid)) {
            try {
                total += Integer.parseInt(row[2].trim());
                count++;
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                continue;
            }
        }
        return count == 0 ? 0 : (double) total / count;
    }

    private static int parseRating(String rating) {
        int score;
        try {
            score = Integer.parseInt(rating.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Rating must be a whole number from 1 to 5");
        }
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating must be from 1 to 5");
        }
        return score;
    }
}
