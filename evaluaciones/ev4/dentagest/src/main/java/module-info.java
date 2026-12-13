module cl.duoc.dentagest.dentagest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.dentagest.dentagest to javafx.fxml;
    opens cl.duoc.dentagest.dentagest.controller to javafx.fxml;
    opens cl.duoc.dentagest.dentagest.model to javafx.base;

    exports cl.duoc.dentagest.dentagest;
    exports cl.duoc.dentagest.dentagest.controller;
    exports cl.duoc.dentagest.dentagest.model;
    exports cl.duoc.dentagest.dentagest.dao;
    exports cl.duoc.dentagest.dentagest.exception;
    exports cl.duoc.dentagest.dentagest.util;
    //exports cl.duoc.dentagest.dentagest.repository;
}