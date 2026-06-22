module com.sms.hotelmanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.sms.hotelmanagementsystem to javafx.fxml;
    exports com.sms.hotelmanagementsystem;
    exports com.sms.hotelmanagementsystem.model;
    exports com.sms.hotelmanagementsystem.database;
}