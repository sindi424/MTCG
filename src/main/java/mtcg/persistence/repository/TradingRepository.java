package mtcg.persistence.repository;

import mtcg.model.Card;
import mtcg.model.CardType;
import mtcg.model.TradingDeal;
import mtcg.persistence.DataAccessException;
import mtcg.persistence.UnitOfWork;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TradingRepository {

    private static final String SELECT = """
            SELECT t.id, t.required_type, t.minimum_damage, u.username, c.id AS card_id, c.name, c.damage
            FROM trading_deals t
            JOIN users u ON u.id = t.owner_id
            JOIN cards c ON c.id = t.card_id
            """;

    private final UnitOfWork unitOfWork;

    public TradingRepository(UnitOfWork unitOfWork) {
        this.unitOfWork = unitOfWork;
    }

    public List<TradingDeal> findAll() {
        try (PreparedStatement statement = unitOfWork.prepareStatement(SELECT + " ORDER BY u.username, c.name")) {
            ResultSet resultSet = statement.executeQuery();
            List<TradingDeal> deals = new ArrayList<>();
            while (resultSet.next()) {
                deals.add(map(resultSet));
            }
            return deals;
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    public Optional<TradingDeal> findById(String id) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(SELECT + " WHERE t.id = ?")) {
            statement.setString(1, id);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    public boolean existsForCard(String cardId) {
        try (PreparedStatement statement = unitOfWork.prepareStatement("SELECT 1 FROM trading_deals WHERE card_id = ?")) {
            statement.setString(1, cardId);
            return statement.executeQuery().next();
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    public void create(String id, String cardId, int ownerId, CardType requiredType, double minimumDamage) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "INSERT INTO trading_deals (id, card_id, owner_id, required_type, minimum_damage) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, id);
            statement.setString(2, cardId);
            statement.setInt(3, ownerId);
            statement.setString(4, requiredType.name());
            statement.setDouble(5, minimumDamage);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Insert nicht erfolgreich", e);
        }
    }

    public void delete(String id) {
        try (PreparedStatement statement = unitOfWork.prepareStatement("DELETE FROM trading_deals WHERE id = ?")) {
            statement.setString(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Delete nicht erfolgreich", e);
        }
    }

    private TradingDeal map(ResultSet resultSet) throws SQLException {
        Card card = new Card(resultSet.getString("card_id"), resultSet.getString("name"), resultSet.getDouble("damage"));
        return new TradingDeal(
                resultSet.getString("id"),
                resultSet.getString("username"),
                card,
                CardType.valueOf(resultSet.getString("required_type")),
                resultSet.getDouble("minimum_damage"));
    }
}
