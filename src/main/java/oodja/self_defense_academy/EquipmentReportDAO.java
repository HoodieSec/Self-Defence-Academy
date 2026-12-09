/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package oodja.self_defense_academy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class EquipmentReportDAO {

    public static final int LOW_STOCK = 10;

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final FacilityReportDAO facilityLookup = new FacilityReportDAO();

    public String[] equipmentSummaryColumns() {
        return new String[]{"Category", "Item Types", "Total Stock", "Low Stock Items"};
    }

    public String[] facilitySummaryColumns() {
        return new String[]{"Facility ID", "Facility Name", "Item Types", "Total Stock", "Low Stock Items"};
    }

    public List<String[]> ViewEquipmentSummary() throws IOException {
        return SearchEquipmentSummary("");
    }

    public List<String[]> ViewFacilitySummary() throws IOException {
        return SearchFacilitySummary("");
    }
    public List<String[]> SearchEquipmentSummary(String keyword) throws IOException {
        String k = (keyword == null) ? "" : keyword.trim().toLowerCase();

        Map<String, int[]> totals = new LinkedHashMap<>();
        for (String[] row : equipmentDAO.getAll()) {
            int qty = readQty(row);
            if (qty < 0) continue; 
            String category = row[2].trim();
            if (!k.isEmpty() && !category.toLowerCase().contains(k)) continue;
            addTo(totals, category, qty);
        }

        List<String[]> result = new ArrayList<>();
        for (Map.Entry<String, int[]> e : totals.entrySet()) {
            int[] t = e.getValue();
            result.add(new String[]{e.getKey(), String.valueOf(t[0]), String.valueOf(t[1]), String.valueOf(t[2])});
        }
        return result;
    }

    public List<String[]> SearchFacilitySummary(String keyword) throws IOException {
        String k = (keyword == null) ? "" : keyword.trim().toLowerCase();

        Map<String, int[]> totals = new LinkedHashMap<>();
        for (String[] row : equipmentDAO.getAll()) {
            int qty = readQty(row);
            if (qty < 0) continue;
            addTo(totals, row[4].trim(), qty);
        }

        List<String[]> result = new ArrayList<>();
        for (Map.Entry<String, int[]> e : totals.entrySet()) {
            String fid = e.getKey();
            String name = facilityLookup.SearchFacilityNameById(fid);
            if (name == null) name = "(unknown)";
            if (!k.isEmpty() && !fid.toLowerCase().contains(k) && !name.toLowerCase().contains(k)) continue;

            int[] t = e.getValue();
            result.add(new String[]{fid, name, String.valueOf(t[0]), String.valueOf(t[1]), String.valueOf(t[2])});
        }
        return result;
    }

    public int[] OverallTotals() throws IOException {
        int[] all = new int[3];
        for (String[] row : equipmentDAO.getAll()) {
            int qty = readQty(row);
            if (qty < 0) continue;
            all[0]++;
            all[1] += qty;
            if (qty < LOW_STOCK) all[2]++;
        }
        return all;
    }

    private void addTo(Map<String, int[]> totals, String key, int qty) {
        int[] t = totals.computeIfAbsent(key, x -> new int[3]);
        t[0]++;
        t[1] += qty;
        if (qty < LOW_STOCK) t[2]++;
    }

    private int readQty(String[] row) {
        if (row.length < 5) return -1;
        try {
            return Integer.parseInt(row[3].trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}