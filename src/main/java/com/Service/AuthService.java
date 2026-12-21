package com.Service;

import org.mindrot.jbcrypt.BCrypt;

import com.DAO.UserDAO;
import com.utilityFiles.inputValidator;

public class AuthService {

    private static UserDAO userDAO = new UserDAO();

    public static boolean signUp(int roleId, String username, String password) {

        if (username == null || username.trim().isEmpty()) {
            System.out.println("Username cannot be empty");
            return false;
        }

        if (password == null || password.length() < 8 || !(inputValidator.validatePassword(password))) {
            System.out.println("Password must contain at least 8 characters and one uppercase letter and one lowercase letter and one special character($/@/_)");
            return false;
        }

        if (userDAO.usernameExists(username)) {
            System.out.println("Username already exists");
            return false;
        }

        String passwordHash = BCrypt.hashpw(
                password, BCrypt.gensalt()
        );

        boolean result = userDAO.addUser(
                roleId, username, passwordHash
        );

        if (result) {
            System.out.println("Registration successful");
        }

        return result;
    }

    public static int logIn(String username, String password) {

        String storedHash = userDAO.getPasswordHash(username);
        String status = userDAO.getAccountStatus(username);

        if (storedHash == null || status == null) {
            System.out.println("Invalid username or password");
            return -1;
        }

        if (!status.equalsIgnoreCase("active")) {
            System.out.println("Your account is not active");
            return -1;
        }

        if (BCrypt.checkpw(password, storedHash)) {
            System.out.println("Login successful");
            return userDAO.getRoleId(username,storedHash);
        }

        System.out.println("Invalid username or password");
        return -1;
    }

    public static void logOut() {
        System.out.println("Logged out successfully");
    }
}
