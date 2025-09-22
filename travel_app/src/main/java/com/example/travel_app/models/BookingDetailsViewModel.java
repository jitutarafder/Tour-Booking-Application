package com.example.travel_app.models;

import java.time.LocalDate;

public class BookingDetailsViewModel {
    private final int bookingId;
    private final String packageName;
    private final String customerUsername; // ✅ এই ফিল্ডটি এখানে যোগ করা হয়েছে
    private final LocalDate bookingDate;
    private final int numberOfPeople;
    private final double totalPrice;
    private final String status;

    public BookingDetailsViewModel(int bookingId, String packageName, String customerUsername, LocalDate bookingDate, int numberOfPeople, double totalPrice, String status) {
        this.bookingId = bookingId;
        this.packageName = packageName;
        this.customerUsername = customerUsername;
        this.bookingDate = bookingDate;
        this.numberOfPeople = numberOfPeople;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    // Getters for all fields
    public int getBookingId() { return bookingId; }
    public String getPackageName() { return packageName; }
    public String getCustomerUsername() { return customerUsername; } // ✅ এর জন্য Getter
    public LocalDate getBookingDate() { return bookingDate; }
    public int getNumberOfPeople() { return numberOfPeople; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
}