package com;

import java.io.IOException;

import com.Presentation.*;
import com.utilityFiles.VaccinationNotification;

public class Main {

    public static void main(String[] args) throws IOException {
        VaccinationNotification.sendTwoDayReminders();
        Menu.printMenu();
    }

}
