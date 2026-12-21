package com.DAO;

import com.models.Bill;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    public boolean generateAppointmentBill(
            long appointmentId,
            BigDecimal discount,
            BigDecimal taxAmount,
            Bill bill) {

        String selectSQL
                = "SELECT a.appointment_id, p.pet_id, o.owner_id, "
                + "d.consultation_fee "
                + "FROM appointments a "
                + "JOIN pets p ON a.pet_id = p.pet_id "
                + "JOIN owners o ON p.owner_id = o.owner_id "
                + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                + "WHERE a.appointment_id = ? "
                + "AND a.status = 'completed' "
                + "AND NOT EXISTS "
                + "(SELECT 1 FROM bills b "
                + "WHERE b.appointment_id = a.appointment_id)";

        String insertSQL
                = "INSERT INTO bills "
                + "(owner_id, pet_id, appointment_id, "
                + "bill_description, quantity, unit_price, "
                + "subtotal, discount, tax_amount, total_amount, "
                + "paid_amount, payment_method, payment_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        if (discount == null || taxAmount == null
                || discount.compareTo(BigDecimal.ZERO) < 0
                || taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Invalid discount or tax amount.");
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int ownerId;
                int petId;
                BigDecimal fee;

                try (PreparedStatement ps
                        = con.prepareStatement(selectSQL)) {

                    ps.setLong(1, appointmentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            System.out.println(
                                    "Appointment not found, not completed, "
                                    + "or bill already generated.");
                            return false;
                        }

                        ownerId = rs.getInt("owner_id");
                        petId = rs.getInt("pet_id");
                        fee = rs.getBigDecimal("consultation_fee");
                    }
                }

                if (fee == null || discount.compareTo(fee) > 0) {
                    con.rollback();
                    System.out.println("Invalid consultation fee or discount.");
                    return false;
                }

                BigDecimal subtotal = fee;
                BigDecimal total = subtotal.subtract(discount)
                        .add(taxAmount);

                try (PreparedStatement ps
                        = con.prepareStatement(
                                insertSQL,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, ownerId);
                    ps.setInt(2, petId);
                    ps.setLong(3, appointmentId);
                    ps.setString(4, "Veterinary Consultation");
                    ps.setInt(5, 1);
                    ps.setBigDecimal(6, fee);
                    ps.setBigDecimal(7, subtotal);
                    ps.setBigDecimal(8, discount);
                    ps.setBigDecimal(9, taxAmount);
                    ps.setBigDecimal(10, total);
                    ps.setBigDecimal(11, BigDecimal.ZERO);
                    ps.setNull(12, java.sql.Types.VARCHAR);
                    ps.setString(13, "pending");

                    int rows = ps.executeUpdate();

                    if (rows > 0) {

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                bill.setBillId(rs.getLong(1));
                            }
                        }

                        bill.setOwnerId(ownerId);
                        bill.setPetId(petId);
                        bill.setAppointmentId(appointmentId);
                        bill.setBillDescription(
                                "Veterinary Consultation");
                        bill.setQuantity(1);
                        bill.setUnitPrice(fee);
                        bill.setSubtotal(subtotal);
                        bill.setDiscount(discount);
                        bill.setTaxAmount(taxAmount);
                        bill.setTotalAmount(total);
                        bill.setPaidAmount(BigDecimal.ZERO);
                        bill.setPaymentStatus("pending");

                        con.commit();
                        return true;
                    }
                }

                con.rollback();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Bill generation error: " + e.getMessage());
        }

        return false;
    }

    public List<Bill> getUnpaidBills(int ownerId) {

        List<Bill> bills = new ArrayList<>();

        String sql = "SELECT bill_id, owner_id, pet_id, appointment_id, "
                + "bill_description, total_amount, paid_amount, payment_status "
                + "FROM bills "
                + "WHERE owner_id = ? "
                + "AND payment_status IN ('pending', 'partial') "
                + "ORDER BY bill_date";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Bill bill = new Bill();

                    bill.setBillId(rs.getLong("bill_id"));
                    bill.setOwnerId(rs.getInt("owner_id"));
                    bill.setPetId(rs.getInt("pet_id"));
                    bill.setAppointmentId(
                            rs.getLong("appointment_id"));
                    bill.setBillDescription(
                            rs.getString("bill_description"));
                    bill.setTotalAmount(
                            rs.getBigDecimal("total_amount"));
                    bill.setPaidAmount(
                            rs.getBigDecimal("paid_amount"));
                    bill.setPaymentStatus(
                            rs.getString("payment_status"));

                    bills.add(bill);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving bills: " + e.getMessage());
        }

        return bills;
    }

    public boolean payBill(
            long billId,
            int ownerId,
            BigDecimal paymentAmount,
            String paymentMethod,
            String transactionReference) {

        if (paymentAmount == null
                || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Enter a valid payment amount.");
            return false;
        }

        if (paymentMethod == null
                || !(paymentMethod.equalsIgnoreCase("Cash")
                || paymentMethod.equalsIgnoreCase("UPI")
                || paymentMethod.equalsIgnoreCase("Card"))) {
            System.out.println("Invalid payment method.");
            return false;
        }

        String selectSQL = "SELECT total_amount, paid_amount "
                + "FROM bills "
                + "WHERE bill_id = ? AND owner_id = ? "
                + "FOR UPDATE";

        String updateSQL = "UPDATE bills SET "
                + "paid_amount = ?, "
                + "payment_method = ?, "
                + "transaction_reference = ?, "
                + "payment_status = ? "
                + "WHERE bill_id = ? AND owner_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BigDecimal totalAmount;
                BigDecimal alreadyPaid;

                try (PreparedStatement ps
                        = con.prepareStatement(selectSQL)) {

                    ps.setLong(1, billId);
                    ps.setInt(2, ownerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            System.out.println("Bill not found.");
                            return false;
                        }

                        totalAmount = rs.getBigDecimal("total_amount");
                        alreadyPaid = rs.getBigDecimal("paid_amount");
                    }
                }

                if (alreadyPaid == null) {
                    alreadyPaid = BigDecimal.ZERO;
                }

                BigDecimal remainingAmount
                        = totalAmount.subtract(alreadyPaid);

                if (paymentAmount.compareTo(remainingAmount) > 0) {
                    con.rollback();
                    System.out.println(
                            "Payment exceeds remaining balance: Rs. "
                            + remainingAmount);
                    return false;
                }

                BigDecimal newPaidAmount
                        = alreadyPaid.add(paymentAmount);

                String status;

                if (newPaidAmount.compareTo(totalAmount) == 0) {
                    status = "paid";
                } else {
                    status = "partial";
                }

                try (PreparedStatement ps
                        = con.prepareStatement(updateSQL)) {

                    ps.setBigDecimal(1, newPaidAmount);
                    ps.setString(2, paymentMethod);
                    ps.setString(3, transactionReference);
                    ps.setString(4, status);
                    ps.setLong(5, billId);
                    ps.setInt(6, ownerId);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        con.commit();
                        System.out.println("Payment successful.");
                        System.out.println("Paid amount: Rs. "
                                + newPaidAmount);
                        System.out.println("Remaining amount: Rs. "
                                + totalAmount.subtract(newPaidAmount));
                        System.out.println("Payment status: " + status);
                        return true;
                    }
                }

                con.rollback();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Payment error: " + e.getMessage());
        }

        return false;
    }

    public boolean generatePetCareBill(
            long bookingId,
            BigDecimal discount,
            BigDecimal taxAmount) {

        String bookingSql
                = "SELECT sb.owner_id, sb.pet_id, sb.actual_price, "
                + "pcs.base_price, pcs.service_name, p.pet_name "
                + "FROM service_bookings sb "
                + "JOIN pet_care_services pcs ON sb.service_id = pcs.service_id "
                + "JOIN pets p ON sb.pet_id = p.pet_id "
                + "WHERE sb.booking_id = ? AND sb.status = 'completed' "
                + "FOR UPDATE";

        String checkSql
                = "SELECT bill_id FROM bills WHERE booking_id = ?";

        String insertSql
                = "INSERT INTO bills "
                + "(owner_id, pet_id, appointment_id, booking_id, "
                + "bill_description, quantity, unit_price, subtotal, "
                + "discount, tax_amount, total_amount, paid_amount, payment_status) "
                + "VALUES (?, ?, NULL, ?, ?, 1, ?, ?, ?, ?, ?, 0, 'pending')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int ownerId;
                int petId;
                BigDecimal price;
                String serviceName;
                String petName;

                try (PreparedStatement ps = con.prepareStatement(bookingSql)) {

                    ps.setLong(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            System.out.println(
                                    "Completed pet care booking not found.");
                            con.rollback();
                            return false;
                        }

                        ownerId = rs.getInt("owner_id");
                        petId = rs.getInt("pet_id");

                        price = rs.getBigDecimal("actual_price");

                        if (price == null) {
                            price = rs.getBigDecimal("base_price");
                        }

                        serviceName = rs.getString("service_name");
                        petName = rs.getString("pet_name");
                    }
                }

                if (discount == null || taxAmount == null
                        || discount.compareTo(BigDecimal.ZERO) < 0
                        || taxAmount.compareTo(BigDecimal.ZERO) < 0
                        || discount.compareTo(price) > 0) {

                    System.out.println("Invalid discount or tax amount.");
                    con.rollback();
                    return false;
                }

                try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                    ps.setLong(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            System.out.println(
                                    "Bill already generated for this booking.");
                            con.rollback();
                            return false;
                        }
                    }
                }

                BigDecimal subtotal = price;
                BigDecimal totalAmount = subtotal
                        .subtract(discount)
                        .add(taxAmount);

                String description
                        = "Pet Care Service: " + serviceName
                        + " for " + petName;

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                    ps.setInt(1, ownerId);
                    ps.setInt(2, petId);
                    ps.setLong(3, bookingId);
                    ps.setString(4, description);
                    ps.setBigDecimal(5, price);
                    ps.setBigDecimal(6, subtotal);
                    ps.setBigDecimal(7, discount);
                    ps.setBigDecimal(8, taxAmount);
                    ps.setBigDecimal(9, totalAmount);

                    int result = ps.executeUpdate();

                    if (result > 0) {
                        con.commit();

                        System.out.println("Pet care bill generated successfully!");
                        System.out.println("Pet Name: " + petName);
                        System.out.println("Service: " + serviceName);
                        System.out.println("Subtotal: " + subtotal);
                        System.out.println("Discount: " + discount);
                        System.out.println("Tax: " + taxAmount);
                        System.out.println("Total Amount: " + totalAmount);

                        return true;
                    }
                }

                con.rollback();
                return false;

            } catch (Exception e) {
                con.rollback();
                System.out.println("Bill generation failed: " + e.getMessage());
                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        return false;
    }

}
