module duocuc.cl.textilsur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens duocuc.cl.textilsur to javafx.fxml;
    exports duocuc.cl.textilsur;
    exports duocuc.cl.textilsur.controller;
    opens duocuc.cl.textilsur.controller to javafx.fxml;
}