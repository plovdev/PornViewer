module http {
    requires core;
    requires java.net.http;
    requires okhttp3;
    requires org.jetbrains.annotations;
    requires org.jspecify;
    requires org.slf4j;
    requires pvva.core;
    requires pvvasupport;
    requires services;
    requires settings;
    requires pvvfsupport;
    requires security;

    exports com.plovdev.pornviewer.http;
}