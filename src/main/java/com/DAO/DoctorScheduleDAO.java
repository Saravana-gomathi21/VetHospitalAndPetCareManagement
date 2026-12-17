package com.DAO;

import com.models.DoctorSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DoctorScheduleDAO {

    public boolean addSchedule(DoctorSchedule schedule, int slotDuration) {

        if (!schedule.getEndTime().isAfter(schedule.getStartTime())
                || slotDuration <= 0
                || !"working".equals(schedule.getScheduleType())) {
            return false;
        }

        String scheduleSql = "INSERT INTO doctor_schedules "
                + "(doctor_id, schedule_date, start_time, end_time, "
                + "schedule_type, is_active) VALUES (?, ?, ?, ?, ?, TRUE)";

        String slotSql = "INSERT INTO doctor_slots "
                + "(doctor_id, schedule_id, slot_start, slot_end, slot_status) "
                + "VALUES (?, ?, ?, ?, 'available')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int scheduleId;

                try (PreparedStatement ps = con.prepareStatement(
                        scheduleSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, schedule.getDoctorId());
                    ps.setDate(2, java.sql.Date.valueOf(schedule.getScheduleDate()));
                    ps.setTime(3, Time.valueOf(schedule.getStartTime()));
                    ps.setTime(4, Time.valueOf(schedule.getEndTime()));
                    ps.setString(5, schedule.getScheduleType());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        scheduleId = rs.getInt(1);
                    }
                }

                LocalDateTime start = LocalDateTime.of(
                        schedule.getScheduleDate(), schedule.getStartTime());

                LocalDateTime end = LocalDateTime.of(
                        schedule.getScheduleDate(), schedule.getEndTime());

                try (PreparedStatement ps = con.prepareStatement(slotSql)) {

                    while (!start.plusMinutes(slotDuration).isAfter(end)) {

                        LocalDateTime slotEnd = start.plusMinutes(slotDuration);

                        ps.setInt(1, schedule.getDoctorId());
                        ps.setInt(2, scheduleId);
                        ps.setTimestamp(3, java.sql.Timestamp.valueOf(start));
                        ps.setTimestamp(4, java.sql.Timestamp.valueOf(slotEnd));

                        ps.addBatch();
                        start = slotEnd;
                    }

                    ps.executeBatch();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error adding schedule: " + e.getMessage());
            return false;
        }
    }

    public List<DoctorSchedule> getDoctorSchedules(int doctorId) {

        List<DoctorSchedule> schedules = new ArrayList<>();

        String sql = "SELECT * FROM doctor_schedules "
                + "WHERE doctor_id = ? ORDER BY schedule_date";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    DoctorSchedule schedule = new DoctorSchedule();

                    schedule.setScheduleId(rs.getInt("schedule_id"));
                    schedule.setDoctorId(rs.getInt("doctor_id"));
                    schedule.setScheduleDate(
                            rs.getDate("schedule_date").toLocalDate());
                    schedule.setStartTime(
                            rs.getTime("start_time").toLocalTime());
                    schedule.setEndTime(
                            rs.getTime("end_time").toLocalTime());
                    schedule.setScheduleType(rs.getString("schedule_type"));
                    schedule.setActive(rs.getBoolean("is_active"));

                    schedules.add(schedule);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing schedules: " + e.getMessage());
        }

        return schedules;
    }

    public boolean updateSchedule(DoctorSchedule schedule) {

        String sql = "UPDATE doctor_schedules SET start_time = ?, "
                + "end_time = ?, schedule_type = ? "
                + "WHERE schedule_id = ? AND doctor_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTime(1, Time.valueOf(schedule.getStartTime()));
            ps.setTime(2, Time.valueOf(schedule.getEndTime()));
            ps.setString(3, schedule.getScheduleType());
            ps.setInt(4, schedule.getScheduleId());
            ps.setInt(5, schedule.getDoctorId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating schedule: " + e.getMessage());
            return false;
        }
    }

    public boolean deactivateSchedule(int scheduleId, int doctorId) {

        String sql = "UPDATE doctor_schedules SET is_active = FALSE "
                + "WHERE schedule_id = ? AND doctor_id = ?";

        String slotSql = "UPDATE doctor_slots SET slot_status = 'blocked' "
                + "WHERE schedule_id = ? AND slot_status = 'available'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql);
                 PreparedStatement slotPs = con.prepareStatement(slotSql)) {

                ps.setInt(1, scheduleId);
                ps.setInt(2, doctorId);

                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                slotPs.setInt(1, scheduleId);
                slotPs.executeUpdate();

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error deactivating schedule: " + e.getMessage());
            return false;
        }
    }
}

