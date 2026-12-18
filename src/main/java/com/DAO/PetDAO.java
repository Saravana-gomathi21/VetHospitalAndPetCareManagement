package com.DAO;

import com.models.Pet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PetDAO {

    public boolean addPet(Pet pet) {

        String sql = "INSERT INTO pets "
                + "(owner_id, pet_name, species, breed, date_of_birth, "
                + "gender, weight, blood_group, allergies) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pet.getOwnerId());
            ps.setString(2, pet.getPetName());
            ps.setString(3, pet.getSpecies());
            ps.setString(4, pet.getBreed());

            if (pet.getDateOfBirth() != null) {
                ps.setDate(5, java.sql.Date.valueOf(
                        pet.getDateOfBirth()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setString(6, pet.getGender());
            ps.setBigDecimal(7, pet.getWeight());
            ps.setString(8, pet.getBloodGroup());
            ps.setString(9, pet.getAllergies());

            int rows = ps.executeUpdate();

            if (rows > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        pet.setPetId(rs.getInt(1));
                    }
                }

                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error adding pet: " + e.getMessage());
        }

        return false;
    }

    public List<Pet> getPetsByOwner(int ownerId) {

        List<Pet> pets = new ArrayList<>();

        String sql = "SELECT pet_id, owner_id, pet_name, species, "
                + "breed, date_of_birth, gender, weight, "
                + "blood_group, allergies "
                + "FROM pets WHERE owner_id = ? "
                + "ORDER BY pet_id";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Pet pet = new Pet();

                    pet.setPetId(rs.getInt("pet_id"));
                    pet.setOwnerId(rs.getInt("owner_id"));
                    pet.setPetName(rs.getString("pet_name"));
                    pet.setSpecies(rs.getString("species"));
                    pet.setBreed(rs.getString("breed"));

                    java.sql.Date dob = rs.getDate("date_of_birth");

                    if (dob != null) {
                        pet.setDateOfBirth(dob.toLocalDate());
                    }

                    pet.setGender(rs.getString("gender"));
                    pet.setWeight(rs.getBigDecimal("weight"));
                    pet.setBloodGroup(rs.getString("blood_group"));
                    pet.setAllergies(rs.getString("allergies"));

                    pets.add(pet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving pets: " + e.getMessage());
        }

        return pets;
    }

    public boolean removePet(int petId, int ownerId) {

        String sql = "DELETE FROM pets WHERE pet_id = ? AND owner_id = ?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, petId);
            ps.setInt(2, ownerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Unable to remove pet: " + e.getMessage());
            return false;
        }
    }

}
