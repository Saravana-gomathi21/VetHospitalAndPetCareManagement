package com;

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
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {

        Terminal terminal = TerminalBuilder.builder().system(true).build();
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
        } ;

        String[] vetMenu = {
            "View appointments",
            "Process appointments",
            "Add medical record",
            "Exit"
        };

        try{
            terminal.enterRawMode();
            Display display = new Display(terminal, false);
            BindingReader reader = new BindingReader(terminal.reader());
            KeyMap<String> keyMap = new KeyMap<>();

            keyMap.bind("UP", KeyMap.key(terminal, InfoCmp.Capability.key_up), "\033[A", "\033OA");
            keyMap.bind("DOWN", KeyMap.key(terminal, InfoCmp.Capability.key_down), "\033[B", "\033OB");
            keyMap.bind("ENTER", "\r", "\n");

            while(true){
                List<AttributedString> lines = new ArrayList<>();
                lines.add(new AttributedString("================================"));
                lines.add(new AttributedString("             MAIN MENU"));
                lines.add(new AttributedString("================================"));
                lines.add(new AttributedString(""));
                lines.add(new AttributedString("Use UP/DOWN arrows and ENTER"));
                lines.add(new AttributedString(""));

                for (int i = 0; i < mainMenu.length; i++) {
                    String prefix = (i == selected) ? "  > " : "    ";
                    lines.add(new AttributedString(prefix + mainMenu[i]));
                }

                display.resize(terminal.getHeight(), terminal.getWidth());
                display.update(lines, -1);

                String action = reader.readBinding(keyMap, null, true);

                if ("UP".equals(action)) {
                    selected = (selected - 1 + mainMenu.length) % mainMenu.length;
                } else if ("DOWN".equals(action)) {
                    selected = (selected + 1) % mainMenu.length;
                } else if ("ENTER".equals(action)) {
                    display.update(List.of(), 0);

                    terminal.writer().println("Selected: " + mainMenu[selected]);

                    if (selected == 2) {
                        terminal.writer().println("Goodbye!");
                        break;
                    } else {
                        terminal.writer().println("Running " + mainMenu[selected] + "...");
                        terminal.writer().println("\nPress any key to return...");
                        terminal.writer().flush();
                        terminal.reader().read();
                    }
                    terminal.writer().flush();
                }
            }
        }catch(Exception e){
            System.out.println("Error : " + e.getMessage());
        }finally{
            terminal.close();
        }
        
    }
}