package com.utilityFiles;

public class inputValidator {
    public static boolean validatePassword(String password){
        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[@$_]).{8}$");
    }

    public static boolean validateNumber(String inp){
        return inp.matches("^\\d{10}$");
    }
}