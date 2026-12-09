/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package oodja.self_defense_academy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class EquipmentDAO extends BaseDAO {

    @Override
    public String fileName() {
        return "equipment.txt";
    }

    @Override
    public String IdPrefix() {
        return "E";
    }

    @Override
    public String[] columnNames() {
        return new String[]{"E_ID", "Name", "Category", "Stock Qty", "Facility ID"};
    }

    public void CreateNewEquipment(String name, String category, String stockQty, String FID) throws IOException {
        validateEquipment(name, category, stockQty, FID);

        String newEntry = String.join("|", name.trim(), category.trim(), stockQty.trim(), FID.trim());
        addNewEntry(newEntry);
    }

    public void updateQuantity(String EID, String stockQty) throws IOException {
      
        checkQuantity(stockQty);

        String[] oldRow = getById(EID.trim());
        if (oldRow == null) {
            throw new IllegalArgumentException("Equipment ID not found: " + EID);
        }
        String updatedRow = String.join("|", oldRow[0].trim(), oldRow[1].trim(), oldRow[2].trim(),
                stockQty.trim(), oldRow[4].trim());
        updateById(EID.trim(), updatedRow);
    }

    public List<String[]> search(String keyword, boolean byName, boolean byQty, boolean byCategory) throws IOException {
        if (keyword == null || keyword.isBlank()) {
            return getAll();
        }
        String k = keyword.trim().toLowerCase();

        List<Integer> cols = new ArrayList<>();
        if (byName) cols.add(1);
        if (byCategory) cols.add(2);
        if (byQty) cols.add(3);
        if (cols.isEmpty()) {
            for (int i = 0; i < 5; i++) cols.add(i);
        }

        List<String[]> result = new ArrayList<>();
        for (String[] row : getAll()) {
            for (int c : cols) {
                if (row.length > c && row[c].toLowerCase().contains(k)) {
                    result.add(row);
                    break;
                }
            }
        }
        return result;
    }

    private void validateEquipment(String name, String category, String stockQty, String FID) {
        if (name == null || name.isBlank() || category == null || category.isBlank()
                || stockQty == null || stockQty.isBlank() || FID == null || FID.isBlank()) {
            throw new IllegalArgumentException("Fields cannot Be blank");
        }
       
        checkQuantity(stockQty);
    }

    private void checkQuantity(String stockQty) {
        if (stockQty == null || stockQty.isBlank()) {
            throw new IllegalArgumentException("Quantity cannot be blank");
        }
        int qty;
        try {
            qty = Integer.parseInt(stockQty.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number");
        }
        if (qty < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }
}
