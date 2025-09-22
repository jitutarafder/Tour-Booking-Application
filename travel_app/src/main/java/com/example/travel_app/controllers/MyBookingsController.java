package com.example.travel_app.controllers;

import com.example.travel_app.models.BookingViewModel;
import com.example.travel_app.models.User;
import com.example.travel_app.services.BookingService;
import com.example.travel_app.utils.SceneUtil;
import com.example.travel_app.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;

public class MyBookingsController {

    @FXML private TableView<BookingViewModel> bookingsTable;
    @FXML private TableColumn<BookingViewModel, String> packageNameColumn;
    @FXML private TableColumn<BookingViewModel, LocalDate> bookingDateColumn;
    @FXML private TableColumn<BookingViewModel, Integer> peopleColumn;
    @FXML private TableColumn<BookingViewModel, Double> totalColumn;
    @FXML private TableColumn<BookingViewModel, String> statusColumn;

    private final ObservableList<BookingViewModel> bookingsData = FXCollections.observableArrayList();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            handleLogout();
            return;
        }

        // Initialize bookings table
        packageNameColumn.setCellValueFactory(new PropertyValueFactory<>("packageName"));
        bookingDateColumn.setCellValueFactory(new PropertyValueFactory<>("bookingDate"));
        peopleColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfPeople"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        refreshBookingsTable();
    }

    @FXML
    private void handleCancelBooking() {
        BookingViewModel selectedBooking = bookingsTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            showAlert("No Selection", "Please select a booking to cancel.", Alert.AlertType.WARNING);
            return;
        }

        if (!"confirmed".equalsIgnoreCase(selectedBooking.getStatus())) {
            showAlert("Action Not Allowed", "Only 'confirmed' bookings can be cancelled.", Alert.AlertType.INFORMATION);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Cancellation");
        alert.setHeaderText("Are you sure you want to cancel this booking?");
        alert.setContentText("Package: " + selectedBooking.getPackageName());

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (BookingService.cancelBooking(selectedBooking.getBookingId())) {
                showAlert("Success", "Booking cancelled successfully.", Alert.AlertType.INFORMATION);
                refreshBookingsTable();
            } else {
                showAlert("Error", "Failed to cancel booking.", Alert.AlertType.ERROR);
            }
        }
    }

    private void refreshBookingsTable() {
        bookingsData.clear();
        bookingsData.addAll(BookingService.getBookingsForUser(currentUser.getId()));
        bookingsTable.setItems(bookingsData);
    }

    @FXML
    private void switchToBrowsePackages() {
        Stage stage = (Stage) bookingsTable.getScene().getWindow();
        SceneUtil.changeScene(stage, "BrowsePackages.fxml", "Browse Packages");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        Stage stage = (Stage) bookingsTable.getScene().getWindow();
        SceneUtil.changeScene(stage, "LoginView.fxml", "Login");
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}