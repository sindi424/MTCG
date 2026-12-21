package mtcg.persistence.repository;

import mtcg.persistence.DataAccessException;
import mtcg.persistence.UnitOfWork;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PackageRepository {

    private static final String AVAILABLE = """
            FROM packages p
            WHERE NOT EXISTS (SELECT 1 FROM cards c WHERE c.package_id = p.id AND c.owner_id IS NOT NULL)
            """;

    private final UnitOfWork unitOfWork;

    public PackageRepository(UnitOfWork unitOfWork) {
        this.unitOfWork = unitOfWork;
    }

    public int create() {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "INSERT INTO packages DEFAULT VALUES RETURNING id")) {
            ResultSet resultSet = statement.executeQuery();
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Insert nicht erfolgreich", e);
        }
    }

    public Integer findNextAvailable() {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "SELECT p.id " + AVAILABLE + " ORDER BY p.id LIMIT 1 FOR UPDATE")) {
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? resultSet.getInt(1) : null;
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    public int countAvailable() {
        try (PreparedStatement statement = unitOfWork.prepareStatement("SELECT count(*) " + AVAILABLE)) {
            ResultSet resultSet = statement.executeQuery();
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }
}
