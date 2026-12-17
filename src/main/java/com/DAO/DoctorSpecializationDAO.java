
package com.DAO;

import com.models.Specialization;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DoctorSpecializationDAO {

    public boolean addSpecializationForDoctor(int doctorId, String specializationName, String description) {
        String doctorSql = "SELECT doctor_id FROM doctors "
                + "WHERE doctor_id = ? AND active_status = TRUE FOR UPDATE";
        String searchSql = "SELECT specialization_id FROM specializations "
                + "WHERE specialization_name = ? LIMIT 1";
        String insertSql = "INSERT INTO specializations "+"(specialization_name, description) VALUES (?, ?)";
        String mappingSql = "INSERT INTO doctor_specializations "
                + "(doctor_id, specialization_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check whether the doctor exists and is active.
                try (PreparedStatement ps = con.prepareStatement(doctorSql)) {

                    ps.setInt(1, doctorId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                int specializationId = 0;

                // Check whether the specialization already exists.
                try (PreparedStatement ps = con.prepareStatement(searchSql)) {

                    ps.setString(1, specializationName);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            specializationId = rs.getInt("specialization_id");
                        }
                    }
                }

                // Create it only if it does not already exist.
                if (specializationId == 0) {

                    try (PreparedStatement ps = con.prepareStatement(
                            insertSql, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, specializationName);
                        ps.setString(2, description);

                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                specializationId = rs.getInt(1);
                            }
                        }
                    }
                }

                // Associate the specialization with the doctor.
                try (PreparedStatement ps = con.prepareStatement(mappingSql)) {

                    ps.setInt(1, doctorId);
                    ps.setInt(2, specializationId);

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error adding specialization: " + e.getMessage());
            return false;
        }
    }

    // Doctor selects an already existing specialization.
    public boolean addExistingSpecialization(
            int doctorId, int specializationId) {

        String sql = "INSERT INTO doctor_specializations "
                + "(doctor_id, specialization_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setInt(2, specializationId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error associating specialization: "
                    + e.getMessage());
            return false;
        }
    }

    // View all specializations belonging to a doctor.
    public List<Specialization> getDoctorSpecializations(int doctorId) {

        List<Specialization> specializations = new ArrayList<>();

        String sql = "SELECT s.* FROM specializations s "
                + "JOIN doctor_specializations ds "
                + "ON s.specialization_id = ds.specialization_id "
                + "WHERE ds.doctor_id = ? "
                + "ORDER BY s.specialization_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Specialization specialization = new Specialization();

                    specialization.setSpecializationId(
                            rs.getInt("specialization_id"));

                    specialization.setSpecializationName(
                            rs.getString("specialization_name"));

                    specialization.setDescription(
                            rs.getString("description"));

                    specializations.add(specialization);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing specializations: "
                    + e.getMessage());
        }

        return specializations;
    }

    // View every available specialization.
    public List<Specialization> getAllSpecializations() {

        List<Specialization> specializations = new ArrayList<>();

        String sql = "SELECT * FROM specializations "
                + "ORDER BY specialization_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Specialization specialization = new Specialization();

                specialization.setSpecializationId(
                        rs.getInt("specialization_id"));

                specialization.setSpecializationName(
                        rs.getString("specialization_name"));

                specialization.setDescription(
                        rs.getString("description"));

                specializations.add(specialization);
            }

        } catch (SQLException e) {
            System.out.println("Error viewing all specializations: "
                    + e.getMessage());
        }

        return specializations;
    }

    // Remove a specialization from a doctor's profile.
    public boolean removeSpecialization(int doctorId, int specializationId) {

        String sql = "DELETE FROM doctor_specializations "
                + "WHERE doctor_id = ? AND specialization_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setInt(2, specializationId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error removing specialization: "
                    + e.getMessage());
            return false;
        }
    }
}
