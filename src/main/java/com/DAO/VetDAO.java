package com.DAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.models.Vet;

public class VetDAO {

    public boolean registerDoctor(int roleId, String username, String passwordHash, String liscense,String qualification, int experience, BigDecimal consultationFee) {
        String userSql = "INSERT INTO users (role_id, username, password_hash) VALUES (?, ?, ?)";
        String ownerSql = "INSERT INTO doctors (user_id, doctor_name, license_number, qualification, experience_years, consultation_fee, active_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            int userId;
            try (PreparedStatement ps = con.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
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
            int doctorId;
            try (PreparedStatement ps = con.prepareStatement(ownerSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setString(2, username);
                ps.setString(3, liscense);
                ps.setString(4, qualification);
                ps.setInt(5, experience);
                ps.setBigDecimal(6, consultationFee);
                ps.setInt(7, 0);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Owner ID was not generated");
                    }
                    doctorId = rs.getInt(1);
                }
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    System.out.println(rollbackError.getMessage());
                }
            }
            System.out.println("Owner registration failed: " + e.getMessage());
            return false;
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

    public Vet getVetById(int doctorId) {
        String sql = "SELECT * FROM doctors WHERE doctor_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Vet vet = new Vet();
                    vet.setDoctorId(rs.getInt("doctor_id"));
                    vet.setDoctorName(rs.getString("doctor_name"));
                    vet.setLiscenseNumber(rs.getString("license_number"));
                    vet.setQualification(rs.getString("qualification"));
                    vet.setExperienceYear(rs.getInt("experience_years"));
                    vet.setConsultationFees(rs.getBigDecimal("consultation_fee"));
                    vet.setStatus(rs.getBoolean("active_status"));
                    return vet;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding vet: " + e.getMessage());
        }
        return null;
    }

    public List<Vet> getAllVets() {
        List<Vet> vets = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE active_status = TRUE";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vet vet = new Vet();
                vet.setDoctorId(rs.getInt("doctor_id"));
                vet.setDoctorName(rs.getString("doctor_name"));
                vet.setLiscenseNumber(rs.getString("license_number"));
                vet.setQualification(rs.getString("qualification"));
                vet.setExperienceYear(rs.getInt("experience_years"));
                vet.setConsultationFees(rs.getBigDecimal("consultation_fee"));
                vet.setStatus(rs.getBoolean("active_status"));
                vets.add(vet);
            }
        } catch (SQLException e) {
            System.out.println("Error viewing vets: " + e.getMessage());
        }
        return vets;
    }

    public boolean updateVet(Vet vet) {
        String sql = "UPDATE doctors SET doctor_name = ?, license_number = ?, qualification = ?, experience_years = ?, consultation_fee = ? WHERE doctor_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vet.getDoctorName());
            ps.setString(2, vet.getLiscenseNumber());
            ps.setString(3, vet.getQualification());
            ps.setInt(4, vet.getExperienceYear());
            ps.setBigDecimal(5, vet.getConsultationFees());
            ps.setInt(6, vet.getDoctorId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating vet: " + e.getMessage());
            return false;
        }
    }

    public boolean deactivateVet(int doctorId) {
        String sql = "UPDATE doctors SET active_status = FALSE WHERE doctor_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deactivating vet: " + e.getMessage());
            return false;
        }
    }

    public boolean activateVet(int doctorId) {
        String sql = "UPDATE doctors SET active_status = TRUE WHERE doctor_id = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error activating vet: " + e.getMessage());
            return false;
        }
    }

    public static String[] printVet(){
        ArrayList<String>result = new ArrayList<>();
        String sql = "SELECT * FROM doctors";
        String res[] = null;
        try(Connection con = DBConnection.getConnection();PreparedStatement ps = con.prepareStatement(sql)){
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()){
                    result.add(rs.getString("doctor_name"));
                }
                res = new String[result.size()];
                for (int i = 0; i < result.size(); i++) {
                    res[i] = result.get(i);
                }
            }catch(SQLException e){
                System.out.println("Unable to view doctors : " + e.getMessage());
            }
        }catch(SQLException e){
            System.out.println("DB Error: " + e.getMessage());
        }
        return res;
    }
}
