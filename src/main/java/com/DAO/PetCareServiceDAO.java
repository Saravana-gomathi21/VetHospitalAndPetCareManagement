
package com.DAO;

import com.models.PetCareService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PetCareServiceDAO {

    public boolean addService(PetCareService service) {
        String sql = "INSERT INTO pet_care_services "
                + "(service_name, service_category, description, base_price) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getServiceCategory());
            ps.setString(3, service.getDescription());
            ps.setBigDecimal(4, service.getBasePrice());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding service: " + e.getMessage());
            return false;
        }
    }

    public List<PetCareService> getAllServices() {
        List<PetCareService> services = new ArrayList<>();

        String sql = "SELECT * FROM pet_care_services ORDER BY service_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PetCareService service = new PetCareService();

                service.setServiceId(rs.getInt("service_id"));
                service.setServiceName(rs.getString("service_name"));
                service.setServiceCategory(rs.getString("service_category"));
                service.setDescription(rs.getString("description"));
                service.setBasePrice(rs.getBigDecimal("base_price"));
                service.setActiveStatus(rs.getBoolean("active_status"));

                services.add(service);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving services: " + e.getMessage());
        }

        return services;
    }

    public List<PetCareService> getAvailableServices() {
        List<PetCareService> services = new ArrayList<>();

        String sql = "SELECT * FROM pet_care_services "
                + "WHERE active_status = TRUE ORDER BY service_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PetCareService service = new PetCareService();

                service.setServiceId(rs.getInt("service_id"));
                service.setServiceName(rs.getString("service_name"));
                service.setServiceCategory(rs.getString("service_category"));
                service.setDescription(rs.getString("description"));
                service.setBasePrice(rs.getBigDecimal("base_price"));
                service.setActiveStatus(rs.getBoolean("active_status"));

                services.add(service);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving available services: " + e.getMessage());
        }

        return services;
    }

    public boolean updateService(PetCareService service) {
        String sql = "UPDATE pet_care_services SET "
                + "service_name = ?, service_category = ?, "
                + "description = ?, base_price = ? "
                + "WHERE service_id = ? AND active_status = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getServiceCategory());
            ps.setString(3, service.getDescription());
            ps.setBigDecimal(4, service.getBasePrice());
            ps.setInt(5, service.getServiceId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating service: " + e.getMessage());
            return false;
        }
    }

    public boolean deactivateService(int serviceId) {
        String sql = "UPDATE pet_care_services SET active_status = FALSE "
                + "WHERE service_id = ? AND active_status = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, serviceId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deactivating service: " + e.getMessage());
            return false;
        }
    }
}
