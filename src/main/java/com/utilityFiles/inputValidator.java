package com.utilityFiles;

public class inputValidator {
    boolean validatePassword(String password){
        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[@$_]).{8}$");
    }

    boolean validateNumber(String inp){
        return inp.matches("^\\d{10}$");
    }
}