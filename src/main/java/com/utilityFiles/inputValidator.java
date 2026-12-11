package com.utilityFiles;

public class inputValidator {
    boolean validatePassword(String password){
        String regex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[@$_]).{8}$";
        return password.matches(regex);
    }
}