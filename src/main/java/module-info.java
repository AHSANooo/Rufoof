module com.rufoof {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.rufoof to javafx.fxml;
    opens com.rufoof.controllers to javafx.fxml;

    exports com.rufoof;
    exports com.rufoof.controllers;
}