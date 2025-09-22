package com.example.travel_app.controllers;

import com.example.travel_app.models.Booking;
import com.example.travel_app.models.Package;
import com.example.travel_app.models.User;
import com.example.travel_app.services.BookingService;
import com.example.travel_app.services.PackageService;
import com.example.travel_app.utils.SceneUtil;
import com.example.travel_app.utils.SessionManager;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class BookingController {
    // FXML Fields for the Table
    @FXML private TableView<Package> packagesTable;
    @FXML private TableColumn<Package, String> nameColumn;
    @FXML private TableColumn<Package, String> destinationColumn;
    @FXML private TableColumn<Package, Number> priceColumn;
    @FXML private TableColumn<Package, LocalDate> startDateColumn;
    @FXML private TableColumn<Package, LocalDate> endDateColumn;
    @FXML private TableColumn<Package, Number> slotsColumn;

    // FXML Fields for the Booking Form
    @FXML private TextField peopleField;
    @FXML private Label totalLabel;

    // Class variables
    private final ObservableList<Package> packagesData = FXCollections.observableArrayList();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            handleLogout();
            return;
        }

        // Manually setting cell value factories for reliability
        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        destinationColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDestination()));
        priceColumn.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPrice()));
        startDateColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getStartDate()));
        endDateColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getEndDate()));
        slotsColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getAvailableSlots()));

        packagesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> handleCalculateTotal());

        refreshPackagesTable();
    }

    private void refreshPackagesTable() {
        packagesData.clear();
        packagesData.addAll(PackageService.getAllPackages());
        packagesTable.setItems(packagesData);
    }

    @FXML
    private void handleCalculateTotal() {
        Package selectedPackage = packagesTable.getSelectionModel().getSelectedItem();
        if (selectedPackage == null || peopleField.getText().isEmpty()) {
            totalLabel.setText("$0.00");
            return;
        }
        try {
            int people = Integer.parseInt(peopleField.getText());
            if (people > 0) {
                double total = selectedPackage.getPrice() * people;
                totalLabel.setText(String.format("$%.2f", total));
            } else {
                totalLabel.setText("$0.00");
            }
        } catch (NumberFormatException e) {
            totalLabel.setText("$0.00");
        }
    }

    @FXML
    private void handleBookPackage() {
        Package selectedPackage = packagesTable.getSelectionModel().getSelectedItem();
        if (selectedPackage == null) {
            showAlert("No Selection", "Please select a package to book.", Alert.AlertType.WARNING);
            return;
        }

        try {
            int people = Integer.parseInt(peopleField.getText());
            if (people <= 0) {
                showAlert("Input Error", "Number of people must be greater than zero.", Alert.AlertType.ERROR);
                return;
            }

            if (people > selectedPackage.getAvailableSlots()) {
                showAlert("Booking Failed", "Not enough available slots.", Alert.AlertType.ERROR);
                return;
            }

            Booking booking = new Booking();
            booking.setUserId(currentUser.getId());
            booking.setPackageId(selectedPackage.getId());
            booking.setBookingDate(LocalDate.now());
            booking.setNumberOfPeople(people);
            booking.setTotalPrice(selectedPackage.getPrice() * people);
            booking.setStatus("confirmed");

            if (BookingService.addBooking(booking)) {
                showAlert("Success", "Package booked successfully!", Alert.AlertType.INFORMATION);
                refreshPackagesTable();
                peopleField.clear();
                totalLabel.setText("$0.00");
            } else {
                showAlert("Error", "Failed to book package. Please try again.", Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            showAlert("Input Error", "Please enter a valid number of people.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleShowMyBookings() {
        Stage stage = (Stage) packagesTable.getScene().getWindow();
        SceneUtil.changeScene(stage, "MyBookings.fxml", "My Bookings");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        Stage stage = (Stage) packagesTable.getScene().getWindow();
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