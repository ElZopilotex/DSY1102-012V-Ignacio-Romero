module cl.duoc.dentagest.dentagest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.dentagest.dentagest to javafx.fxml;
    exports cl.duoc.dentagest.dentagest;
}