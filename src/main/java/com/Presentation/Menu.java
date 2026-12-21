package com.Presentation;

import com.Service.*;
import com.DAO.*;
import com.models.*;
import com.utilityFiles.AnsiColor;
import com.utilityFiles.VaccinationNotification;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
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
import java.time.LocalDateTime;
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
                "View Available Pet Care Services",
                "Book Pet Care Service",
                "View My Pet Care Bookings",
                "Cancel Pet Care Booking",
                "Exit"
            };

            String[] receptionistMenu = {
                "Register Owner",
                "Approve Online Appointments",
                "Add Appointment",
                "View Appointments",
                "Cancel Appointment",
                "Generate Appointment Bill",
                "Generate Pet Care Bill",
                "View Pet Care Bookings",
                "Update Pet Care Booking Status",
                "Exit"
            };

            String[] vetMenu = {
                "View Appointments",
                "Start Appointment",
                "Complete Appointment",
                "Manage Doctor Schedule",
                "Manage Specializations",
                "Manage Vaccinations",
                "Exit"
            };

            String[] adminMenu = {
                "Approve Doctor",
                "Remove Doctor",
                "Add Pet Care Service",
                "View Pet Care Services",
                "Update Pet Care Service",
                "Deactivate Pet Care Service",
                "Manage Users",
                "Exit"
            };

            String[] roles = RoleDAO.printRoles();

            while (true) {

                System.err.println("▄ ▖  ▖▄▖  ▖▖▄▖▄▖▄▖▄▖▄▖▖ ▖▄▖▄▖▖▖  ▖▖▄▖▄▖▄▖▄▖▄▖▄▖▖   ▄▖▖ ▖▄   ▄▖▄▖▄▖  ▄▖▄▖▄▖▄▖\n"
                        + //
                        "▙▘▛▖▞▌▚   ▌▌▙▖▐ ▙▖▙▘▐ ▛▖▌▌▌▙▘▌▌  ▙▌▌▌▚ ▙▌▐ ▐ ▌▌▌   ▌▌▛▖▌▌▌  ▙▌▙▖▐   ▌ ▌▌▙▘▙▖\n"
                        + //
                        "▙▘▌▝ ▌▄▌  ▚▘▙▖▐ ▙▖▌▌▟▖▌▝▌▛▌▌▌▐   ▌▌▙▌▄▌▌ ▟▖▐ ▛▌▙▖  ▛▌▌▝▌▙▘  ▌ ▙▖▐   ▙▖▛▌▌▌▙▖\n"
                        + //
                        "                                                                            ");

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
                        new DashboardDAO().showAdminDashboard();
                        while (true) {
                            int choice = showMenu("ADMIN MENU", adminMenu, terminal, reader, display);
                            if (choice == 7) {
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
                                removeDoctor(lineReader);
                            } else if (choice == 2) {
                                addPetCareService(lineReader);
                            } else if (choice == 3) {
                                viewAllPetCareServices();
                            } else if (choice == 4) {
                                updatePetCareService(lineReader);
                            } else if (choice == 5) {
                                deactivatePetCareService(lineReader);
                            } else if (choice == 6) {
                                manageUsers(lineReader);
                            }
                        }
                    } else if (role == 2) {

                        while (true) {
                            int choice = showMenu(
                                    "RECEPTIONIST MENU", receptionistMenu,
                                    terminal, reader, display);

                            if (choice == 9) {
                                break;
                            }

                            if (choice == 0) {
                                registerOwner(lineReader);
                            } else if (choice == 1) {
                                approveOnlineAppointments(lineReader);
                            } else if (choice == 2) {
                                addReceptionistAppointment(lineReader);
                            } else if (choice == 3) {
                                viewAllAppointments();
                            } else if (choice == 4) {
                                cancelReceptionistAppointment(lineReader);
                            } else if (choice == 5) {
                                generateBill(lineReader);
                            } else if (choice == 6) {
                                generatePetCareBill(lineReader);
                            } else if (choice == 7) {
                                viewAllPetCareBookings();
                            } else if (choice == 8) {
                                updatePetCareBookingStatus(lineReader);
                            }
                        }
                    } else if (role == 3) {

                        while (true) {

                            int choice = showMenu(
                                    "DOCTOR MENU", vetMenu,
                                    terminal, reader, display);

                            if (choice == 6) {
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
                            } else if (choice == 5) {
                                manageVaccinations(lineReader);
                            }
                        }
                    } else if (role == 4) {
                        new DashboardDAO().showOwnerDashboard(currentOwnerId);
                        while (true) {

                            int choice = showMenu(
                                    "OWNER MENU", ownerMenu,
                                    terminal, reader, display);

                            if (choice == 12) {
                                break;
                            }

                            if (choice == 0) {
                                addPet(lineReader);
                            } else if (choice == 1) {
                                removePet(lineReader);
                            } else if (choice == 2) {
                                viewPets();
                            } else if (choice == 3) {
                                bookOwnerAppointment(lineReader);
                            } else if (choice == 4) {
                                viewOwnerAppointments();
                            } else if (choice == 5) {
                                cancelOwnerAppointment(lineReader);
                            } else if (choice == 6) {
                                new VaccinationDAO().viewOwnerVaccinations(currentOwnerId);
                            } else if (choice == 7) {
                                payBill(lineReader);
                            } else if (choice == 8) {
                                viewAvailablePetCareServices();
                            } else if (choice == 9) {
                                bookPetCareService(lineReader);
                            } else if (choice == 10) {
                                viewMyPetCareBookings();
                            } else if (choice == 11) {
                                cancelPetCareBooking(lineReader);
                            }
                        }
                    }
                } else if (selected == 1) {

                    String username = lineReader.readLine("Enter username: ");
                    String password = lineReader.readLine("Enter password: ", '*');

                    int roleSelected = showMenu("SELECT YOUR ROLE", roles, terminal, reader, display);
                    boolean result = false;
                    if (roleSelected == 2) {
                        String license = lineReader.readLine("Enter license number: ");
                        String qualification = lineReader.readLine("Enter qualification: ");
                        int experience = readInteger(lineReader, "Enter experience years: ");
                        int fee = readInteger(lineReader, "Enter consultation fee: ");
                        result = new VetDAO().registerDoctor(roleSelected + 1, username, org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt()), license, qualification, experience, java.math.BigDecimal.valueOf(fee));
                    } else if (roleSelected == 3) {
                        String email = lineReader.readLine("Enter email: ");
                        String phone = lineReader.readLine("Enter phone: ");
                        String address = lineReader.readLine("Enter address: ");
                        result = new OwnerDAO().registerOwner(roleSelected + 1, username, org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt()), username, phone, email, address);
                    } else {
                        result = AuthService.signUp(roleSelected + 1, username, password);
                    }

                    System.out.println(result ? "Registration successful." : "Registration failed.");
                }
            }

        } finally {
            terminal.setAttributes(terminal.enterRawMode());
            terminal.flush();
            terminal.close();
            System.exit(0);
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

        List<Appointment> appointments = dao.getAllAppointments();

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
            } else if (choice == 0) {
                DoctorSchedule schedule = new DoctorSchedule();
                schedule.setDoctorId(currentDoctorId);
                try {

                    schedule.setScheduleDate(LocalDate.parse(input.readLine("Date (YYYY-MM-DD): ")));
                    schedule.setStartTime(LocalTime.parse(input.readLine("Start time (HH:MM): ")));
                    schedule.setEndTime(LocalTime.parse(input.readLine("End time (HH:MM): ")));
                    schedule.setScheduleType("working");
                    int duration = readInteger(input, "Slot duration in minutes: ");
                    if (dao.addSchedule(schedule, duration)) {
                        System.out.println("Schedule and slots created.");
                    } else {
                        System.out.println("Unable to create schedule.");
                    }
                } catch (Exception e) {
                    System.out.println("Invalid date or time.");
                }
            } else if (choice == 1) {
                List<DoctorSchedule> schedules = dao.getDoctorSchedules(currentDoctorId);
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

    private static void manageDoctorSpecializations(LineReader input, Terminal terminal, BindingReader reader, Display display) {
        String[] options = {
            "Add New Specialization",
            "Select Existing Specialization",
            "View My Specializations",
            "Remove Specialization",
            "Back"
        };

        DoctorSpecializationDAO dao = new DoctorSpecializationDAO();

        while (true) {
            int choice = showMenu("SPECIALIZATIONS", options, terminal, reader, display);
            if (choice == 4) {
                break;
            }

            if (choice == 0) {

                String name = input.readLine("Enter specialization name: ");
                String description = input.readLine("Enter description: ");

                if (dao.addSpecializationForDoctor(currentDoctorId, name, description)) {
                    System.out.println("Specialization added.");
                } else {
                    System.out.println("Unable to add specialization.");
                }
            } else if (choice == 1) {
                List<Specialization> list = dao.getAllSpecializations();
                for (Specialization s : list) {
                    System.out.println(s.getSpecializationId() + " - " + s.getSpecializationName());
                }
                int id = readInteger(input, "Enter specialization ID: ");
                if (dao.addExistingSpecialization(currentDoctorId, id)) {
                    System.out.println("Specialization selected.");
                } else {
                    System.out.println("Unable to select specialization.");
                }
            } else if (choice == 2) {
                List<Specialization> list = dao.getDoctorSpecializations(currentDoctorId);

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

    public static void addPetCareService(LineReader input) {
        PetCareService service = new PetCareService();

        service.setServiceName(input.readLine("Service name: "));
        service.setServiceCategory(input.readLine("Category: "));
        service.setDescription(input.readLine("Description: "));

        try {
            service.setBasePrice(new BigDecimal(input.readLine("Base price: ")));

            if (service.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Price must be greater than zero.");
                return;
            }

            PetCareServiceDAO dao = new PetCareServiceDAO();

            if (dao.addService(service)) {
                System.out.println("Pet care service added successfully.");
            } else {
                System.out.println("Unable to add service.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter a valid price.");
        }
    }

    public static void viewAllPetCareServices() {
        PetCareServiceDAO dao = new PetCareServiceDAO();
        List<PetCareService> services = dao.getAllServices();

        if (services.isEmpty()) {
            System.out.println("No services found.");
            return;
        }

        for (PetCareService service : services) {
            System.out.println("--------------------------------");
            System.out.println("Service ID: " + service.getServiceId());
            System.out.println("Name: " + service.getServiceName());
            System.out.println("Category: " + service.getServiceCategory());
            System.out.println("Description: " + service.getDescription());
            System.out.println("Price: Rs. " + service.getBasePrice());
            System.out.println("Status: "
                    + (service.isActiveStatus() ? "Active" : "Inactive"));
        }
    }

    public static void updatePetCareService(LineReader input) {
        try {
            int serviceId = Integer.parseInt(input.readLine("Enter service ID: "));

            PetCareService service = new PetCareService();
            service.setServiceId(serviceId);
            service.setServiceName(input.readLine("New service name: "));
            service.setServiceCategory(input.readLine("New category: "));
            service.setDescription(input.readLine("New description: "));
            service.setBasePrice(new BigDecimal(input.readLine("New price: ")));

            if (service.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Price must be greater than zero.");
                return;
            }

            PetCareServiceDAO dao = new PetCareServiceDAO();

            if (dao.updateService(service)) {
                System.out.println("Service updated successfully.");
            } else {
                System.out.println("Service not found or already inactive.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter valid service ID and price.");
        }
    }

    public static void deactivatePetCareService(LineReader input) {
        try {
            int serviceId = Integer.parseInt(input.readLine("Enter service ID: "));

            if (new PetCareServiceDAO().deactivateService(serviceId)) {
                System.out.println("Service deactivated successfully.");
            } else {
                System.out.println("Service not found or already inactive.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter a valid service ID.");
        }
    }

    public static void viewAvailablePetCareServices() {
        PetCareServiceDAO dao = new PetCareServiceDAO();
        List<PetCareService> services = dao.getAvailableServices();

        if (services.isEmpty()) {
            System.out.println("No pet care services are currently available.");
            return;
        }

        for (PetCareService service : services) {
            System.out.println("--------------------------------");
            System.out.println("Service ID: " + service.getServiceId());
            System.out.println("Service: " + service.getServiceName());
            System.out.println("Category: " + service.getServiceCategory());
            System.out.println("Description: " + service.getDescription());
            System.out.println("Price: Rs. " + service.getBasePrice());
        }
    }

    public static void bookPetCareService(LineReader input) {
        try {
            viewAvailablePetCareServices();

            int serviceId = Integer.parseInt(input.readLine("Enter service ID: "));
            int petId = Integer.parseInt(input.readLine("Enter your pet ID: "));

            String start = input.readLine(
                    "Booking start (yyyy-MM-dd HH:mm): ");

            String end = input.readLine(
                    "Booking end (yyyy-MM-dd HH:mm): ");

            String instructions = input.readLine(
                    "Special instructions: ");

            LocalDateTime bookingStart
                    = LocalDateTime.parse(start.replace(" ", "T"));

            LocalDateTime bookingEnd
                    = LocalDateTime.parse(end.replace(" ", "T"));

            ServiceBooking booking = new ServiceBooking();

            booking.setServiceId(serviceId);
            booking.setPetId(petId);
            booking.setOwnerId(currentOwnerId);
            booking.setBookingStart(bookingStart);
            booking.setBookingEnd(bookingEnd);
            booking.setSpecialInstructions(instructions);

            ServiceBookingDAO dao = new ServiceBookingDAO();

            if (dao.bookService(booking)) {
                System.out.println("Pet care service booked successfully.");
            } else {
                System.out.println("Unable to book the service.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter valid service and pet IDs.");
        } catch (java.time.format.DateTimeParseException e) {
            System.out.println("Invalid date/time format.");
        }
    }

    public static void viewMyPetCareBookings() {
        ServiceBookingDAO dao = new ServiceBookingDAO();
        List<ServiceBooking> bookings
                = dao.getOwnerBookings(currentOwnerId);

        if (bookings.isEmpty()) {
            System.out.println("You have no service bookings.");
            return;
        }

        for (ServiceBooking booking : bookings) {
            System.out.println("--------------------------------");
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Service: " + booking.getServiceName());
            System.out.println("Pet: " + booking.getPetName());
            System.out.println("Start: " + booking.getBookingStart());
            System.out.println("End: " + booking.getBookingEnd());
            System.out.println("Price: Rs. " + booking.getActualPrice());
            System.out.println("Status: " + booking.getStatus());
            System.out.println("Instructions: "
                    + booking.getSpecialInstructions());
        }
    }

    public static void cancelPetCareBooking(LineReader input) {
        try {
            viewMyPetCareBookings();

            long bookingId
                    = Long.parseLong(input.readLine("Enter booking ID to cancel: "));

            ServiceBookingDAO dao = new ServiceBookingDAO();

            if (dao.cancelOwnerBooking(bookingId, currentOwnerId)) {
                System.out.println("Booking cancelled successfully.");
            } else {
                System.out.println(
                        "Unable to cancel. Check the booking ID, status, and start time.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter a valid booking ID.");
        }
    }

    public static void viewAllPetCareBookings() {
        ServiceBookingDAO dao = new ServiceBookingDAO();
        List<ServiceBooking> bookings = dao.getAllBookings();

        if (bookings.isEmpty()) {
            System.out.println("No service bookings found.");
            return;
        }

        for (ServiceBooking booking : bookings) {
            System.out.println("--------------------------------");
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Owner: " + booking.getOwnerName());
            System.out.println("Pet: " + booking.getPetName());
            System.out.println("Service: " + booking.getServiceName());
            System.out.println("Start: " + booking.getBookingStart());
            System.out.println("End: " + booking.getBookingEnd());
            System.out.println("Price: Rs. " + booking.getActualPrice());
            System.out.println("Status: " + booking.getStatus());
        }
    }

    public static void updatePetCareBookingStatus(LineReader input) {
        try {
            viewAllPetCareBookings();

            long bookingId
                    = Long.parseLong(input.readLine("Enter booking ID: "));

            System.out.println("1. Booked");
            System.out.println("2. In Progress");
            System.out.println("3. Completed");
            System.out.println("4. Cancelled");

            int choice = Integer.parseInt(input.readLine("Choose status: "));

            String status;

            switch (choice) {
                case 1:
                    status = "booked";
                    break;
                case 2:
                    status = "in_progress";
                    break;
                case 3:
                    status = "completed";
                    break;
                case 4:
                    status = "cancelled";
                    break;
                default:
                    System.out.println("Invalid choice.");
                    return;
            }

            if (new ServiceBookingDAO().updateBookingStatus(bookingId, status)) {
                System.out.println("Booking status updated successfully.");
            } else {
                System.out.println("Unable to update booking status.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter a valid booking ID and status choice.");
        }
    }

    private static void removeDoctor(LineReader input) {

        AdminDAO dao = new AdminDAO();

        List<Vet> doctors = dao.getActiveDoctors();

        if (doctors.isEmpty()) {
            System.out.println("No active doctors found.");
            return;
        }

        System.out.println("\n========== REMOVE DOCTOR ==========");

        for (Vet doctor : doctors) {
            System.out.println(
                    "Doctor ID: " + doctor.getDoctorId()
                    + " | Name: " + doctor.getDoctorName()
                    + " | License: " + doctor.getLiscenseNumber()
            );
        }

        try {
            int doctorId = Integer.parseInt(
                    input.readLine("\nEnter Doctor ID: ")
            );

            boolean exists = false;

            for (Vet doctor : doctors) {
                if (doctor.getDoctorId() == doctorId) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                System.out.println("Invalid doctor ID.");
                return;
            }

            String confirm = input.readLine(
                    "Confirm doctor removal? (yes/no): "
            );

            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("Operation cancelled.");
                return;
            }

            if (dao.removeDoctor(doctorId)) {
                System.out.println("Doctor removed successfully.");
            } else {
                System.out.println("Unable to remove doctor.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter a valid doctor ID.");
        }
    }

    private static void manageUsers(LineReader input) {

        AdminDAO dao = new AdminDAO();

        List<UserManagement> users = dao.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("\n========== MANAGE USERS ==========");

        for (UserManagement user : users) {
            System.out.println(
                    "ID: " + user.getUserId()
                    + " | Username: " + user.getUsername()
                    + " | Role: " + user.getRoleName()
                    + " | Status: " + user.getAccountStatus()
            );
        }

        try {
            int userId = Integer.parseInt(
                    input.readLine("\nEnter User ID to manage: ")
            );

            UserManagement selectedUser = null;

            for (UserManagement user : users) {
                if (user.getUserId() == userId) {
                    selectedUser = user;
                    break;
                }
            }

            if (selectedUser == null) {
                System.out.println("User not found.");
                return;
            }

            if (selectedUser.getRoleName().equalsIgnoreCase("admin")) {
                System.out.println("Admin accounts cannot be changed here.");
                return;
            }

            System.out.println("\n1. Activate User");
            System.out.println("2. Deactivate User");

            int choice = Integer.parseInt(
                    input.readLine("Enter choice: ")
            );

            String status;

            if (choice == 1) {
                status = "active";
            } else if (choice == 2) {
                status = "inactive";
            } else {
                System.out.println("Invalid choice.");
                return;
            }

            if (dao.updateUserStatus(userId, status, currentUserId)) {
                System.out.println("User status updated successfully.");
            } else {
                System.out.println("Unable to update user status.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private static void removePet(LineReader input) {

        PetDAO dao = new PetDAO();
        List<Pet> pets = dao.getPetsByOwner(currentOwnerId);

        if (pets.isEmpty()) {
            System.out.println("No pets registered.");
            return;
        }

        System.out.println("\n========== REMOVE PET ==========");

        for (Pet pet : pets) {
            System.out.println(
                    "Pet ID: " + pet.getPetId()
                    + " | Name: " + pet.getPetName()
                    + " | Species: " + pet.getSpecies()
            );
        }

        int petId = readInteger(input, "Enter Pet ID to remove: ");

        boolean exists = false;

        for (Pet pet : pets) {
            if (pet.getPetId() == petId) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            System.out.println("Invalid pet ID.");
            return;
        }

        String confirm = input.readLine("Confirm removal? (yes/no): ");

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Operation cancelled.");
            return;
        }

        if (dao.removePet(petId, currentOwnerId)) {
            System.out.println("Pet removed successfully.");
        } else {
            System.out.println("Unable to remove pet. It may have linked medical or booking records.");
        }
    }

    private static void registerOwner(LineReader input) {

        String username = input.readLine("Enter username: ");
        String password = input.readLine("Enter password: ");
        String ownerName = input.readLine("Enter owner name: ");
        String phone = input.readLine("Enter phone number: ");
        String email = input.readLine("Enter email: ");
        String address = input.readLine("Enter address: ");

        if (username.trim().isEmpty()
                || password.trim().isEmpty()
                || ownerName.trim().isEmpty()
                || phone.trim().isEmpty()) {

            System.out.println("Username, password, owner name and phone are required.");
            return;
        }

        String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(
                password,
                org.mindrot.jbcrypt.BCrypt.gensalt()
        );

        boolean result = new OwnerDAO().registerOwner(
                4,
                username,
                hashedPassword,
                ownerName,
                phone,
                email,
                address
        );

        if (result) {
            System.out.println("Owner registered successfully.");
        } else {
            System.out.println("Owner registration failed. Check duplicate username or phone number.");
        }
    }

    private static void manageVaccinations(LineReader input) {

        VaccinationDAO dao = new VaccinationDAO();

        System.out.println("\n========== VACCINATION MANAGEMENT ==========");
        System.out.println("1. Schedule New Vaccination");
        System.out.println("2. View My Vaccination Records");
        System.out.println("3. Mark Vaccination as Administered");
        System.out.println("4. Back");

        int choice = readInteger(input, "Enter choice: ");

        if (choice == 1) {

            dao.showPets();

            int petId = readInteger(input, "Enter Pet ID: ");

            String vaccineName = input.readLine("Enter vaccine name: ");

            try {
                LocalDate nextDueDate = LocalDate.parse(
                        input.readLine("Enter next due date (YYYY-MM-DD): ")
                );

                if (!nextDueDate.isAfter(LocalDate.now())) {
                    System.out.println("Next due date must be in the future.");
                    return;
                }

                String notes = input.readLine("Enter notes: ");

                if (dao.scheduleVaccination(
                        petId, currentDoctorId, vaccineName, nextDueDate, notes)) {

                    System.out.println("Vaccination scheduled successfully.");
                    VaccinationNotification.sendNewVaccineNotification(petId, vaccineName, nextDueDate);

                } else {
                    System.out.println("Unable to schedule vaccination.");
                }

            } catch (Exception e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }

        } else if (choice == 2) {

            dao.viewDoctorVaccinations(currentDoctorId);

        } else if (choice == 3) {

            dao.viewDoctorVaccinations(currentDoctorId);

            long vaccinationId = readLong(
                    input, "Enter Vaccination ID: ");

            if (dao.markVaccinationAdministered(
                    vaccinationId, currentDoctorId)) {

                System.out.println("Vaccination marked as administered.");

            } else {
                System.out.println("Unable to update vaccination.");
            }

        } else if (choice == 4) {

            return;

        } else {
            System.out.println("Invalid choice.");
        }
    }

    public static void generatePetCareBill(LineReader input) {

        try {
            System.out.print("Enter Pet Care Booking ID: ");
            long bookingId = Long.parseLong(
                    input.readLine().trim());

            System.out.print("Enter Discount Amount: ");
            BigDecimal discount = new BigDecimal(
                    input.readLine().trim());

            System.out.print("Enter Tax Amount: ");
            BigDecimal taxAmount = new BigDecimal(
                    input.readLine().trim());

            BillDAO billDAO = new BillDAO();

            billDAO.generatePetCareBill(
                    bookingId,
                    discount,
                    taxAmount
            );

        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numeric values.");
        }
    }

    public static int showMenu(String title, String[] options, Terminal terminal,
            BindingReader reader, Display display) {

        int selected = 0;

        KeyMap<String> keyMap = new KeyMap<>();
        keyMap.bind("UP", KeyMap.key(terminal, InfoCmp.Capability.key_up), "\033[A", "\033OA");
        keyMap.bind("DOWN", KeyMap.key(terminal, InfoCmp.Capability.key_down), "\033[B", "\033OB");
        keyMap.bind("ENTER", "\r", "\n");

        while (true) {

            List<AttributedString> lines = new ArrayList<>();

            lines.add(new AttributedString("================================"));
            lines.add(new AttributedString("          " + title));
            lines.add(new AttributedString("================================"));
            lines.add(new AttributedString(""));
            lines.add(new AttributedString("Use UP/DOWN arrows and ENTER"));
            lines.add(new AttributedString(""));

            for (int i = 0; i < options.length; i++) {

                AttributedStringBuilder builder = new AttributedStringBuilder();

                if (i == selected) {
                    builder.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.RED).bold());
                    builder.append("  > " + options[i]);
                    builder.style(AttributedStyle.DEFAULT);
                } else {
                    builder.append("    " + options[i]);
                }

                lines.add(builder.toAttributedString());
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
