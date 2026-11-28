module core {
    requires com.google.gson;
    requires eda;
    requires java.net.http;
    requires org.jetbrains.annotations;
    requires org.jspecify;
    requires org.slf4j;
    requires java.desktop;

    exports com.plovdev.pornviewer.core.events;
    exports com.plovdev.pornviewer.core.exceptions;
    exports com.plovdev.pornviewer.core.errorapi;
    exports com.plovdev.pornviewer.core.http;
    exports com.plovdev.pornviewer.core.models.app;
    exports com.plovdev.pornviewer.core.models.adapter;
    exports com.plovdev.pornviewer.core.models.porn;
    exports com.plovdev.pornviewer.core.models.video;
    exports com.plovdev.pornviewer.core.utils;

    opens com.plovdev.pornviewer.core.models.adapter to com.google.gson;
    opens com.plovdev.pornviewer.core.models.app to com.google.gson;
    opens com.plovdev.pornviewer.core.models.porn to com.google.gson;
    opens com.plovdev.pornviewer.core.models.video to com.google.gson;
}