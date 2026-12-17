package com.DAO;

import com.models.Appointment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class DoctorAppointmentDAO {
    public List<Appointment> getDoctorAppointments(int doctorId) {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT a.* FROM appointments a "
                + "JOIN doctor_slots ds ON a.slot_id = ds.slot_id "
                + "WHERE a.doctor_id = ? "
                + "AND a.status IN ('booked', 'in_progress') "
                + "ORDER BY CASE a.priority "
                + "WHEN 'emergency' THEN 1 "
                + "WHEN 'high' THEN 2 "
                + "ELSE 3 END, ds.slot_start";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    appointments.add(mapAppointment(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing doctor appointments: "
                    + e.getMessage());
        }

        return appointments;
    }

    // Doctor starts a consultation.
    public boolean startAppointment(int doctorId, long appointmentId) {

        String sql = "UPDATE appointments SET status = 'in_progress' "
                + "WHERE appointment_id = ? AND doctor_id = ? "
                + "AND status = 'booked'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, appointmentId);
            ps.setInt(2, doctorId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error starting appointment: " + e.getMessage());
            return false;
        }
    }

    // Doctor completes a consultation.
    public boolean completeAppointment(int doctorId, long appointmentId) {

        String sql = "UPDATE appointments SET status = 'completed' "
                + "WHERE appointment_id = ? AND doctor_id = ? "
                + "AND status = 'in_progress'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, appointmentId);
            ps.setInt(2, doctorId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error completing appointment: " + e.getMessage());
            return false;
        }
    }

    // View a particular appointment belonging to the doctor.
    public Appointment getAppointmentById(int doctorId, long appointmentId) {

        String sql = "SELECT * FROM appointments "
                + "WHERE doctor_id = ? AND appointment_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setLong(2, appointmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapAppointment(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding appointment: " + e.getMessage());
        }

        return null;
    }

    private Appointment mapAppointment(ResultSet rs) throws SQLException {

        Appointment appointment = new Appointment();

        appointment.setAppointmentId(rs.getLong("appointment_id"));
        appointment.setPetId(rs.getInt("pet_id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setSlotId(rs.getLong("slot_id"));
        appointment.setAppointmentType(rs.getString("appointment_type"));
        appointment.setPriority(rs.getString("priority"));
        appointment.setReason(rs.getString("reason"));
        appointment.setStatus(rs.getString("status"));

        Timestamp bookedAt = rs.getTimestamp("booked_at");
        if (bookedAt != null) {
            appointment.setBookedAt(bookedAt.toLocalDateTime());
        }

        Timestamp cancelledAt = rs.getTimestamp("cancelled_at");
        if (cancelledAt != null) {
            appointment.setCancelledAt(cancelledAt.toLocalDateTime());
        }

        appointment.setCancellationReason(
                rs.getString("cancellation_reason"));

        return appointment;
    }
}
