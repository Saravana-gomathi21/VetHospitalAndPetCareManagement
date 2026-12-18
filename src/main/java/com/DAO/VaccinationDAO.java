package com.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VaccinationDAO {

    public void viewOwnerVaccinations(int ownerId) {

        String sql = "SELECT v.vaccination_id, p.pet_name, "
                + "v.vaccine_name, v.administered_date, "
                + "v.next_due_date, v.status, v.notes "
                + "FROM vaccinations v "
                + "JOIN pets p ON v.pet_id = p.pet_id "
                + "WHERE p.owner_id = ? "
                + "ORDER BY v.next_due_date";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                System.out.println("\n========== VACCINATION SCHEDULES ==========");

                while (rs.next()) {

                    found = true;

                    System.out.println("\nVaccination ID: "
                            + rs.getLong("vaccination_id"));
                    System.out.println("Pet: "
                            + rs.getString("pet_name"));
                    System.out.println("Vaccine: "
                            + rs.getString("vaccine_name"));
                    System.out.println("Administered: "
                            + rs.getDate("administered_date"));
                    System.out.println("Next Due: "
                            + rs.getDate("next_due_date"));
                    System.out.println("Status: "
                            + rs.getString("status"));
                    System.out.println("Notes: "
                            + rs.getString("notes"));
                    System.out.println("--------------------------------");
                }

                if (!found) {
                    System.out.println("No vaccination records found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving vaccinations: " + e.getMessage());
        }
    }
}