package com.example.travel_app.controllers;

import com.example.travel_app.models.BookingDetailsViewModel;
import com.example.travel_app.models.Package;
import com.example.travel_app.models.User;
import com.example.travel_app.services.BookingService;
import com.example.travel_app.services.PackageService;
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

public class OrganizerController {
    // FXML Fields for Package Management
    @FXML private TableView<Package> packagesTable;
    @FXML private TableColumn<Package, Integer> idColumn;
    @FXML private TableColumn<Package, String> nameColumn;
    @FXML private TableColumn<Package, String> destinationColumn;
    @FXML private TableColumn<Package, Double> priceColumn;
    @FXML private TableColumn<Package, Integer> slotsColumn;
    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private TextField destinationField;
    @FXML private TextField priceField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField slotsField;
    @FXML private Button addButton;
    @FXML private Button updateButton;

    // FXML Fields for Viewing Bookings
    @FXML private TableView<BookingDetailsViewModel> bookingsTable;
    @FXML private TableColumn<BookingDetailsViewModel, String> bookedPackageNameColumn;
    @FXML private TableColumn<BookingDetailsViewModel, String> customerUsernameColumn;
    @FXML private TableColumn<BookingDetailsViewModel, LocalDate> bookingDateColumn;
    @FXML private TableColumn<BookingDetailsViewModel, Integer> peopleColumn;
    @FXML private TableColumn<BookingDetailsViewModel, Double> totalPriceColumn;
    @FXML private TableColumn<BookingDetailsViewModel, String> statusColumn;

    // Data lists for the tables
    private final ObservableList<Package> packagesData = FXCollections.observableArrayList();
    private final ObservableList<BookingDetailsViewModel> bookingsData = FXCollections.observableArrayList();

    private User currentOrganizer;
    private Package selectedPackageForUpdate = null;

    @FXML
    public void initialize() {
        currentOrganizer = SessionManager.getInstance().getCurrentUser();
        if (currentOrganizer == null) {
            handleLogout();
            return;
        }

        initializePackagesTable();
        initializeBookingsTable();

        refreshPackagesTable();
        refreshBookingsTable();

        resetForm();
    }

    private void initializePackagesTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        slotsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSlots"));

        packagesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateFieldsForUpdate(newSelection);
                    }
                });
    }

    private void initializeBookingsTable() {
        bookedPackageNameColumn.setCellValueFactory(new PropertyValueFactory<>("packageName"));
        customerUsernameColumn.setCellValueFactory(new PropertyValueFactory<>("customerUsername"));
        bookingDateColumn.setCellValueFactory(new PropertyValueFactory<>("bookingDate"));
        peopleColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfPeople"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void refreshPackagesTable() {
        packagesData.clear();
        packagesData.addAll(PackageService.getPackagesByOrganizer(currentOrganizer.getId()));
        packagesTable.setItems(packagesData);
    }

    private void refreshBookingsTable() {
        bookingsData.clear();
        bookingsData.addAll(BookingService.getBookingsForOrganizer(currentOrganizer.getId()));
        bookingsTable.setItems(bookingsData);
    }

    @FXML
    private void handleAddPackage() {
        try {
            Package pkg = new Package();
            pkg.setName(nameField.getText());
            pkg.setDescription(descriptionField.getText());
            pkg.setDestination(destinationField.getText());
            pkg.setPrice(Double.parseDouble(priceField.getText()));
            pkg.setStartDate(startDatePicker.getValue());
            pkg.setEndDate(endDatePicker.getValue());
            pkg.setAvailableSlots(Integer.parseInt(slotsField.getText()));

            if (PackageService.addPackage(pkg, currentOrganizer.getId())) {
                showAlert("Success", "Package added successfully.", Alert.AlertType.INFORMATION);
                refreshPackagesTable();
                resetForm();
            } else {
                showAlert("Error", "Failed to add package.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            showAlert("Input Error", "Please check your input values. All fields are required.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleUpdatePackage() {
        if (selectedPackageForUpdate == null) {
            showAlert("No Selection", "Please select a package to update.", Alert.AlertType.WARNING);
            return;
        }
        try {
            selectedPackageForUpdate.setName(nameField.getText());
            selectedPackageForUpdate.setDescription(descriptionField.getText());
            selectedPackageForUpdate.setDestination(destinationField.getText());
            selectedPackageForUpdate.setPrice(Double.parseDouble(priceField.getText()));
            selectedPackageForUpdate.setStartDate(startDatePicker.getValue());
            selectedPackageForUpdate.setEndDate(endDatePicker.getValue());
            selectedPackageForUpdate.setAvailableSlots(Integer.parseInt(slotsField.getText()));

            if (PackageService.updatePackage(selectedPackageForUpdate, currentOrganizer.getId())) {
                showAlert("Success", "Package updated successfully.", Alert.AlertType.INFORMATION);
                refreshPackagesTable();
                resetForm();
            } else {
                showAlert("Error", "Failed to update package.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            showAlert("Input Error", "Please check your input values.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleDeletePackage() {
        Package selectedPackage = packagesTable.getSelectionModel().getSelectedItem();
        if (selectedPackage != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Deletion");
            alert.setHeaderText("Delete Package: " + selectedPackage.getName());
            alert.setContentText("Are you sure you want to delete this package?");
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (PackageService.deletePackage(selectedPackage.getId(), currentOrganizer.getId())) {
                    showAlert("Success", "Package deleted successfully.", Alert.AlertType.INFORMATION);
                    refreshPackagesTable();
                    resetForm();
                } else {
                    showAlert("Error", "Failed to delete package.", Alert.AlertType.ERROR);
                }
            }
        } else {
            showAlert("No Selection", "Please select a package to delete.", Alert.AlertType.WARNING);
        }
    }

    private void populateFieldsForUpdate(Package pkg) {
        selectedPackageForUpdate = pkg;
        nameField.setText(pkg.getName());
        descriptionField.setText(pkg.getDescription());
        destinationField.setText(pkg.getDestination());
        priceField.setText(String.valueOf(pkg.getPrice()));
        startDatePicker.setValue(pkg.getStartDate());
        endDatePicker.setValue(pkg.getEndDate());
        slotsField.setText(String.valueOf(pkg.getAvailableSlots()));
        addButton.setDisable(true);
        updateButton.setDisable(false);
    }

    @FXML
    private void resetForm() {
        selectedPackageForUpdate = null;
        packagesTable.getSelectionModel().clearSelection();
        nameField.clear();
        descriptionField.clear();
        destinationField.clear();
        priceField.clear();
        slotsField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        addButton.setDisable(false);
        updateButton.setDisable(true);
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