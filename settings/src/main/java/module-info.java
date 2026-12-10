module settings {
    requires core;
    requires database;
    requires org.slf4j;
    requires security;
    requires services;
    requires org.jspecify;

    opens com.plovdev.pornviewer.settings to com.google.gson;
    exports com.plovdev.pornviewer.settings;
}