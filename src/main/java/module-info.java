module socialnetwork {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires org.postgresql.jdbc;

    exports gui to javafx.graphics;
    opens gui.controller to javafx.fxml;
}
