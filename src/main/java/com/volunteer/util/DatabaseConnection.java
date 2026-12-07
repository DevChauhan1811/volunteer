package com.volunteer.util;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe Database Connection Utility featuring a lightweight JDBC connection pool.
 * Returns proxy {@link Connection} handles compatible with {@code try-with-resources};
 * calling {@code close()} returns healthy connections back to the pool rather than
 * tearing down TCP sockets on every DAO query.
 */
public final class DatabaseConnection {

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final int MAX_POOL_SIZE = 10;
    private static final BlockingQueue<Connection> IDLE_POOL = new ArrayBlockingQueue<>(MAX_POOL_SIZE);
    private static final AtomicInteger ACTIVE_COUNT = new AtomicInteger(0);
    private static final AtomicInteger TOTAL_CREATED = new AtomicInteger(0);

    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found in classpath. Ensure mysql-connector-j is in pom.xml.", e);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::shutdownPool, "db-pool-shutdown"));
    }

    private DatabaseConnection() {
    }

    /**
     * Obtains a pooled JDBC connection to the configured database.
     * Callers must use {@code try-with-resources} so {@code close()} returns the connection to the pool.
     */
    public static Connection getConnection() throws SQLException {
        Connection physical = IDLE_POOL.poll();
        while (physical != null) {
            if (isHealthy(physical)) {
                ACTIVE_COUNT.incrementAndGet();
                return wrapPooledConnection(physical);
            }
            closeQuietly(physical);
            physical = IDLE_POOL.poll();
        }

        physical = DriverManager.getConnection(
                DatabaseConfig.getJdbcUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword()
        );
        TOTAL_CREATED.incrementAndGet();
        ACTIVE_COUNT.incrementAndGet();
        return wrapPooledConnection(physical);
    }

    /**
     * Obtains a direct connection to the MySQL server without specifying a schema.
     * Useful for initial schema creation and connectivity diagnostics.
     */
    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getServerOnlyJdbcUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword()
        );
    }

    /**
     * Tests if the database connection can be established successfully.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed() && conn.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Measures connection round-trip latency in milliseconds, or -1 if unreachable.
     */
    public static long measureLatencyMs() {
        long start = System.nanoTime();
        try (Connection conn = getConnection()) {
            if (conn != null && conn.isValid(2)) {
                return Math.max(1L, (System.nanoTime() - start) / 1_000_000L);
            }
        } catch (SQLException ignored) {
            return -1L;
        }
        return -1L;
    }

    /**
     * Returns live connection pool telemetry for health diagnostics.
     */
    public static Map<String, Object> getPoolMetrics() {
        return Map.of(
                "maxPoolSize", MAX_POOL_SIZE,
                "idleConnections", IDLE_POOL.size(),
                "activeConnections", ACTIVE_COUNT.get(),
                "totalPhysicalCreated", TOTAL_CREATED.get()
        );
    }

    /**
     * Closes all idle physical connections in the pool during application shutdown.
     */
    public static void shutdownPool() {
        Connection conn;
        while ((conn = IDLE_POOL.poll()) != null) {
            closeQuietly(conn);
        }
    }

    private static Connection wrapPooledConnection(Connection physical) {
        return (Connection) Proxy.newProxyInstance(
                DatabaseConnection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName()) && method.getParameterCount() == 0) {
                        releaseConnection(physical);
                        return null;
                    }
                    try {
                        return method.invoke(physical, args);
                    } catch (java.lang.reflect.InvocationTargetException ite) {
                        throw ite.getTargetException();
                    }
                }
        );
    }

    private static void releaseConnection(Connection physical) {
        ACTIVE_COUNT.updateAndGet(val -> Math.max(0, val - 1));
        if (physical == null) {
            return;
        }
        try {
            if (!physical.getAutoCommit()) {
                physical.setAutoCommit(true);
            }
            if (isHealthy(physical) && IDLE_POOL.offer(physical)) {
                return;
            }
        } catch (SQLException ignored) {
            // Connection unhealthy; dispose below.
        }
        closeQuietly(physical);
    }

    private static boolean isHealthy(Connection conn) {
        try {
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    private static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
                // Ignore cleanup exception
            }
        }
    }
}
