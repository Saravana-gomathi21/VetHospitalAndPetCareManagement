package com.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OwnerDAO {

    public int registerOwner(int roleId, String username,
                             String passwordHash, String ownerName,
                             String phone, String email, String address) {

        String userSql = "INSERT INTO users "
                + "(role_id, username, password_hash) VALUES (?, ?, ?)";

        String ownerSql = "INSERT INTO owners "
                + "(user_id, owner_name, phone, email, address) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int userId;

            try (PreparedStatement ps = con.prepareStatement(
                    userSql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, roleId);
                ps.setString(2, username);
                ps.setString(3, passwordHash);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("User ID was not generated");
                    }

                    userId = rs.getInt(1);
                }
            }

            int ownerId;

            try (PreparedStatement ps = con.prepareStatement(
                    ownerSql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, userId);
                ps.setString(2, ownerName);
                ps.setString(3, phone);
                ps.setString(4, email);
                ps.setString(5, address);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Owner ID was not generated");
                    }

                    ownerId = rs.getInt(1);
                }
            }

            con.commit();
            return ownerId;

        } catch (SQLException e) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    System.out.println(rollbackError.getMessage());
                }
            }

            System.out.println("Owner registration failed: " + e.getMessage());
            return -1;

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    public void viewOwner(int ownerId) {

        String sql = "SELECT o.owner_id, o.owner_name, o.phone, "
                + "o.email, o.address, u.username, u.account_status "
                + "FROM owners o JOIN users u ON o.user_id = u.user_id "
                + "WHERE o.owner_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("Owner ID: " + rs.getInt("owner_id"));
                    System.out.println("Name: " + rs.getString("owner_name"));
                    System.out.println("Phone: " + rs.getString("phone"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Address: " + rs.getString("address"));
                    System.out.println("Username: " + rs.getString("username"));
                    System.out.println("Status: " + rs.getString("account_status"));
                } else {
                    System.out.println("Owner not found");
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to view owner: " + e.getMessage());
        }
    }

    public boolean updateOwner(int ownerId, String name,
                               String phone, String email,
                               String address) {

        String sql = "UPDATE owners SET owner_name = ?, phone = ?, "
                + "email = ?, address = ? WHERE owner_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, address);
            ps.setInt(5, ownerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Owner update failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteOwner(int ownerId) {

        String sql = "DELETE FROM owners WHERE owner_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Owner deletion failed: " + e.getMessage());
            return false;
        }
    }
}
