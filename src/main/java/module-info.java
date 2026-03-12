module com.serdar.cdrandomizer.cdrandomizerfrontend {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;
    requires static lombok;
    requires javafx.base;
    requires java.desktop;

    opens com.serdar.cdrandomizer.cdrandomizerfrontend to javafx.fxml;
    opens com.serdar.cdrandomizer.cdrandomizerfrontend.controller to javafx.fxml;
    opens com.serdar.cdrandomizer.cdrandomizerfrontend.model
            to javafx.fxml, javafx.base, com.fasterxml.jackson.databind;
    exports com.serdar.cdrandomizer.cdrandomizerfrontend;
}