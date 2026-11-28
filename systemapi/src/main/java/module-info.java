module systemapi {
    requires core;
    requires org.jspecify;
    requires org.slf4j;
    requires eda;

    exports com.plovdev.pornviewer.system.exceptions;
    exports com.plovdev.pornviewer.system.events;
    exports com.plovdev.pornviewer.system.network;
}