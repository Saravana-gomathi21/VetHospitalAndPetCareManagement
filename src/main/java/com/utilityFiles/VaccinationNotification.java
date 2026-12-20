
package com.utilityFiles;

import com.DAO.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.concurrent.*;

public class VaccinationNotification {

    public static void sendNewVaccineNotification(
            int petId, String vaccineName, LocalDate nextDueDate) {

        String sql = "SELECT o.owner_name, o.email, p.pet_name " +
                     "FROM pets p " +
                     "JOIN owners o ON p.owner_id = o.owner_id " +
                     "WHERE p.pet_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, petId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String email = rs.getString("email");

                    if (email == null || email.isBlank()) {
                        System.out.println("Owner email not available.");
                        return;
                    }

                    boolean sent = VaccineMail.sendVaccineSchedule(
                        email,
                        rs.getString("owner_name"),
                        rs.getString("pet_name"),
                        vaccineName,
                        nextDueDate.toString()
                    );

                    if (sent) {
                        System.out.println("New vaccination email sent.");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Notification error: " + e.getMessage());
        }
    }

    public static void sendTwoDayReminders() {

        String sql = "SELECT v.vaccination_id, v.vaccine_name, " +
                     "v.next_due_date, p.pet_name, o.owner_name, o.email " +
                     "FROM vaccinations v " +
                     "JOIN pets p ON v.pet_id = p.pet_id " +
                     "JOIN owners o ON p.owner_id = o.owner_id " +
                     "WHERE v.status = 'pending' " +
                     "AND v.next_due_date = CURDATE() + INTERVAL 2 DAY " +
                     "AND v.reminder_sent_at IS NULL";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                long vaccinationId = rs.getLong("vaccination_id");
                String email = rs.getString("email");

                if (email == null || email.isBlank()) {
                    continue;
                }

                boolean sent = VaccineMail.sendVaccineSchedule(
                    email,
                    rs.getString("owner_name"),
                    rs.getString("pet_name"),
                    rs.getString("vaccine_name"),
                    rs.getDate("next_due_date").toString()
                );

                if (sent) {

                    String update = "UPDATE vaccinations " +
                                    "SET reminder_sent_at = CURRENT_TIMESTAMP " +
                                    "WHERE vaccination_id = ? " +
                                    "AND reminder_sent_at IS NULL";

                    try (PreparedStatement updatePs =
                                 con.prepareStatement(update)) {

                        updatePs.setLong(1, vaccinationId);
                        updatePs.executeUpdate();
                    }

                    System.out.println("Reminder sent for vaccination ID: "
                            + vaccinationId);
                }
            }

        } catch (SQLException e) {
            System.out.println("Reminder error: " + e.getMessage());
        }
    }

    public static void startDailyReminder() {

        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(
            VaccinationNotification::sendTwoDayReminders,
            0,
            24,
            TimeUnit.HOURS
        );
    }
}
