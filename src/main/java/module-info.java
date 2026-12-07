module duocuc.cl.textilsur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens duocuc.cl.textilsur.app to javafx.fxml;
    opens duocuc.cl.textilsur.controller to javafx.fxml;
    opens duocuc.cl.textilsur.model to javafx.base;

    exports duocuc.cl.textilsur.app;
}