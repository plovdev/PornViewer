module ui {
    requires core;
    requires database;
    requires eda;
    requires http;
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires org.jspecify;
    requires org.slf4j;
    requires pvva.core;
    requires pvvasupport;
    requires services;
    requires settings;
    requires systemapi;
    requires java.desktop;
    requires org.jetbrains.annotations;
    requires security;

    exports com.plovdev.pornviewer.ui.exceptions;
    exports com.plovdev.pornviewer.ui.events;

    exports com.plovdev.pornviewer.ui to javafx.graphics, javafx.fxml, app;
    opens com.plovdev.pornviewer.ui.controllers to javafx.fxml, eda;
    exports com.plovdev.pornviewer.ui.components to javafx.graphics, javafx.fxml, eda;
    opens com.plovdev.pornviewer.ui.components to javafx.fxml, eda;

    exports com.plovdev.pornviewer.ui.components.cards to javafx.graphics, javafx.fxml;
    opens com.plovdev.pornviewer.ui.components.cards to javafx.fxml;
    exports com.plovdev.pornviewer.ui.components.pluginselector to javafx.fxml, javafx.graphics, eda;
    opens com.plovdev.pornviewer.ui.components.pluginselector to javafx.fxml, eda;

    opens com.plovdev.pornviewer.ui.events to eda;
    opens com.plovdev.pornviewer.ui to eda;

    opens com.plovdev.pornviewer.ui.notifies to eda, javafx.fxml;
    exports com.plovdev.pornviewer.ui.notifies to eda, javafx.fxml;

    exports com.plovdev.pornviewer.ui.tools to javafx.graphics, javafx.fxml;
    opens com.plovdev.pornviewer.ui.tools to javafx.fxml;
    exports com.plovdev.pornviewer.ui.alerts to eda, javafx.fxml, javafx.graphics;
    opens com.plovdev.pornviewer.ui.alerts to eda, javafx.fxml;
}