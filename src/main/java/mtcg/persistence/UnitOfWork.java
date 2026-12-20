package mtcg.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * One database transaction. If commitTransaction() is not called before close()
 * everything gets rolled back.
 */
public class UnitOfWork implements AutoCloseable {

    private Connection connection;
    private boolean committed = false;

    public UnitOfWork() {
        this.connection = DatabaseManager.INSTANCE.getConnection();
        try {
            this.connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new DataAccessException("Autocommit nicht deaktivierbar", e);
        }
    }

    public void commitTransaction() {
        try {
            this.connection.commit();
            this.committed = true;
        } catch (SQLException e) {
            throw new DataAccessException("Commit der Transaktion nicht erfolgreich", e);
        }
    }

    public void rollbackTransaction() {
        try {
            this.connection.rollback();
        } catch (SQLException e) {
            throw new DataAccessException("Rollback der Transaktion nicht erfolgreich", e);
        }
    }

    public PreparedStatement prepareStatement(String sql) {
        if (this.connection == null) {
            throw new DataAccessException("UnitOfWork hat keine aktive Connection zur Verfügung");
        }
        try {
            return this.connection.prepareStatement(sql);
        } catch (SQLException e) {
            throw new DataAccessException("Erstellen eines PreparedStatements nicht erfolgreich", e);
        }
    }

    @Override
    public void close() {
        if (this.connection == null) {
            return;
        }
        try {
            if (!committed) {
                this.connection.rollback();
            }
            this.connection.close();
        } catch (SQLException e) {
            throw new DataAccessException("Schließen der Connection nicht erfolgreich", e);
        } finally {
            this.connection = null;
        }
    }
}
