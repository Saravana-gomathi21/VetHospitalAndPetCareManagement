package com.models;

import java.math.BigDecimal;

public class Vet {
    int doctorId;
    String doctorName;
    String liscenseNumber;
    String qualification;
    int experienceYear;
    boolean status;
    BigDecimal consultationFees;
    String specialization;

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

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public void setLiscenseNumber(String liscenseNumber) {
        this.liscenseNumber = liscenseNumber;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public int getExperienceYear() {
        return experienceYear;
    }

    public void setExperienceYear(int experienceYear) {
        this.experienceYear = experienceYear;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean getStatus(){
        return this.status;
    }

    public void setConsultationFees(BigDecimal consultationFees) {
        this.consultationFees = consultationFees;
    }

    public BigDecimal getConsultationFees() {
        return consultationFees;
    }   

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
