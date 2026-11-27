module pvvasupport {
    requires com.github.benmanes.caffeine;
    requires com.google.gson;
    requires core;
    requires database;
    requires luaj.jse;
    requires org.jetbrains.annotations;
    requires org.jsoup;
    requires org.jspecify;
    requires org.slf4j;
    requires pvva.core;
    requires services;
    requires security;
    requires settings;

    exports com.plovdev.pornviewer.pvvasupport.exceptions;
    exports com.plovdev.pornviewer.pvvasupport.loading;
    exports com.plovdev.pornviewer.pvvasupport.parser;
    exports com.plovdev.pornviewer.pvvasupport.utils;
}