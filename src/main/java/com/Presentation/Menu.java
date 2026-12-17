package com.Presentation;

import com.Service.*;
import com.DAO.*;
import com.models.*;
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Menu {

    private static int currentUserId;
    private static int currentOwnerId;
    private static int currentDoctorId;

    public static void printMenu() throws IOException {
        Terminal terminal = TerminalBuilder.builder().system(true).build();
        try {
            LineReader lineReader = LineReaderBuilder.builder().terminal(terminal).parser(new DefaultParser()).build();
            terminal.enterRawMode();
            Display display = new Display(terminal, false);
            BindingReader reader = new BindingReader(terminal.reader());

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
                "View Appointments",
                "Cancel Appointment",
                "View Vaccination Schedules",
                "Pay Bill",
                "Exit"
            };

            String[] receptionistMenu = {
                "Register Owner",
                "Approve Online Appointments",
                "Add Appointment",
                "View Appointments",
                "Cancel Appointment",
                "Generate Bills",
                "Exit"
            };

            String[] vetMenu = {
                "View Appointments",
                "Start Appointment",
                "Complete Appointment",
                "Manage Doctor Schedule",
                "Manage Specializations",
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

            while (true) {

                int selected = showMenu("MAIN MENU", mainMenu, terminal, reader, display);

                if (selected == 2) {
                    System.out.println("Goodbye!");
                    break;
                }

                if (selected == 0) {
                    String username = lineReader.readLine("Enter username: ");
                    String password = lineReader.readLine("Enter password: ", '*');
                    int role = AuthService.logIn(username, password);
                    if (role == 0) {
                        System.out.println("Invalid login.");
                        continue;
                    }
                    if (!loadUserDetails(username)) {
                        System.out.println("Unable to load user details.");
                        continue;
                    }
                    if (role == 1) {
                        Admin admin = new Admin();
                        while (true) {
                            int choice = showMenu("ADMIN MENU", adminMenu, terminal, reader, display);
                            if (choice == 5) {
                                break;
                            }
                            if (choice == 0) {
                                String[] vets = VetDAO.printVet();
                                if (vets == null || vets.length == 0) {
                                    System.out.println("No doctors available.");
                                    continue;
                                }
                                int doctorChoice = showMenu("SELECT DOCTOR", vets, terminal, reader, display);
                                admin.approveDoctor(doctorChoice + 1);
                            } else if (choice == 1) {
                                System.out.println("Remove Doctor feature pending.");
                            } else if (choice == 2) {
                                System.out.println("Add Service feature pending.");
                            } else if (choice == 3) {
                                System.out.println("Remove Service feature pending.");
                            } else if (choice == 4) {
                                System.out.println("Manage Users feature pending.");
                            }
                        }
                    } else if (role == 2) {

                        while (true) {

                            int choice = showMenu(
                                    "RECEPTIONIST MENU", receptionistMenu,
                                    terminal, reader, display);

                            if (choice == 6) {
                                break;
                            }

                            if (choice == 1) {
                                approveOnlineAppointments(lineReader);
                            } else if (choice == 2) {
                                addReceptionistAppointment(lineReader);
                            } else if (choice == 3) {
                                viewAllAppointments();
                            } else if (choice == 4) {
                                cancelReceptionistAppointment(lineReader);
                            } else if (choice == 0) {
                                System.out.println("Owner registration feature pending.");
                            } else if (choice == 5) {
                                generateBill(lineReader);
                            }
                        }
                    } else if (role == 3) {

                        while (true) {

                            int choice = showMenu(
                                    "DOCTOR MENU", vetMenu,
                                    terminal, reader, display);

                            if (choice == 5) {
                                break;
                            }

                            if (choice == 0) {
                                viewDoctorAppointments();
                            } else if (choice == 1) {
                                startDoctorAppointment(lineReader);
                            } else if (choice == 2) {
                                completeDoctorAppointment(lineReader);
                            } else if (choice == 3) {
                                manageDoctorSchedule(
                                        lineReader, terminal, reader, display);
                            } else if (choice == 4) {
                                manageDoctorSpecializations(
                                        lineReader, terminal, reader, display);
                            }
                        }
                    } else if (role == 4) {

                        while (true) {

                            int choice = showMenu(
                                    "OWNER MENU", ownerMenu,
                                    terminal, reader, display);

                            if (choice == 8) {
                                break;
                            }

                            if (choice == 0) {
                                addPet(lineReader);
                            } else if (choice == 2) {
                                viewPets();
                            } else if (choice == 3) {
                                bookOwnerAppointment(lineReader);
                            } else if (choice == 4) {
                                viewOwnerAppointments();
                            } else if (choice == 5) {
                                cancelOwnerAppointment(lineReader);
                            } else if (choice == 7) {
                                payBill(lineReader);
                            }
                        }
                    }
                } else if (selected == 1) {

                    String username = lineReader.readLine("Enter username: ");
                    String password = lineReader.readLine("Enter password: ", '*');

                    int roleSelected = showMenu(
                            "SELECT YOUR ROLE", roles,
                            terminal, reader, display);

                    boolean result = false;

                    if (roleSelected == 2) {

                        String license = lineReader.readLine(
                                "Enter license number: ");

                        String qualification = lineReader.readLine(
                                "Enter qualification: ");

                        int experience = readInteger(
                                lineReader, "Enter experience years: ");

                        int fee = readInteger(
                                lineReader, "Enter consultation fee: ");

                        result = new VetDAO().registerDoctor(roleSelected + 1,username,org.mindrot.jbcrypt.BCrypt.hashpw(password,org.mindrot.jbcrypt.BCrypt.gensalt()),license,qualification,experience,java.math.BigDecimal.valueOf(fee));
                    } else if (roleSelected == 3) {

                        String email = lineReader.readLine("Enter email: ");
                        String phone = lineReader.readLine("Enter phone: ");
                        String address = lineReader.readLine("Enter address: ");

                        result = new OwnerDAO().registerOwner(
                                roleSelected + 1,
                                username,
                                org.mindrot.jbcrypt.BCrypt.hashpw(
                                        password,
                                        org.mindrot.jbcrypt.BCrypt.gensalt()),
                                username,
                                phone,
                                email,
                                address
                        );
                    } else {
                        result = AuthService.signUp(
                                roleSelected + 1, username, password);
                    }

                    System.out.println(result
                            ? "Registration successful."
                            : "Registration failed.");
                }
            }

        } finally {
            terminal.close();
        }
    }

    private static boolean loadUserDetails(String username) {

        String sql = "SELECT u.user_id, o.owner_id, d.doctor_id "
                + "FROM users u "
                + "LEFT JOIN owners o ON u.user_id = o.user_id "
                + "LEFT JOIN doctors d ON u.user_id = d.user_id "
                + "WHERE u.username = ?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    currentUserId = rs.getInt("user_id");
                    currentOwnerId = rs.getInt("owner_id");
                    currentDoctorId = rs.getInt("doctor_id");

                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    private static void bookOwnerAppointment(LineReader input) {

        int petId = readInteger(input, "Enter pet ID: ");

        showAvailableSlots();

        int slotId = readInteger(input, "Enter available slot ID: ");

        String type = input.readLine("Appointment type: ");
        String reason = input.readLine("Reason: ");

        Appointment appointment = new Appointment();

        appointment.setPetId(petId);
        appointment.setSlotId(slotId);
        appointment.setAppointmentType(type);
        appointment.setPriority("normal");
        appointment.setReason(reason);

        AppointmentDAO dao = new AppointmentDAO();

        if (dao.bookByOwner(currentOwnerId, appointment)) {
            System.out.println("Appointment request submitted.");
            System.out.println("Appointment ID: "
                    + appointment.getAppointmentId());
        } else {
            System.out.println("Unable to book appointment.");
        }
    }

    private static void viewOwnerAppointments() {

        AppointmentDAO dao = new AppointmentDAO();

        List<Appointment> appointments
                = dao.getOwnerAppointments(currentOwnerId);

        printAppointments(appointments);
    }

    private static void cancelOwnerAppointment(LineReader input) {

        long appointmentId = readLong(input, "Enter appointment ID: ");

        String reason = input.readLine("Enter cancellation reason: ");

        AppointmentDAO dao = new AppointmentDAO();

        if (dao.cancelByOwner(currentOwnerId, appointmentId, reason)) {
            System.out.println("Appointment cancelled.");
        } else {
            System.out.println("Unable to cancel appointment.");
        }
    }

    private static void approveOnlineAppointments(LineReader input) {

        AppointmentDAO dao = new AppointmentDAO();

        List<Appointment> appointments = dao.getPendingAppointments();

        printAppointments(appointments);

        if (appointments.isEmpty()) {
            return;
        }

        long id = readLong(input, "Enter appointment ID to approve: ");

        if (dao.approveAppointment(id)) {
            System.out.println("Appointment approved.");
        } else {
            System.out.println("Approval failed.");
        }
    }

    private static void addReceptionistAppointment(LineReader input) {

        int petId = readInteger(input, "Enter pet ID: ");

        showAvailableSlots();

        int slotId = readInteger(input, "Enter available slot ID: ");

        String type = input.readLine("Appointment type: ");
        String reason = input.readLine("Reason: ");

        Appointment appointment = new Appointment();

        appointment.setPetId(petId);
        appointment.setSlotId(slotId);
        appointment.setAppointmentType(type);
        appointment.setPriority("normal");
        appointment.setReason(reason);

        AppointmentDAO dao = new AppointmentDAO();

        if (dao.addByReceptionist(appointment)) {
            System.out.println("Appointment added successfully.");
        } else {
            System.out.println("Unable to add appointment.");
        }
    }

    private static void viewAllAppointments() {

        AppointmentDAO dao = new AppointmentDAO();

        List<Appointment> appointments = dao.getPendingAppointments();

        printAppointments(appointments);
    }

    private static void cancelReceptionistAppointment(LineReader input) {

        long id = readLong(input, "Enter appointment ID: ");

        String reason = input.readLine("Cancellation reason: ");

        AppointmentDAO dao = new AppointmentDAO();

        if (dao.cancelByReceptionist(id, reason)) {
            System.out.println("Appointment cancelled.");
        } else {
            System.out.println("Cancellation failed.");
        }
    }

    private static void viewDoctorAppointments() {

        DoctorAppointmentDAO dao = new DoctorAppointmentDAO();

        List<Appointment> appointments
                = dao.getDoctorAppointments(currentDoctorId);

        printAppointments(appointments);
    }

    private static void startDoctorAppointment(LineReader input) {

        long id = readLong(input, "Enter appointment ID: ");

        DoctorAppointmentDAO dao = new DoctorAppointmentDAO();

        if (dao.startAppointment(currentDoctorId, id)) {
            System.out.println("Consultation started.");
        } else {
            System.out.println("Unable to start consultation.");
        }
    }

    private static void completeDoctorAppointment(LineReader input) {

        long id = readLong(input, "Enter appointment ID: ");

        DoctorAppointmentDAO dao = new DoctorAppointmentDAO();

        if (dao.completeAppointment(currentDoctorId, id)) {
            System.out.println("Consultation completed.");
        } else {
            System.out.println("Unable to complete consultation.");
        }
    }

    private static void manageDoctorSchedule(
            LineReader input,
            Terminal terminal,
            BindingReader reader,
            Display display) {

        String[] options = {
            "Add Working Schedule",
            "View My Schedules",
            "Deactivate Schedule",
            "Back"
        };

        DoctorScheduleDAO dao = new DoctorScheduleDAO();

        while (true) {

            int choice = showMenu(
                    "DOCTOR SCHEDULE", options, terminal, reader, display);

            if (choice == 3) {
                break;
            }

            if (choice == 0) {

                DoctorSchedule schedule = new DoctorSchedule();

                schedule.setDoctorId(currentDoctorId);

                try {

                    schedule.setScheduleDate(LocalDate.parse(
                            input.readLine("Date (YYYY-MM-DD): ")));

                    schedule.setStartTime(LocalTime.parse(
                            input.readLine("Start time (HH:MM): ")));

                    schedule.setEndTime(LocalTime.parse(
                            input.readLine("End time (HH:MM): ")));

                    schedule.setScheduleType("working");

                    int duration = readInteger(
                            input, "Slot duration in minutes: ");

                    if (dao.addSchedule(schedule, duration)) {
                        System.out.println("Schedule and slots created.");
                    } else {
                        System.out.println("Unable to create schedule.");
                    }

                } catch (Exception e) {
                    System.out.println("Invalid date or time.");
                }
            } else if (choice == 1) {

                List<DoctorSchedule> schedules
                        = dao.getDoctorSchedules(currentDoctorId);

                for (DoctorSchedule schedule : schedules) {

                    System.out.println(
                            "Schedule ID: " + schedule.getScheduleId()
                            + " | Date: " + schedule.getScheduleDate()
                            + " | Start: " + schedule.getStartTime()
                            + " | End: " + schedule.getEndTime()
                            + " | Type: " + schedule.getScheduleType()
                            + " | Active: " + schedule.isActive()
                    );
                }
            } else if (choice == 2) {

                int id = readInteger(input, "Enter schedule ID: ");

                if (dao.deactivateSchedule(id, currentDoctorId)) {
                    System.out.println("Schedule deactivated.");
                } else {
                    System.out.println("Unable to deactivate schedule.");
                }
            }
        }
    }

    private static void manageDoctorSpecializations(
            LineReader input,
            Terminal terminal,
            BindingReader reader,
            Display display) {

        String[] options = {
            "Add New Specialization",
            "Select Existing Specialization",
            "View My Specializations",
            "Remove Specialization",
            "Back"
        };

        DoctorSpecializationDAO dao
                = new DoctorSpecializationDAO();

        while (true) {

            int choice = showMenu(
                    "SPECIALIZATIONS", options,
                    terminal, reader, display);

            if (choice == 4) {
                break;
            }

            if (choice == 0) {

                String name = input.readLine(
                        "Enter specialization name: ");

                String description = input.readLine(
                        "Enter description: ");

                if (dao.addSpecializationForDoctor(
                        currentDoctorId, name, description)) {

                    System.out.println("Specialization added.");
                } else {
                    System.out.println("Unable to add specialization.");
                }
            } else if (choice == 1) {

                List<Specialization> list
                        = dao.getAllSpecializations();

                for (Specialization s : list) {
                    System.out.println(
                            s.getSpecializationId() + " - "
                            + s.getSpecializationName());
                }

                int id = readInteger(
                        input, "Enter specialization ID: ");

                if (dao.addExistingSpecialization(currentDoctorId, id)) {
                    System.out.println("Specialization selected.");
                } else {
                    System.out.println("Unable to select specialization.");
                }
            } else if (choice == 2) {

                List<Specialization> list
                        = dao.getDoctorSpecializations(currentDoctorId);

                for (Specialization s : list) {
                    System.out.println(
                            s.getSpecializationId() + " - "
                            + s.getSpecializationName()
                            + " : " + s.getDescription());
                }
            } else if (choice == 3) {

                int id = readInteger(
                        input, "Enter specialization ID to remove: ");

                if (dao.removeSpecialization(currentDoctorId, id)) {
                    System.out.println("Specialization removed.");
                } else {
                    System.out.println("Unable to remove specialization.");
                }
            }
        }
    }

    private static void showAvailableSlots() {

        String sql = "SELECT ds.slot_id, d.doctor_name, ds.slot_start, ds.slot_end FROM doctor_slots ds JOIN doctors d ON ds.doctor_id = d.doctor_id JOIN doctor_schedules sc ON ds.schedule_id = sc.schedule_id WHERE ds.slot_status = 'available' AND sc.is_active = TRUE AND ds.slot_start > CURRENT_TIMESTAMP ORDER BY ds.slot_start";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            System.out.println("\nAVAILABLE SLOTS");
            while (rs.next()) {
                System.out.println("Slot ID: " + rs.getLong("slot_id") + " | Doctor: " + rs.getString("doctor_name") + " | Start: " + rs.getTimestamp("slot_start") + " | End: " + rs.getTimestamp("slot_end"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void printAppointments(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment a : appointments) {
            System.out.println(
                    "Appointment ID: " + a.getAppointmentId()
                    + " | Pet ID: " + a.getPetId()
                    + " | Doctor ID: " + a.getDoctorId()
                    + " | Slot ID: " + a.getSlotId()
                    + " | Type: " + a.getAppointmentType()
                    + " | Priority: " + a.getPriority()
                    + " | Status: " + a.getStatus()
                    + " | Reason: " + a.getReason());
        }
    }

    private static int readInteger(LineReader input, String message) {
        while (true) {
            try {
                return Integer.parseInt(input.readLine(message));
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static long readLong(LineReader input, String message) {
        while (true) {
            try {
                return Long.parseLong(input.readLine(message));
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid ID.");
            }
        }
    }

    private static void addPet(LineReader input) {
        Pet pet = new Pet();
        pet.setOwnerId(currentOwnerId);
        pet.setPetName(input.readLine("Enter pet name: "));
        pet.setSpecies(input.readLine("Enter species: "));
        pet.setBreed(input.readLine("Enter breed: "));
        try {
            String dob = input.readLine(
                    "Enter date of birth (YYYY-MM-DD): ");
            if (!dob.trim().isEmpty()) {
                pet.setDateOfBirth(
                        java.time.LocalDate.parse(dob));
            }

            pet.setGender(input.readLine("Enter gender: "));

            String weight = input.readLine("Enter weight in kg: ");

            if (!weight.trim().isEmpty()) {
                pet.setWeight(new java.math.BigDecimal(weight));
            }

            pet.setBloodGroup(input.readLine("Enter blood group: "));
            pet.setAllergies(input.readLine("Enter allergies (if any): "));

            PetDAO dao = new PetDAO();

            if (dao.addPet(pet)) {
                System.out.println("Pet registered successfully!");
                System.out.println("Pet ID: " + pet.getPetId());
            } else {
                System.out.println("Unable to register pet.");
            }

        } catch (Exception e) {
            System.out.println("Invalid input: " + e.getMessage());
        }
    }

    private static void viewPets() {

        PetDAO dao = new PetDAO();

        List<Pet> pets = dao.getPetsByOwner(currentOwnerId);

        if (pets.isEmpty()) {
            System.out.println("You have not registered any pets yet.");
            return;
        }

        System.out.println("\n========== MY PETS ==========");

        for (Pet pet : pets) {

            System.out.println("\nPet ID       : " + pet.getPetId());
            System.out.println("Pet Name     : " + pet.getPetName());
            System.out.println("Species      : " + pet.getSpecies());
            System.out.println("Breed        : " + pet.getBreed());
            System.out.println("Date of Birth: " + pet.getDateOfBirth());
            System.out.println("Gender       : " + pet.getGender());
            System.out.println("Weight       : " + pet.getWeight() + " kg");
            System.out.println("Blood Group  : " + pet.getBloodGroup());
            System.out.println("Allergies    : " + pet.getAllergies());

            System.out.println("-----------------------------");
        }
    }

    private static void generateBill(LineReader input) {

        long appointmentId = readLong(
                input, "Enter completed appointment ID: ");

        java.math.BigDecimal discount;
        java.math.BigDecimal taxAmount;

        try {
            discount = new java.math.BigDecimal(
                    input.readLine("Enter discount amount: "));

            taxAmount = new java.math.BigDecimal(
                    input.readLine("Enter tax amount: "));

        } catch (NumberFormatException e) {
            System.out.println("Enter valid amounts.");
            return;
        }

        Bill bill = new Bill();

        BillDAO dao = new BillDAO();

        if (dao.generateAppointmentBill(
                appointmentId, discount, taxAmount, bill)) {

            System.out.println("\n========== BILL GENERATED ==========");
            System.out.println("Bill ID          : " + bill.getBillId());
            System.out.println("Appointment ID   : " + bill.getAppointmentId());
            System.out.println("Owner ID         : " + bill.getOwnerId());
            System.out.println("Pet ID           : " + bill.getPetId());
            System.out.println("Description      : " + bill.getBillDescription());
            System.out.println("Consultation Fee : Rs. " + bill.getUnitPrice());
            System.out.println("Subtotal         : Rs. " + bill.getSubtotal());
            System.out.println("Discount         : Rs. " + bill.getDiscount());
            System.out.println("Tax              : Rs. " + bill.getTaxAmount());
            System.out.println("------------------------------------");
            System.out.println("Total Amount     : Rs. " + bill.getTotalAmount());
            System.out.println("Payment Status   : " + bill.getPaymentStatus());
            System.out.println("====================================");

        } else {
            System.out.println("Unable to generate bill.");
        }
    }

    private static void payBill(LineReader input) {

        BillDAO dao = new BillDAO();

        List<Bill> bills = dao.getUnpaidBills(currentOwnerId);

        if (bills.isEmpty()) {
            System.out.println("You have no pending bills.");
            return;
        }

        System.out.println("\n========== MY UNPAID BILLS ==========");

        for (Bill bill : bills) {

            BigDecimal remaining = bill.getTotalAmount()
                    .subtract(bill.getPaidAmount());

            System.out.println("\nBill ID          : " + bill.getBillId());
            System.out.println("Pet ID           : " + bill.getPetId());
            System.out.println("Appointment ID   : " + bill.getAppointmentId());
            System.out.println("Description      : " + bill.getBillDescription());
            System.out.println("Total Amount     : Rs. " + bill.getTotalAmount());
            System.out.println("Already Paid     : Rs. " + bill.getPaidAmount());
            System.out.println("Remaining Amount : Rs. " + remaining);
            System.out.println("Status           : " + bill.getPaymentStatus());
            System.out.println("-------------------------------------");
        }

        long billId = readLong(input, "Enter Bill ID to pay: ");

        Bill selectedBill = null;

        for (Bill bill : bills) {
            if (bill.getBillId() == billId) {
                selectedBill = bill;
                break;
            }
        }

        if (selectedBill == null) {
            System.out.println("Invalid Bill ID.");
            return;
        }

        BigDecimal remainingAmount = selectedBill.getTotalAmount()
                .subtract(selectedBill.getPaidAmount());

        System.out.println("Remaining Amount: Rs. " + remainingAmount);

        BigDecimal amount;

        try {
            amount = new BigDecimal(
                    input.readLine("Enter payment amount: "));
        } catch (NumberFormatException e) {
            System.out.println("Invalid payment amount.");
            return;
        }

        System.out.println("\nSelect Payment Method");
        System.out.println("1. Cash");
        System.out.println("2. UPI");
        System.out.println("3. Card");

        int methodChoice = readInteger(input, "Enter choice: ");

        String method;

        if (methodChoice == 1) {
            method = "Cash";
        } else if (methodChoice == 2) {
            method = "UPI";
        } else if (methodChoice == 3) {
            method = "Card";
        } else {
            System.out.println("Invalid payment method.");
            return;
        }

        String reference = null;

        if (methodChoice == 2 || methodChoice == 3) {
            reference = input.readLine("Enter transaction reference: ");
        }

        boolean success = dao.payBill(
                billId,
                currentOwnerId,
                amount,
                method,
                reference
        );

        if (success) {
            System.out.println("Thank you for your payment.");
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
