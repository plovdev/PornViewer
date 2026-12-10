module security {
    requires core;
    requires plovdev.keyer;
    requires org.jetbrains.annotations;
    requires org.jspecify;
    requires org.slf4j;
    requires services;

    exports com.plovdev.pornviewer.security.exceptions;
    exports com.plovdev.pornviewer.security.signature;
    exports com.plovdev.pornviewer.security.keys;
    exports com.plovdev.pornviewer.security;
}