package com.plovdev.pornviewer.database.tables.utils;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

public final class DBUtils {
    private static final Logger log = LoggerFactory.getLogger(DBUtils.class);

    private DBUtils() {
        throw new UnsupportedOperationException();
    }

    @Contract(pure = true)
    public static @NonNull Runnable createCleanupHook(Supplier<Connection> connectionSupplier) {
        return () -> {
            try {
                Connection connection = connectionSupplier.get();
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                log.error("Error shutdown database: ", e);
            }
        };
    }
}