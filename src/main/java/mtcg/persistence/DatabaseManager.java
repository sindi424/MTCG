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

    // defaults match the docker-compose.yml, can be overridden with env variables
    private final String url = env("DB_URL", "jdbc:postgresql://localhost:5434/mtcg");
    private final String user = env("DB_USER", "postgres");
    private final String password = env("DB_PASSWORD", "userdb");

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Datenbankverbindungsaufbau nicht erfolgreich", e);
        }
    }

    /** runs schema.sql, all statements use IF NOT EXISTS so this is safe on every start */
    public void createTables() {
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

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
