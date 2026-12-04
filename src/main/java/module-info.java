module cl.duoc.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    exports cl.duoc.ecoprint;
    opens cl.duoc.ecoprint.controller to javafx.fxml;
}
