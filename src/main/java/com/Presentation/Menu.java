package com.Presentation;

import com.Service.*;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.Display;
import org.jline.utils.InfoCmp;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.mindrot.jbcrypt.BCrypt;

import com.DAO.OwnerDAO;
import com.DAO.RoleDAO;
import com.DAO.UserDAO;
import com.DAO.VetDAO;
import com.models.Admin;
import com.models.User;

public class Menu {

    public static void printMenu() throws IOException {
        Terminal terminal = TerminalBuilder.builder().system(true).build();
        LineReader lineReader = LineReaderBuilder.builder().terminal(terminal).parser(new DefaultParser()).build();

        int selected = 0;

        String[] mainMenu = {
            "Log In",
            "Sign Up",
            "Exit"
        };

        String[] ownerMenu = {
            "Add Pet",
            "Remove Pet",
            "View Pets",
            "Book Appointment",
            "View vaccination schedules",
            "Exit"
        };

        String[] receptionistMenu = {
            "Register Owner",
            "Approve online appointments",
            "Add appointments",
            "Remove appointments",
            "Update appointments",
            "Generate Bills",
            "Exit"
        };

        String[] vetMenu = {
            "View appointments",
            "Process appointments",
            "Add medical record",
            "Exit"
        };

        String[] adminMenu = {
            "Approve Doctor",
            "Remove Doctor",
            "Add Service",
            "Remove Service",
            "Manage Users",
            "Exit"
        };

        String[] roles = RoleDAO.printRoles();

        String[] vets = VetDAO.printVet();

        try {
            terminal.enterRawMode();
            Display display = new Display(terminal, false);
            BindingReader reader = new BindingReader(terminal.reader());
            KeyMap<String> keyMap = new KeyMap<>();

            keyMap.bind("UP", KeyMap.key(terminal, InfoCmp.Capability.key_up), "\033[A", "\033OA");
            keyMap.bind("DOWN", KeyMap.key(terminal, InfoCmp.Capability.key_down), "\033[B", "\033OB");
            keyMap.bind("ENTER", "\r", "\n");

            while (true) {

                selected = showMenu("   MAIN MENU", mainMenu, terminal, reader, display);
                if (selected == 2) {
                    System.out.println("Goodbye!");
                    break;
                } else if (selected == 0) {
                    String userName = lineReader.readLine("Enter your username: ");
                    String password = lineReader.readLine("Enter your password: ", '*');
                    int flag = AuthService.logIn(userName, password);
                    if (flag == 1) {
                        Admin admin = new Admin();
                        while (true) {
                            int adminChoice = showMenu("  ADMIN MENU", adminMenu, terminal, reader, display);
                            if(adminChoice == 5){
                                break;
                            }else if(adminChoice == 0){
                                int doctorId = showMenu("  SELECT DOCTOR", vets, terminal, reader, display);
                                admin.approveDoctor(doctorId + 1);
                            }
                        }
                    } else if (flag == 2) {
                        while (true) {
                            int recepChoice = showMenu(" RECEPTIONIST MENU", receptionistMenu, terminal, reader, display);
                            if(recepChoice == 6){
                                break;
                            }
                        }
                    } else if (flag == 3) {
                        while (true) {
                            int vetChoice = showMenu("  DOCTOR MENU", vetMenu, terminal, reader, display);
                            if(vetChoice == 3){
                                break;   
                            }
                        }
                    } else if (flag == 4) {
                        while (true) {
                            int ownerChoice = showMenu("  OWNER MENU", ownerMenu, terminal, reader, display);
                            if(ownerChoice == 5){
                                break;   
                            }
                        }
                    }

                } else if (selected == 1) {
                    String userName = lineReader.readLine("Enter your username: ");
                    String password = lineReader.readLine("Enter your password: ", '*');
                    int roleSelected = showMenu("SELECT YOUR ROLE", roles, terminal, reader, display);
                    boolean flag = false;
                    if (roleSelected == 2) {
                        String liscense = lineReader.readLine("Enter your Liscense number: ");
                        String qual = lineReader.readLine("Enter your qualification: ");
                        int exp = 0;
                        int fee = 0;
                        while(true){
                            try{
                                exp = Integer.parseInt(lineReader.readLine("Enter your experience years: "));
                                break;
                            }catch(Exception e){
                                System.out.println(e.getMessage());
                                continue;
                            }
                        }
                        while(true){
                            try{
                                fee = Integer.parseInt(lineReader.readLine("Enter your fee: "));
                                break;
                            }catch(Exception e){
                                System.out.println(e.getMessage());
                                continue;
                            }
                        }
                        BigDecimal fees = BigDecimal.valueOf(fee);
                        flag = new VetDAO().registerDoctor(roleSelected + 1, userName, BCrypt.hashpw(password, BCrypt.gensalt()),liscense, qual, exp, fees);
                    } else if (roleSelected == 3) {
                        String mail = lineReader.readLine("Enter your Mail ID: ");
                        String phone = lineReader.readLine("Enter your phone number: ");
                        String address = lineReader.readLine("Enter your address: ");
                        flag = new OwnerDAO().registerOwner(roleSelected + 1, userName, BCrypt.hashpw(password, BCrypt.gensalt()), userName, phone, mail, address);
                    } else {
                        flag = AuthService.signUp(roleSelected + 1, userName, password);
                    }
                    System.out.println(flag);
                }
            }
        } catch (Exception e) {
            System.out.println("Error : " + e.getMessage());
        } finally {
            terminal.close();
        }
    }

    public static int showMenu(String title, String[] options, Terminal terminal, BindingReader reader, Display display) {
        int selected = 0;
        KeyMap<String> keyMap = new KeyMap<>();
        keyMap.bind("UP", KeyMap.key(terminal, InfoCmp.Capability.key_up), "\033[A", "\033OA");
        keyMap.bind("DOWN", KeyMap.key(terminal, InfoCmp.Capability.key_down), "\033[B", "\033OB");
        keyMap.bind("ENTER", "\r", "\n");

        while (true) {
            List<AttributedString> lines = new ArrayList<>();
            lines.add(new AttributedString("=============================="));
            lines.add(new AttributedString("       " + title));
            lines.add(new AttributedString("=============================="));
            lines.add(new AttributedString(""));
            lines.add(new AttributedString("Use UP/DOWN arrows and ENTER"));
            lines.add(new AttributedString(""));

            for (int i = 0; i < options.length; i++) {
                String prefix = (i == selected) ? "  > " : "    ";
                lines.add(new AttributedString(prefix + options[i]));
            }

            display.resize(terminal.getHeight(), terminal.getWidth());
            display.update(lines, -1);

            String action = reader.readBinding(keyMap, null, true);

            if ("UP".equals(action)) {
                selected = (selected - 1 + options.length) % options.length;
            } else if ("DOWN".equals(action)) {
                selected = (selected + 1) % options.length;
            } else if ("ENTER".equals(action)) {
                display.update(List.of(), 0);
                return selected;
            }
        }
    }

}
