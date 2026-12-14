package com.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PetDAO {

    public int addPet(int ownerId, String petName,
                      String species, String breed,
                      Date dateOfBirth, String gender,
                      double weight, String bloodGroup,
                      String allergies) {

        String sql = "INSERT INTO pets "
                + "(owner_id, pet_name, species, breed, date_of_birth, "
                + "gender, weight, blood_group, allergies) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, ownerId);
            ps.setString(2, petName);
            ps.setString(3, species);
            ps.setString(4, breed);
            ps.setDate(5, dateOfBirth);
            ps.setString(6, gender);
            ps.setDouble(7, weight);
            ps.setString(8, bloodGroup);
            ps.setString(9, allergies);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Pet registration failed: " + e.getMessage());
        }

        return -1;
    }

    public void viewPet(int petId) {

        String sql = "SELECT * FROM pets WHERE pet_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, petId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("Pet ID: " + rs.getInt("pet_id"));
                    System.out.println("Owner ID: " + rs.getInt("owner_id"));
                    System.out.println("Name: " + rs.getString("pet_name"));
                    System.out.println("Species: " + rs.getString("species"));
                    System.out.println("Breed: " + rs.getString("breed"));
                    System.out.println("Date of Birth: " + rs.getDate("date_of_birth"));
                    System.out.println("Gender: " + rs.getString("gender"));
                    System.out.println("Weight: " + rs.getDouble("weight"));
                    System.out.println("Blood Group: " + rs.getString("blood_group"));
                    System.out.println("Allergies: " + rs.getString("allergies"));
                } else {
                    System.out.println("Pet not found");
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to view pet: " + e.getMessage());
        }
    }

    public ArrayList<String> getPetsByOwner(int ownerId) {

        ArrayList<String> pets = new ArrayList<>();

        String sql = "SELECT pet_id, pet_name, species, breed "
                + "FROM pets WHERE owner_id = ? ORDER BY pet_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String pet = "Pet ID: " + rs.getInt("pet_id")
                            + ", Name: " + rs.getString("pet_name")
                            + ", Species: " + rs.getString("species")
                            + ", Breed: " + rs.getString("breed");

                    pets.add(pet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to fetch pets: " + e.getMessage());
        }

        return pets;
    }

    public boolean updatePet(int petId, String petName,
                             String species, String breed,
                             Date dateOfBirth, String gender,
                             double weight, String bloodGroup,
                             String allergies) {

        String sql = "UPDATE pets SET pet_name = ?, species = ?, "
                + "breed = ?, date_of_birth = ?, gender = ?, "
                + "weight = ?, blood_group = ?, allergies = ? "
                + "WHERE pet_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, petName);
            ps.setString(2, species);
            ps.setString(3, breed);
            ps.setDate(4, dateOfBirth);
            ps.setString(5, gender);
            ps.setDouble(6, weight);
            ps.setString(7, bloodGroup);
            ps.setString(8, allergies);
            ps.setInt(9, petId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Pet update failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deletePet(int petId) {

        String sql = "DELETE FROM pets WHERE pet_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, petId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Pet deletion failed: " + e.getMessage());
            return false;
        }
    }
}