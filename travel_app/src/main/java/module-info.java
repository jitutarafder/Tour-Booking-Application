module com.example.travel_app {
    // JavaFX modules
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Database related modules
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;

    // ✅ এই লাইনটি যোগ করুন
    requires jbcrypt;

    // Package access for FXML and Models
    opens com.example.travel_app.controllers to javafx.fxml;
    opens com.example.travel_app.models to javafx.base;

    // Export the main package
    exports com.example.travel_app;
}