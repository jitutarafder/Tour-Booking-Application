package com.example.travel_app.services;

import com.example.travel_app.models.Package;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PackageService {

    public static List<Package> getAllPackages() {
        List<Package> packages = new ArrayList<>();
        // ✅ SQL কোয়েরিটি এখানে ঠিক করা হয়েছে
        String sql = "SELECT * FROM packages WHERE available_slots > 0 AND start_date >= CAST(GETDATE() AS DATE) ORDER BY start_date ASC";

        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("Executing getAllPackages query..."); // ডিবাগিং লাইন ১
            while (rs.next()) {
                System.out.println("Found package in DB: " + rs.getString("name"));
                Package pkg = new Package();
                pkg.setId(rs.getInt("id"));
                pkg.setName(rs.getString("name"));
                pkg.setDescription(rs.getString("description"));
                pkg.setDestination(rs.getString("destination"));
                pkg.setPrice(rs.getDouble("price"));
                pkg.setStartDate(rs.getDate("start_date").toLocalDate());
                pkg.setEndDate(rs.getDate("end_date").toLocalDate());
                pkg.setAvailableSlots(rs.getInt("available_slots"));
                pkg.setOrganizerId(rs.getInt("organizer_id"));
                packages.add(pkg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("PackageService.getAllPackages() is returning " + packages.size() + " packages."); // ডিবাগিং লাইন ৩
        return packages;
    }

    public static List<Package> getPackagesByOrganizer(int organizerId) {
        List<Package> packages = new ArrayList<>();
        String sql = "SELECT * FROM packages WHERE organizer_id = ? ORDER BY id DESC";

        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, organizerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Package pkg = new Package();
                pkg.setId(rs.getInt("id"));
                pkg.setName(rs.getString("name"));
                pkg.setDescription(rs.getString("description"));
                pkg.setDestination(rs.getString("destination"));
                pkg.setPrice(rs.getDouble("price"));
                pkg.setStartDate(rs.getDate("start_date").toLocalDate());
                pkg.setEndDate(rs.getDate("end_date").toLocalDate());
                pkg.setAvailableSlots(rs.getInt("available_slots"));
                pkg.setOrganizerId(rs.getInt("organizer_id"));
                packages.add(pkg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return packages;
    }

    public static boolean addPackage(Package pkg, int organizerId) {
        String sql = "INSERT INTO packages(name, description, destination, price, start_date, end_date, available_slots, organizer_id) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pkg.getName());
            pstmt.setString(2, pkg.getDescription());
            pstmt.setString(3, pkg.getDestination());
            pstmt.setDouble(4, pkg.getPrice());
            pstmt.setDate(5, Date.valueOf(pkg.getStartDate()));
            pstmt.setDate(6, Date.valueOf(pkg.getEndDate()));
            pstmt.setInt(7, pkg.getAvailableSlots());
            pstmt.setInt(8, organizerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updatePackage(Package pkg, int organizerId) {
        String sql = "UPDATE packages SET name = ?, description = ?, destination = ?, price = ?, start_date = ?, end_date = ?, available_slots = ? WHERE id = ? AND organizer_id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pkg.getName());
            pstmt.setString(2, pkg.getDescription());
            pstmt.setString(3, pkg.getDestination());
            pstmt.setDouble(4, pkg.getPrice());
            pstmt.setDate(5, Date.valueOf(pkg.getStartDate()));
            pstmt.setDate(6, Date.valueOf(pkg.getEndDate()));
            pstmt.setInt(7, pkg.getAvailableSlots());
            pstmt.setInt(8, pkg.getId());
            pstmt.setInt(9, organizerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deletePackage(int packageId, int organizerId) {
        String sql = "DELETE FROM packages WHERE id = ? AND organizer_id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, packageId);
            pstmt.setInt(2, organizerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}