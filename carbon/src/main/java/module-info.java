module com.thinkgreen {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;

    opens com.thinkgreen             to javafx.fxml;
    opens com.thinkgreen.controller  to javafx.fxml;
    opens com.thinkgreen.model       to javafx.base;
    opens com.thinkgreen.model.emission to javafx.base;

    exports com.thinkgreen;
    exports com.thinkgreen.service;
}
