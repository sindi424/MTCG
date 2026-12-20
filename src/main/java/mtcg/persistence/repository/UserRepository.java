package mtcg.persistence.repository;

import mtcg.model.User;
import mtcg.persistence.DataAccessException;
import mtcg.persistence.UnitOfWork;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {

    private static final String COLUMNS = "id, username, coins, elo, wins, losses, draws";

    private final UnitOfWork unitOfWork;

    public UserRepository(UnitOfWork unitOfWork) {
        this.unitOfWork = unitOfWork;
    }

    public Optional<User> findByUsername(String username) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "SELECT " + COLUMNS + " FROM users WHERE username = ?")) {
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    /** sorted by elo, so this is also the scoreboard */
    public List<User> findAll() {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "SELECT " + COLUMNS + " FROM users ORDER BY elo DESC, wins DESC, username")) {
            ResultSet resultSet = statement.executeQuery();
            List<User> users = new ArrayList<>();
            while (resultSet.next()) {
                users.add(map(resultSet));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    public void create(String username) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "INSERT INTO users (username) VALUES (?)")) {
            statement.setString(1, username);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Insert nicht erfolgreich", e);
        }
    }

    public void updateCoins(int userId, int coins) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "UPDATE users SET coins = ? WHERE id = ?")) {
            statement.setInt(1, coins);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Update nicht erfolgreich", e);
        }
    }

    public void addBattleResult(int userId, int eloChange, int win, int loss, int draw) {
        try (PreparedStatement statement = unitOfWork.prepareStatement("""
                UPDATE users
                SET elo = elo + ?, wins = wins + ?, losses = losses + ?, draws = draws + ?
                WHERE id = ?
                """)) {
            statement.setInt(1, eloChange);
            statement.setInt(2, win);
            statement.setInt(3, loss);
            statement.setInt(4, draw);
            statement.setInt(5, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Update nicht erfolgreich", e);
        }
    }

    private User map(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getInt("coins"),
                resultSet.getInt("elo"),
                resultSet.getInt("wins"),
                resultSet.getInt("losses"),
                resultSet.getInt("draws"));
    }
}
