package com.example.travel_app.services;

import com.example.travel_app.models.Booking;
import com.example.travel_app.models.BookingDetailsViewModel;
import com.example.travel_app.models.BookingViewModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    /**
     * ডাটাবেসে নতুন বুকিং যোগ করে এবং প্যাকেজের খালি সিট সংখ্যা আপডেট করে।
     * এটি একটি ট্রানজ্যাকশন ব্যবহার করে যাতে দুটি কাজই একসাথে সফল বা বিফল হয়।
     */
    public static boolean addBooking(Booking booking) {
        Connection conn = null;
        try {
            conn = DatabaseService.getConnection();
            conn.setAutoCommit(false); // ট্রানজ্যাকশন শুরু

            // ধাপ ১: প্যাকেজের খালি সিট সংখ্যা চেক করা
            String checkSlotsSql = "SELECT available_slots FROM packages WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(checkSlotsSql)) {
                pstmt.setInt(1, booking.getPackageId());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    int availableSlots = rs.getInt("available_slots");
                    if (availableSlots < booking.getNumberOfPeople()) {
                        conn.rollback(); // যথেষ্ট সিট না থাকলে ট্রানজ্যাকশন বাতিল
                        return false;
                    }
                } else {
                    conn.rollback(); // প্যাকেজ না পাওয়া গেলে বাতিল
                    return false;
                }
            }

            // ধাপ ২: bookings টেবিলে নতুন বুকিং যোগ করা
            String insertBookingSql = "INSERT INTO bookings(user_id, package_id, booking_date, number_of_people, total_price, status) VALUES(?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertBookingSql)) {
                pstmt.setInt(1, booking.getUserId());
                pstmt.setInt(2, booking.getPackageId());
                pstmt.setDate(3, Date.valueOf(booking.getBookingDate()));
                pstmt.setInt(4, booking.getNumberOfPeople());
                pstmt.setDouble(5, booking.getTotalPrice());
                pstmt.setString(6, booking.getStatus());
                pstmt.executeUpdate();
            }

            // ধাপ ৩: packages টেবিলের available_slots আপডেট করা
            String updateSlotsSql = "UPDATE packages SET available_slots = available_slots - ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSlotsSql)) {
                pstmt.setInt(1, booking.getNumberOfPeople());
                pstmt.setInt(2, booking.getPackageId());
                pstmt.executeUpdate();
            }

            conn.commit(); // সবকিছু ঠিক থাকলে ট্রানজ্যাকশন সম্পন্ন করা
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); // কোনো এরর হলে ট্রানজ্যাকশন বাতিল করা
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * নির্দিষ্ট ব্যবহারকারীর সব বুকিং দেখায়।
     */

    public static List<BookingDetailsViewModel> getBookingsForOrganizer(int organizerId) {
        List<BookingDetailsViewModel> bookings = new ArrayList<>();
        // এই SQL কোয়েরিটি bookings, users, এবং packages টেবিলকে JOIN করে তথ্য নিয়ে আসে
        String sql = "SELECT " +
                "    b.id AS booking_id, " +
                "    p.name AS package_name, " +
                "    u.username AS customer_username, " +
                "    b.booking_date, " +
                "    b.number_of_people, " +
                "    b.total_price, " +
                "    b.status " +
                "FROM bookings AS b " +
                "JOIN users AS u ON b.user_id = u.id " +
                "JOIN packages AS p ON b.package_id = p.id " +
                "WHERE p.organizer_id = ? " +
                "ORDER BY b.booking_date DESC";

        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, organizerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                bookings.add(new BookingDetailsViewModel(
                        rs.getInt("booking_id"),
                        rs.getString("package_name"),
                        rs.getString("customer_username"),
                        rs.getDate("booking_date").toLocalDate(),
                        rs.getInt("number_of_people"),
                        rs.getDouble("total_price"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public static List<BookingViewModel> getBookingsForUser(int userId) {
        List<BookingViewModel> bookings = new ArrayList<>();
        String sql = "SELECT b.id, p.name, b.booking_date, b.number_of_people, b.total_price, b.status " +
                "FROM bookings b JOIN packages p ON b.package_id = p.id " +
                "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(new BookingViewModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDate("booking_date").toLocalDate(),
                        rs.getInt("number_of_people"),
                        rs.getDouble("total_price"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * একটি বুকিং বাতিল করে এবং প্যাকেজের খালি সিট সংখ্যা পুনরুদ্ধার করে।
     */
    public static boolean cancelBooking(int bookingId) {
        Connection conn = null;
        try {
            conn = DatabaseService.getConnection();
            conn.setAutoCommit(false); // ট্রানজ্যাকশন শুরু

            // ধাপ ১: বুকিং-এর তথ্য (package_id, number_of_people) বের করা
            int packageId = 0;
            int numberOfPeople = 0;
            String getBookingInfoSql = "SELECT package_id, number_of_people FROM bookings WHERE id = ? AND status = 'confirmed'";
            try (PreparedStatement pstmt = conn.prepareStatement(getBookingInfoSql)) {
                pstmt.setInt(1, bookingId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    packageId = rs.getInt("package_id");
                    numberOfPeople = rs.getInt("number_of_people");
                } else {
                    conn.rollback(); // বুকিং না পাওয়া গেলে বা 이미 বাতিল হয়ে থাকলে ট্রানজ্যাকশন বাতিল
                    return false;
                }
            }

            // ধাপ ২: বুকিং-এর স্ট্যাটাস 'cancelled' করা
            String updateBookingSql = "UPDATE bookings SET status = 'cancelled' WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateBookingSql)) {
                pstmt.setInt(1, bookingId);
                pstmt.executeUpdate();
            }

            // ধাপ ৩: প্যাকেজের সিট সংখ্যা যোগ করা
            String updateSlotsSql = "UPDATE packages SET available_slots = available_slots + ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSlotsSql)) {
                pstmt.setInt(1, numberOfPeople);
                pstmt.setInt(2, packageId);
                pstmt.executeUpdate();
            }

            conn.commit(); // ট্রানজ্যাকশন সম্পন্ন করা
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}