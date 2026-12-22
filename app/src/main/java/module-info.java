module app {
    requires java.desktop;

    requires eda;
    requires java.datatransfer;
    requires javafx.graphics;
    requires org.jspecify;
    requires org.slf4j;

    requires security;
    requires core;
    requires ui;
    requires database;
    requires services;
    requires settings;
    requires server;
    requires pvva.core;
    requires pvvasupport;
    requires systemapi;
    requires plovdev.keyer;

    opens com.plovdev.pornviewer to eda;
}