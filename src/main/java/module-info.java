module com.demo {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;
    requires java.desktop;
    requires com.fasterxml.jackson.datatype.jsr310;
    opens com.demo.model to com.fasterxml.jackson.databind;
    opens com.demo.controller to javafx.fxml;
    exports com.demo.model;
    opens com.demo to javafx.fxml;
    exports com.demo;


}