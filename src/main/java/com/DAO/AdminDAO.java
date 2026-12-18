package com.DAO;

import com.models.UserManagement;
import com.models.Vet;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public boolean removeDoctor(int doctorId) {

        String findSql = "SELECT user_id FROM doctors WHERE doctor_id = ?";
        String doctorSql = "UPDATE doctors SET active_status = FALSE WHERE doctor_id = ?";
        String userSql = "UPDATE users SET account_status = 'inactive' WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement ps = con.prepareStatement(findSql)) {
                    ps.setInt(1, doctorId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        userId = rs.getInt("user_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(doctorSql)) {
                    ps.setInt(1, doctorId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(userSql)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Error removing doctor: " + e.getMessage());
                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

    public List<UserManagement> getAllUsers() {

        List<UserManagement> users = new ArrayList<>();

        String sql = "SELECT u.user_id, u.username, r.role_name, "
                + "u.account_status "
                + "FROM users u "
                + "JOIN roles r ON u.role_id = r.role_id "
                + "ORDER BY u.user_id";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                UserManagement user = new UserManagement();

                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setRoleName(rs.getString("role_name"));
                user.setAccountStatus(rs.getString("account_status"));

                users.add(user);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving users: " + e.getMessage());
        }

        return users;
    }

    public boolean updateUserStatus(int userId, String status, int currentAdminId) {

        if (!status.equalsIgnoreCase("active")
                && !status.equalsIgnoreCase("inactive")) {
            return false;
        }

        if (userId == currentAdminId) {
            System.out.println("You cannot deactivate your own account.");
            return false;
        }

        String sql = "UPDATE users SET account_status = ? "
                + "WHERE user_id = ? "
                + "AND role_id = (SELECT role_id FROM roles WHERE role_name <> 'admin')";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status.toLowerCase());
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating user status: " + e.getMessage());
            return false;
        }
    }

    public List<Vet> getActiveDoctors() {

        List<Vet> doctors = new ArrayList<>();

        String sql = "SELECT doctor_id, doctor_name, license_number "
                + "FROM doctors "
                + "WHERE active_status = TRUE "
                + "ORDER BY doctor_id";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Vet vet = new Vet();

                vet.setDoctorId(rs.getInt("doctor_id"));
                vet.setDoctorName(rs.getString("doctor_name"));
                vet.setLiscenseNumber(rs.getString("license_number"));

                doctors.add(vet);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving doctors: " + e.getMessage());
        }

        return doctors;
    }
}
