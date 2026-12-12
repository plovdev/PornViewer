module pvvfsupport {
    requires core;
    requires org.jetbrains.annotations;
    requires org.jspecify;
    requires org.slf4j;
    requires security;
    requires services;

    exports com.plovdev.pornviewer.pvvfsupport.exceptions;
    exports com.plovdev.pornviewer.pvvfsupport.read;
    exports com.plovdev.pornviewer.pvvfsupport.write;
    exports com.plovdev.pornviewer.pvvfsupport.videomodel;
    exports com.plovdev.pornviewer.pvvfsupport;
    exports com.plovdev.pornviewer.pvvfsupport.internal to http;
}