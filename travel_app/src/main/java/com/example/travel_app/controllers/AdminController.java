package com.example.travel_app.controllers;

import com.example.travel_app.models.Package;
import com.example.travel_app.models.User;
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

// Note: It's better to rename this class to OrganizerController to match its function.
public class AdminController {
    // FXML Fields for Table and Columns
    @FXML private TableView<Package> packagesTable;
    @FXML private TableColumn<Package, Integer> idColumn;
    @FXML private TableColumn<Package, String> nameColumn;
    @FXML private TableColumn<Package, String> destinationColumn;
    @FXML private TableColumn<Package, Double> priceColumn;
    @FXML private TableColumn<Package, Integer> slotsColumn;

    // FXML Fields for the Form
    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private TextField destinationField;
    @FXML private TextField priceField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField slotsField;
    @FXML private Button addButton;
    @FXML private Button updateButton;

    // Class Variables
    private final ObservableList<Package> packagesData = FXCollections.observableArrayList();
    private User currentOrganizer;
    private Package selectedPackageForUpdate = null;

    @FXML
    public void initialize() {
        currentOrganizer = SessionManager.getInstance().getCurrentUser();
        if (currentOrganizer == null) {
            handleLogout();
            return;
        }

        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        slotsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSlots"));

        // Add a listener to the table selection to populate the form for editing
        packagesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateFieldsForUpdate(newSelection);
                    }
                });

        refreshPackagesTable();
        resetForm();
    }

    private void refreshPackagesTable() {
        packagesData.clear();
        packagesData.addAll(PackageService.getPackagesByOrganizer(currentOrganizer.getId()));
        packagesTable.setItems(packagesData);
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
            showAlert("No Selection", "Please select a package from the table to update.", Alert.AlertType.WARNING);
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
                    showAlert("Error", "Failed to delete package. It might have active bookings.", Alert.AlertType.ERROR);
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

        // Reset button states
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