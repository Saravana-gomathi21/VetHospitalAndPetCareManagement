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
}
