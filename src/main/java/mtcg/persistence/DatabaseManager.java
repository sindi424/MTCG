package mtcg.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public enum DatabaseManager {

    INSTANCE;

    // can be overridden with env variables
    private final String host = env("DB_HOST", "localhost:5434");
    private final String database = env("DB_NAME", "mtcg_game");
    private final String user = env("DB_USER", "postgres");
    private final String password = env("DB_PASSWORD", "userdb");

    public Connection getConnection() {
        try {
            return DriverManager.getConnection("jdbc:postgresql://" + host + "/" + database, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Datenbankverbindungsaufbau nicht erfolgreich", e);
        }
    }

    /** creates the database if needed and runs schema.sql (IF NOT EXISTS, so safe on every start) */
    public void createTables() {
        createDatabaseIfMissing();

        try (InputStream in = getClass().getResourceAsStream("/schema.sql");
             Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            if (in == null) {
                throw new DataAccessException("schema.sql not found");
            }
            statement.execute(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Tabellen konnten nicht erstellt werden", e);
        }
    }

    private void createDatabaseIfMissing() {
        // connect to the default "postgres" database to check if ours exists
        try (Connection connection = DriverManager.getConnection("jdbc:postgresql://" + host + "/postgres", user, password);
             Statement statement = connection.createStatement()) {
            boolean exists = statement.executeQuery(
                    "SELECT 1 FROM pg_database WHERE datname = '" + database + "'").next();
            if (!exists) {
                statement.execute("CREATE DATABASE " + database);
                System.out.println("Created database " + database);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Datenbank konnte nicht erstellt werden", e);
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
