module services {
    requires com.google.gson;
    requires core;
    requires org.jetbrains.annotations;
    requires org.jspecify;
    requires org.slf4j;

    exports com.plovdev.pornviewer.services.crypto;
    exports com.plovdev.pornviewer.services.exceptions;
    exports com.plovdev.pornviewer.services.files;
    exports com.plovdev.pornviewer.services.http;
    exports com.plovdev.pornviewer.services.json;
    exports com.plovdev.pornviewer.services;
}