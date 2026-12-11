package com.models;

import java.time.LocalDate;

public class Report {
    int recordId;
    LocalDate recordDate;
    String diagnosis;
    String prescription;
    String treatMent;


    boolean addRecord(){
        return false;
    }

    void viewRecord(){
        
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public int getRecordId() {
        return recordId;
    }

    public String getTreatMent() {
        return treatMent;
    }

    public void setTreatMent(String treatMent) {
        this.treatMent = treatMent;
    }

}
