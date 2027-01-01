module systemapi {
    requires core;
    requires org.jspecify;
    requires org.slf4j;
    requires eda;
    requires org.jetbrains.annotations;

    exports com.plovdev.pornviewer.system.exceptions;
    exports com.plovdev.pornviewer.system.events;
    exports com.plovdev.pornviewer.system.network;
    exports com.plovdev.pornviewer.system.pvif;
    exports com.plovdev.pornviewer.system.launcher;
    exports com.plovdev.pornviewer.system.desktoputils;
    exports com.plovdev.pornviewer.system;
}