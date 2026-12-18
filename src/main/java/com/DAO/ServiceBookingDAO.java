
package com.DAO;

import com.models.ServiceBooking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceBookingDAO {

    public boolean bookService(ServiceBooking booking) {
        String checkPet = "SELECT pet_id FROM pets "
                + "WHERE pet_id = ? AND owner_id = ?";

        String checkService = "SELECT base_price FROM pet_care_services "
                + "WHERE service_id = ? AND active_status = TRUE";

        String checkOverlap = "SELECT booking_id FROM service_bookings "
                + "WHERE pet_id = ? AND status NOT IN ('cancelled', 'completed') "
                + "AND booking_start < ? AND booking_end > ?";

        String insert = "INSERT INTO service_bookings "
                + "(service_id, pet_id, owner_id, booking_start, booking_end, "
                + "actual_price, status, special_instructions) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'booked', ?)";

        if (booking.getBookingStart() == null
                || booking.getBookingEnd() == null
                || !booking.getBookingEnd().isAfter(booking.getBookingStart())) {
            System.out.println("Invalid booking date or time.");
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(checkPet)) {
                    ps.setInt(1, booking.getPetId());
                    ps.setInt(2, booking.getOwnerId());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Pet does not belong to this owner.");
                            con.rollback();
                            return false;
                        }
                    }
                }

                java.math.BigDecimal price;

                try (PreparedStatement ps = con.prepareStatement(checkService)) {
                    ps.setInt(1, booking.getServiceId());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Service is not available.");
                            con.rollback();
                            return false;
                        }

                        price = rs.getBigDecimal("base_price");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(checkOverlap)) {
                    ps.setInt(1, booking.getPetId());
                    ps.setTimestamp(2, Timestamp.valueOf(booking.getBookingEnd()));
                    ps.setTimestamp(3, Timestamp.valueOf(booking.getBookingStart()));

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("This pet already has a booking during that time.");
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1, booking.getServiceId());
                    ps.setInt(2, booking.getPetId());
                    ps.setInt(3, booking.getOwnerId());
                    ps.setTimestamp(4, Timestamp.valueOf(booking.getBookingStart()));
                    ps.setTimestamp(5, Timestamp.valueOf(booking.getBookingEnd()));
                    ps.setBigDecimal(6, price);
                    ps.setString(7, booking.getSpecialInstructions());

                    int result = ps.executeUpdate();

                    if (result > 0) {
                        con.commit();
                        return true;
                    }
                }

                con.rollback();
                return false;

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Error booking service: " + e.getMessage());
                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

    public List<ServiceBooking> getOwnerBookings(int ownerId) {
        List<ServiceBooking> bookings = new ArrayList<>();

        String sql = "SELECT sb.*, pcs.service_name, p.pet_name "
                + "FROM service_bookings sb "
                + "JOIN pet_care_services pcs ON sb.service_id = pcs.service_id "
                + "JOIN pets p ON sb.pet_id = p.pet_id "
                + "WHERE sb.owner_id = ? "
                + "ORDER BY sb.booking_start DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving owner bookings: " + e.getMessage());
        }

        return bookings;
    }

    public List<ServiceBooking> getAllBookings() {
        List<ServiceBooking> bookings = new ArrayList<>();

        String sql = "SELECT sb.*, pcs.service_name, p.pet_name, o.owner_name "
                + "FROM service_bookings sb "
                + "JOIN pet_care_services pcs ON sb.service_id = pcs.service_id "
                + "JOIN pets p ON sb.pet_id = p.pet_id "
                + "JOIN owners o ON sb.owner_id = o.owner_id "
                + "ORDER BY sb.booking_start DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ServiceBooking booking = mapBooking(rs);
                booking.setOwnerName(rs.getString("owner_name"));
                bookings.add(booking);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving all bookings: " + e.getMessage());
        }

        return bookings;
    }

    public boolean cancelOwnerBooking(long bookingId, int ownerId) {
        String sql = "UPDATE service_bookings SET status = 'cancelled' "
                + "WHERE booking_id = ? AND owner_id = ? AND status = 'booked' "
                + "AND booking_start > NOW()";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, bookingId);
            ps.setInt(2, ownerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error cancelling booking: " + e.getMessage());
            return false;
        }
    }

    public boolean updateBookingStatus(long bookingId, String status) {
        if (!status.equals("booked")
                && !status.equals("in_progress")
                && !status.equals("completed")
                && !status.equals("cancelled")) {
            System.out.println("Invalid booking status.");
            return false;
        }

        String sql = "UPDATE service_bookings SET status = ? "
                + "WHERE booking_id = ? AND status <> 'cancelled'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, bookingId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating booking status: " + e.getMessage());
            return false;
        }
    }

    private ServiceBooking mapBooking(ResultSet rs) throws SQLException {
        ServiceBooking booking = new ServiceBooking();

        booking.setBookingId(rs.getLong("booking_id"));
        booking.setServiceId(rs.getInt("service_id"));
        booking.setPetId(rs.getInt("pet_id"));
        booking.setOwnerId(rs.getInt("owner_id"));
        booking.setServiceName(rs.getString("service_name"));
        booking.setPetName(rs.getString("pet_name"));

        Timestamp start = rs.getTimestamp("booking_start");
        Timestamp end = rs.getTimestamp("booking_end");

        if (start != null) {
            booking.setBookingStart(start.toLocalDateTime());
        }

        if (end != null) {
            booking.setBookingEnd(end.toLocalDateTime());
        }

        booking.setActualPrice(rs.getBigDecimal("actual_price"));
        booking.setStatus(rs.getString("status"));
        booking.setSpecialInstructions(rs.getString("special_instructions"));

        return booking;
    }
}
