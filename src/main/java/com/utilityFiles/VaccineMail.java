package com.utilityFiles;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class VaccineMail {
    private static final String HOST = "smtp.gmail.com";
    private static final int PORT = 465;
    private static final String EMAIL = "saisaran1261@gmail.com";
    private static final String PASSWORD = "waqg ofym hiec jksh";

    public static boolean sendVaccineSchedule(String ownerEmail,String ownerName,String petName,String vaccineName,String nextDueDate) {
        try {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();

            try (SSLSocket socket = (SSLSocket) factory.createSocket(HOST, PORT)) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
                readResponse(reader, "220");
                sendCommand(writer, "EHLO localhost");
                readResponse(reader, "250");
                sendCommand(writer, "AUTH LOGIN");
                readResponse(reader, "334");
                sendCommand(writer, Base64.getEncoder().encodeToString(EMAIL.getBytes(StandardCharsets.UTF_8)));
                readResponse(reader, "334");
                sendCommand(writer, Base64.getEncoder().encodeToString(PASSWORD.getBytes(StandardCharsets.UTF_8)));
                readResponse(reader, "235");
                sendCommand(writer, "MAIL FROM:<" + EMAIL + ">");
                readResponse(reader, "250");
                sendCommand(writer, "RCPT TO:<" + ownerEmail + ">");
                readResponse(reader, "250");
                sendCommand(writer, "DATA");
                readResponse(reader, "354");
                String message =
                        "From: " + EMAIL + "\r\n" +
                        "To: " + ownerEmail + "\r\n" +
                        "Subject: Next Vaccination Schedule for " + petName + "\r\n" +
                        "MIME-Version: 1.0\r\n" +
                        "Content-Type: text/plain; charset=UTF-8\r\n" +
                        "\r\n" +
                        "Dear " + ownerName + ",\r\n\r\n" +
                        "This is a reminder about your pet's next vaccination schedule.\r\n\r\n" +
                        "Pet Name: " + petName + "\r\n" +
                        "Vaccine Name: " + vaccineName + "\r\n" +
                        "Next Vaccination Date: " + nextDueDate + "\r\n\r\n" +
                        "Please visit our Veterinary Hospital on the scheduled date.\r\n\r\n" +
                        "Thank you,\r\n" +
                        "Veterinary Hospital Team\r\n";

                for (String line : message.split("\r\n", -1)) {
                    if (line.startsWith(".")) {
                        writer.write(".");
                    }
                    writer.write(line + "\r\n");
                }

                writer.write(".\r\n");
                writer.flush();

                readResponse(reader, "250");

                sendCommand(writer, "QUIT");
                readResponse(reader, "221");

                return true;
            }

        } catch (Exception e) {
            System.out.println("Email sending failed: " + e.getMessage());
            return false;
        }
    }

    private static void sendCommand(BufferedWriter writer, String command)
            throws IOException {

        writer.write(command + "\r\n");
        writer.flush();
    }

    private static void readResponse(BufferedReader reader, String expected)
            throws IOException {

        String response;

        do {
            response = reader.readLine();

            if (response == null) {
                throw new IOException("SMTP server disconnected");
            }

        } while (response.length() > 3 && response.charAt(3) == '-');

        if (!response.startsWith(expected)) {
            throw new IOException("SMTP Error: " + response);
        }
    }
}
