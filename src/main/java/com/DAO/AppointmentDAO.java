package com.DAO;

import com.models.Appointment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    // Owner books an appointment. It waits for receptionist approval.
    public boolean bookByOwner(int ownerId, Appointment appointment) {

        String slotSql = "SELECT doctor_id, slot_status FROM doctor_slots "
                + "WHERE slot_id = ? FOR UPDATE";

        String petSql = "SELECT pet_id FROM pets "
                + "WHERE pet_id = ? AND owner_id = ?";

        String insertSql = "INSERT INTO appointments "
                + "(pet_id, doctor_id, slot_id, appointment_type, "
                + "priority, reason, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'pending')";

        String updateSlotSql = "UPDATE doctor_slots SET slot_status = 'booked' "
                + "WHERE slot_id = ? AND slot_status = 'available'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check whether the pet belongs to this owner.
                try (PreparedStatement ps = con.prepareStatement(petSql)) {

                    ps.setInt(1, appointment.getPetId());
                    ps.setInt(2, ownerId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Lock the slot so another booking cannot take it.
                int doctorId;

                try (PreparedStatement ps = con.prepareStatement(slotSql)) {

                    ps.setLong(1, appointment.getSlotId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !"available".equals(rs.getString("slot_status"))) {
                            con.rollback();
                            return false;
                        }

                        doctorId = rs.getInt("doctor_id");
                    }
                }

                appointment.setDoctorId(doctorId);

                try (PreparedStatement ps = con.prepareStatement(updateSlotSql)) {

                    ps.setLong(1, appointment.getSlotId());

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        insertSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, appointment.getPetId());
                    ps.setInt(2, doctorId);
                    ps.setLong(3, appointment.getSlotId());
                    ps.setString(4, appointment.getAppointmentType());
                    ps.setString(5, appointment.getPriority());
                    ps.setString(6, appointment.getReason());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            appointment.setAppointmentId(rs.getLong(1));
                        }
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error booking appointment: " + e.getMessage());
            return false;
        }
    }

    // Receptionist directly creates an approved appointment.
    public boolean addByReceptionist(Appointment appointment) {

        String slotSql = "SELECT doctor_id, slot_status FROM doctor_slots "
                + "WHERE slot_id = ? FOR UPDATE";

        String insertSql = "INSERT INTO appointments "
                + "(pet_id, doctor_id, slot_id, appointment_type, "
                + "priority, reason, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'booked')";

        String updateSlotSql = "UPDATE doctor_slots SET slot_status = 'booked' "
                + "WHERE slot_id = ? AND slot_status = 'available'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int doctorId;

                try (PreparedStatement ps = con.prepareStatement(slotSql)) {

                    ps.setLong(1, appointment.getSlotId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !"available".equals(rs.getString("slot_status"))) {
                            con.rollback();
                            return false;
                        }

                        doctorId = rs.getInt("doctor_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(updateSlotSql)) {

                    ps.setLong(1, appointment.getSlotId());

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                    ps.setInt(1, appointment.getPetId());
                    ps.setInt(2, doctorId);
                    ps.setLong(3, appointment.getSlotId());
                    ps.setString(4, appointment.getAppointmentType());
                    ps.setString(5, appointment.getPriority());
                    ps.setString(6, appointment.getReason());

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error adding appointment: " + e.getMessage());
            return false;
        }
    }

    // Receptionist approves an owner's online booking.
    public boolean approveAppointment(long appointmentId) {

        String sql = "UPDATE appointments SET status = 'booked' "
                + "WHERE appointment_id = ? AND status = 'pending'";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, appointmentId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error approving appointment: " + e.getMessage());
            return false;
        }
    }

    // Receptionist views appointments waiting for approval.
    public List<Appointment> getPendingAppointments() {

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT * FROM appointments "
                + "WHERE status = 'pending' ORDER BY booked_at";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                appointments.add(mapAppointment(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error viewing pending appointments: "
                    + e.getMessage());
        }

        return appointments;
    }

    // Owner views appointments for their pets.
    public List<Appointment> getOwnerAppointments(int ownerId) {

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT a.* FROM appointments a "
                + "JOIN pets p ON a.pet_id = p.pet_id "
                + "WHERE p.owner_id = ? ORDER BY a.booked_at DESC";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    appointments.add(mapAppointment(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing owner appointments: "
                    + e.getMessage());
        }

        return appointments;
    }

    // Owner cancels their own appointment.
    public boolean cancelByOwner(int ownerId, long appointmentId,
            String cancellationReason) {

        String sql = "UPDATE appointments a "
                + "JOIN pets p ON a.pet_id = p.pet_id "
                + "SET a.status = 'cancelled', "
                + "a.cancelled_at = CURRENT_TIMESTAMP, "
                + "a.cancellation_reason = ? "
                + "WHERE a.appointment_id = ? AND p.owner_id = ? "
                + "AND a.status IN ('pending', 'booked')";

        return cancelAppointment(sql, appointmentId,
                cancellationReason, ownerId, true);
    }

    // Receptionist cancels an appointment.
    public boolean cancelByReceptionist(long appointmentId,
            String cancellationReason) {

        String sql = "UPDATE appointments SET status = 'cancelled', "
                + "cancelled_at = CURRENT_TIMESTAMP, "
                + "cancellation_reason = ? "
                + "WHERE appointment_id = ? "
                + "AND status IN ('pending', 'booked')";

        return cancelAppointment(sql, appointmentId,
                cancellationReason, 0, false);
    }

    private boolean cancelAppointment(String sql, long appointmentId,
            String reason, int ownerId,
            boolean checkOwner) {

        String slotSql = "SELECT slot_id FROM appointments "
                + "WHERE appointment_id = ? FOR UPDATE";

        String releaseSql = "UPDATE doctor_slots SET slot_status = 'available' "
                + "WHERE slot_id = ? AND slot_status = 'booked'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                long slotId;

                try (PreparedStatement ps = con.prepareStatement(slotSql)) {

                    ps.setLong(1, appointmentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        slotId = rs.getLong("slot_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, reason);
                    ps.setLong(2, appointmentId);

                    if (checkOwner) {
                        ps.setInt(3, ownerId);
                    }

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(releaseSql)) {
                    ps.setLong(1, slotId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error cancelling appointment: " + e.getMessage());
            return false;
        }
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

    public List<Appointment> getAllAppointments() {

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT appointment_id, pet_id, doctor_id, slot_id, "
                + "appointment_type, priority, reason, status, booked_at, "
                + "cancelled_at, cancellation_reason "
                + "FROM appointments ORDER BY booked_at DESC";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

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
                        rs.getString("cancellation_reason")
                );

                appointments.add(appointment);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving appointments: " + e.getMessage());
        }

        return appointments;
    }
}
