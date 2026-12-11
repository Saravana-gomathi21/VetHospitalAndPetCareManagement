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
}
