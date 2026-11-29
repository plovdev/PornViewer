module database {
    requires core;
    requires java.sql;
    requires org.jspecify;
    requires org.slf4j;
    requires security;
    requires services;
    requires io.github.willena.sqlitejdbc;
    requires org.jetbrains.annotations;

    exports com.plovdev.pornviewer.database.exceptions;
    exports com.plovdev.pornviewer.database.tables;
    exports com.plovdev.pornviewer.database;
}