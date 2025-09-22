package com.example.travel_app.models;

import java.time.LocalDate;

// This class is a "View Model" used to display booking details in the TableView.
public class BookingViewModel {
    private final int bookingId;
    private final String packageName;
    private final LocalDate bookingDate;
    private final int numberOfPeople;
    private final double totalPrice;
    private final String status;

    public BookingViewModel(int bookingId, String packageName, LocalDate bookingDate, int numberOfPeople, double totalPrice, String status) {
        this.bookingId = bookingId;
        this.packageName = packageName;
        this.bookingDate = bookingDate;
        this.numberOfPeople = numberOfPeople;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    // Getters are required for PropertyValueFactory
    public int getBookingId() { return bookingId; }
    public String getPackageName() { return packageName; }
    public LocalDate getBookingDate() { return bookingDate; }
    public int getNumberOfPeople() { return numberOfPeople; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
}