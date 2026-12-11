package com.models;

public class Vet {
    int doctorId;
    String liscenseNumber;
    String qualification;

    void viewAppointments(){

    }

    boolean proccessAppointments(){
        return false;
    }

    boolean addRecords(){
        return false;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public String getLiscenseNumber() {
        return liscenseNumber;
    }

    public String getQualification() {
        return qualification;
    }
}
