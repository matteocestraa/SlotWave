package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.exception.DAOException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

public class JdbcConnectionProvider {
    private final String url;
    private final String user;
    private final String secret;
    private Connection connection;

    public JdbcConnectionProvider(String url, String user, String secret) {
        this.url = url;
        this.user = user;
        this.secret = secret;
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(url, user, secret);
            }
            return connection;
        } catch (SQLException e) {
            throw new DAOException("Cannot connect to the database at " + url, e);
        }
    }

    public void createSchema() {
        String script;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new DAOException("schema.sql not found on the classpath");
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DAOException("Cannot read schema.sql", e);
        }
        try (Statement st = getConnection().createStatement()) {
            for (String sql : Arrays.stream(script.split(";")).map(String::trim).filter(s -> !s.isEmpty()).toList()) {
                st.addBatch(sql);
            }
            st.executeBatch();
        } catch (SQLException e) {
            throw new DAOException("Cannot create the database schema", e);
        }
    }

    public synchronized void close() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DAOException("Cannot close the database connection", e);
        } finally {
            connection = null;
        }
    }
}
