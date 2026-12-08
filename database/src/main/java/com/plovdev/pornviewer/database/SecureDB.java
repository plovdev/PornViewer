package com.plovdev.pornviewer.database;

import com.plovdev.pornviewer.core.exceptions.NotFoundException;
import com.plovdev.pornviewer.database.exceptions.PVDataBaseException;
import com.plovdev.pornviewer.security.PVSecurityManager;
import com.plovdev.pornviewer.services.crypto.HexUtils;
import com.plovdev.pornviewer.services.files.PVFileManager;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SecureDB {
    private static final Logger log = LoggerFactory.getLogger(SecureDB.class);
    private static final List<Runnable> CLEANUP_HOOKS = new CopyOnWriteArrayList<>();

    public static void init() {
        try (Connection conn = createConnection(null);
             Statement st = conn.createStatement()) {
            st.execute("SELECT count(*) FROM sqlite_master");
        } catch (SQLException e) {
            log.error("Error to execute initiliaze request to db: ", e);
            throw new PVDataBaseException("Unable initialize database", e);
        }
    }

    /**
     * Инициализирует подключение к зашифрованной базе данных.
     *
     * @param cleanup обработчик который вызовится при завершении приложения, чтобы закрыть соеденение.
     *                Может быть null если соеденение закрывается сразу или когда уже есть ссылка на него.
     * @return активное соеденение к базе данных.
     */
    public static @NonNull Connection createConnection(Runnable cleanup) {
        byte[] password = PVSecurityManager.getPassword();
        Properties props = new Properties();
        try {
            Class.forName("org.sqlite.JDBC");
            String url = PVFileManager.getPVJDBCURL();
            props.setProperty("cipher", "chacha20");
            props.setProperty("key", HexUtils.ofHex(password));
            props.setProperty("temp_store", "MEMORY");

            Connection connection = DriverManager.getConnection(url, props);
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA journal_mode=WAL;");
                stmt.execute("PRAGMA busy_timeout = 5000;");
                stmt.executeUpdate("PRAGMA temp_store = MEMORY;");
            }
            if (cleanup != null) {
                CLEANUP_HOOKS.add(cleanup);
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new NotFoundException("org.sqlite.JDBC not found.", e);
        } catch (SQLException e) {
            log.error("Failed to initialize encrypted database", e);
            throw new PVDataBaseException("Error init encrypted db connection: " + e.getMessage(), e, e.getErrorCode());
        } finally {
            Arrays.fill(password, (byte) 0);
            props.remove("key");
        }
    }

    public static void cleanup() {
        if (!CLEANUP_HOOKS.isEmpty()) {
            for (Runnable run : CLEANUP_HOOKS) {
                try {
                    run.run();
                } catch (Exception e) {
                    log.error("Error process database shutdown: ", e);
                }
            }
            CLEANUP_HOOKS.clear();
        }
    }
}