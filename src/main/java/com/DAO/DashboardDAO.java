
package com.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

public class DashboardDAO {

    public void showAdminDashboard() {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM pets) AS total_pets, "
                + "(SELECT COUNT(*) FROM owners) AS total_owners, "
                + "(SELECT COUNT(*) FROM doctors WHERE active_status = TRUE) AS total_doctors";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("\n================================");
                System.out.println("       ADMIN DASHBOARD");
                System.out.println("================================");
                System.out.println("Total Pets   : " + rs.getInt("total_pets"));
                System.out.println("Total Owners : " + rs.getInt("total_owners"));
                System.out.println("Total Doctors: " + rs.getInt("total_doctors"));
                System.out.println("================================");
            }

        } catch (SQLException e) {
            System.out.println("Unable to load admin dashboard: " + e.getMessage());
        }
    }

    public void showOwnerDashboard(int ownerId) {

        String sql = "SELECT "
                + "(SELECT COALESCE(SUM(paid_amount), 0) FROM bills "
                + "WHERE owner_id = ? AND booking_id IS NOT NULL) AS total_spent, "
                + "(SELECT COUNT(*) FROM pets WHERE owner_id = ?) AS total_pets, "
                + "(SELECT COUNT(*) FROM appointments a "
                + "JOIN pets p ON a.pet_id = p.pet_id "
                + "WHERE p.owner_id = ?) AS total_appointments";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);
            ps.setInt(2, ownerId);
            ps.setInt(3, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    BigDecimal totalSpent = rs.getBigDecimal("total_spent");

                    System.out.println("\n================================");
                    System.out.println("       OWNER DASHBOARD");
                    System.out.println("================================");
                    System.out.println("Total Spent for Pet Care : Rs. " + totalSpent);
                    System.out.println("Total Registered Pets    : " + rs.getInt("total_pets"));
                    System.out.println("Total Appointments       : " + rs.getInt("total_appointments"));
                    System.out.println("================================");
                }
            }

            showNextVaccine(con, ownerId);

        } catch (SQLException e) {
            System.out.println("Unable to load owner dashboard: " + e.getMessage());
        }
    }

    private void showNextVaccine(Connection con, int ownerId) throws SQLException {

        String sql = "SELECT p.pet_name, v.vaccine_name, v.next_due_date "
                + "FROM vaccinations v "
                + "JOIN pets p ON v.pet_id = p.pet_id "
                + "WHERE p.owner_id = ? "
                + "AND v.status = 'pending' "
                + "AND v.next_due_date IS NOT NULL "
                + "ORDER BY v.next_due_date ASC "
                + "LIMIT 1";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n---------- NEXT VACCINE ----------");

                if (rs.next()) {
                    System.out.println("Pet Name   : " + rs.getString("pet_name"));
                    System.out.println("Vaccine    : " + rs.getString("vaccine_name"));
                    System.out.println("Due Date   : " + rs.getDate("next_due_date"));
                } else {
                    System.out.println("No upcoming vaccine schedule found.");
                }

                System.out.println("================================");
            }
        }
    }
}
