package com.models;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    int appointmentId;
    LocalDate appointmentDate;
    LocalTime appointmentStarTime;
    LocalTime appointmentEndTime;
    String status;
    int priority;

    boolean book(){
        return false;
    }

    boolean cancel(){
        return false;
    }

    boolean reschedule(){
        return false;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getAppointmentEndTime() {
        return appointmentEndTime;
    }

    public void setAppointmentEndTime(LocalTime appointmentEndTime) {
        this.appointmentEndTime = appointmentEndTime;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public LocalTime getAppointmentStarTime() {
        return appointmentStarTime;
    }

    public void setAppointmentStarTime(LocalTime appointmentStarTime) {
        this.appointmentStarTime = appointmentStarTime;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
