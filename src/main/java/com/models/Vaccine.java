package com.models;

import java.time.LocalDate;

public class Vaccine {
    int vaccinationId;
    String vaccineName;
    LocalDate vaccinatedDate;
    LocalDate nextDueDate;
    String status;

    boolean updateVaccination(){
        return false;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getVaccinatedDate() {
        return vaccinatedDate;
    }

    public void setVaccinatedDate(LocalDate vaccinatedDate) {
        this.vaccinatedDate = vaccinatedDate;
    }

    public int getVaccinationId() {
        return vaccinationId;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }
}
