package mtcg.persistence.repository;

import mtcg.battle.BattleResult;
import mtcg.persistence.DataAccessException;
import mtcg.persistence.UnitOfWork;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BattleRepository {

    private final UnitOfWork unitOfWork;

    public BattleRepository(UnitOfWork unitOfWork) {
        this.unitOfWork = unitOfWork;
    }

    public void save(BattleResult result) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "INSERT INTO battles (player1, player2, winner, rounds, log) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, result.player1());
            statement.setString(2, result.player2());
            statement.setString(3, result.winner());
            statement.setInt(4, result.rounds());
            statement.setString(5, String.join("\n", result.log()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Insert nicht erfolgreich", e);
        }
    }

    public List<BattleResult> findLatest(String username, int limit) {
        try (PreparedStatement statement = unitOfWork.prepareStatement("""
                SELECT player1, player2, winner, rounds, log FROM battles
                WHERE player1 = ? OR player2 = ?
                ORDER BY played_at DESC
                LIMIT ?
                """)) {
            statement.setString(1, username);
            statement.setString(2, username);
            statement.setInt(3, limit);
            ResultSet resultSet = statement.executeQuery();
            List<BattleResult> battles = new ArrayList<>();
            while (resultSet.next()) {
                battles.add(new BattleResult(
                        resultSet.getString("player1"),
                        resultSet.getString("player2"),
                        resultSet.getString("winner"),
                        resultSet.getInt("rounds"),
                        Arrays.asList(resultSet.getString("log").split("\n"))));
            }
            return battles;
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }
}
