
package com.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

public class VaccinationDAO {

    public void showPets() {

        String sql = "SELECT p.pet_id, p.pet_name, p.species, o.owner_name "
                + "FROM pets p "
                + "JOIN owners o ON p.owner_id = o.owner_id "
                + "ORDER BY p.pet_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== REGISTERED PETS ==========");

            while (rs.next()) {
                System.out.println(
                        "Pet ID: " + rs.getInt("pet_id")
                        + " | Pet: " + rs.getString("pet_name")
                        + " | Species: " + rs.getString("species")
                        + " | Owner: " + rs.getString("owner_name"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public boolean scheduleVaccination(
            int petId,
            int doctorId,
            String vaccineName,
            LocalDate nextDueDate,
            String notes) {

        String sql = "INSERT INTO vaccinations "
                + "(pet_id, doctor_id, vaccine_name, administered_date, "
                + "next_due_date, status, notes) "
                + "VALUES (?, ?, ?, NULL, ?, 'pending', ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, petId);
            ps.setInt(2, doctorId);
            ps.setString(3, vaccineName);
            ps.setDate(4, Date.valueOf(nextDueDate));
            ps.setString(5, notes);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Unable to schedule vaccination: " + e.getMessage());
            return false;
        }
    }

    public void viewDoctorVaccinations(int doctorId) {

        String sql = "SELECT v.vaccination_id, p.pet_name, "
                + "v.vaccine_name, v.administered_date, "
                + "v.next_due_date, v.status, v.notes "
                + "FROM vaccinations v "
                + "JOIN pets p ON v.pet_id = p.pet_id "
                + "WHERE v.doctor_id = ? "
                + "ORDER BY v.next_due_date";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== MY VACCINATION RECORDS ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("--------------------------------");
                    System.out.println("Vaccination ID: " + rs.getLong("vaccination_id"));
                    System.out.println("Pet Name: " + rs.getString("pet_name"));
                    System.out.println("Vaccine: " + rs.getString("vaccine_name"));
                    System.out.println("Administered: " + rs.getDate("administered_date"));
                    System.out.println("Next Due: " + rs.getDate("next_due_date"));
                    System.out.println("Status: " + rs.getString("status"));
                    System.out.println("Notes: " + rs.getString("notes"));
                }

                if (!found) {
                    System.out.println("No vaccination records found.");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public boolean markVaccinationAdministered(
            long vaccinationId, int doctorId) {

        String sql = "UPDATE vaccinations "
                + "SET administered_date = CURDATE(), status = 'completed' "
                + "WHERE vaccination_id = ? "
                + "AND doctor_id = ? "
                + "AND status = 'pending'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, vaccinationId);
            ps.setInt(2, doctorId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void viewOwnerVaccinations(int ownerId) {

        String sql = "SELECT v.vaccination_id, p.pet_name, "
                + "v.vaccine_name, v.administered_date, "
                + "v.next_due_date, "
                + "CASE WHEN v.status = 'pending' "
                + "AND v.next_due_date < CURDATE() "
                + "THEN 'OVERDUE' ELSE v.status END AS display_status "
                + "FROM vaccinations v "
                + "JOIN pets p ON v.pet_id = p.pet_id "
                + "WHERE p.owner_id = ? "
                + "ORDER BY v.next_due_date";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== MY VACCINATION SCHEDULE ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("--------------------------------");
                    System.out.println("Pet: " + rs.getString("pet_name"));
                    System.out.println("Vaccine: " + rs.getString("vaccine_name"));
                    System.out.println("Administered: " + (rs.getDate("administered_date") == null ? "Not Yet" : rs.getDate("administered_date")));
                    System.out.println("Next Due: " + rs.getDate("next_due_date"));
                    System.out.println("Status: " + rs.getString("display_status"));
                }

                if (!found) {
                    System.out.println("No vaccination schedules found.");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
