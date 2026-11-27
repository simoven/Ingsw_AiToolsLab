module org.example.instagram {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    exports org.example.instagram;
    exports org.example.instagram.model;
    exports org.example.instagram.service;
    exports org.example.instagram.repository;
    exports org.example.instagram.config;

    opens org.example.instagram.ui to javafx.fxml;
}
