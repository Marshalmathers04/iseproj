module com.virtualbank {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens com.virtualbank to javafx.fxml;
    opens com.virtualbank.controllers to javafx.fxml;
    
    exports com.virtualbank;
    exports com.virtualbank.controllers;
}
