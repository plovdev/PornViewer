module server {
    requires com.github.benmanes.caffeine;
    requires com.google.gson;
    requires core;
    requires database;
    requires jdk.httpserver;
    requires org.jetbrains.annotations;
    requires org.jspecify;
    requires org.slf4j;
    requires pvva.core;
    requires pvvasupport;
    requires pvvfsupport;
    requires security;
    requires services;

    exports com.plovdev.pornviewer.server.models to com.google.gson;
    opens com.plovdev.pornviewer.server.models to com.google.gson;
    exports com.plovdev.pornviewer.server to app;
}