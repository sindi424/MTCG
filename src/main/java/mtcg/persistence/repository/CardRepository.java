package mtcg.persistence.repository;

import mtcg.model.Card;
import mtcg.persistence.DataAccessException;
import mtcg.persistence.UnitOfWork;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CardRepository {

    private final UnitOfWork unitOfWork;

    public CardRepository(UnitOfWork unitOfWork) {
        this.unitOfWork = unitOfWork;
    }

    public Optional<Card> findById(String cardId) {
        List<Card> cards = query("SELECT * FROM cards WHERE id = ?", cardId);
        return cards.isEmpty() ? Optional.empty() : Optional.of(cards.get(0));
    }

    /** id of the owner or null if the card is still in the shop */
    public Integer findOwnerId(String cardId) {
        try (PreparedStatement statement = unitOfWork.prepareStatement("SELECT owner_id FROM cards WHERE id = ?")) {
            statement.setString(1, cardId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                int ownerId = resultSet.getInt(1);
                return resultSet.wasNull() ? null : ownerId;
            }
            return null;
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    public List<Card> findByOwner(int ownerId) {
        return query("SELECT * FROM cards WHERE owner_id = ? ORDER BY name, damage DESC", ownerId);
    }

    public List<Card> findByPackage(int packageId) {
        return query("SELECT * FROM cards WHERE package_id = ?", packageId);
    }

    public List<Card> findDeck(int ownerId) {
        return query("SELECT * FROM cards WHERE owner_id = ? AND in_deck ORDER BY name", ownerId);
    }

    public void insert(Card card, int packageId) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(
                "INSERT INTO cards (id, name, damage, package_id) VALUES (?, ?, ?, ?)")) {
            statement.setString(1, card.getId());
            statement.setString(2, card.getName());
            statement.setDouble(3, card.getDamage());
            statement.setInt(4, packageId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Insert nicht erfolgreich", e);
        }
    }

    public void giveToUser(int packageId, int ownerId) {
        update("UPDATE cards SET owner_id = ? WHERE package_id = ?", ownerId, packageId);
    }

    public void clearDeck(int ownerId) {
        update("UPDATE cards SET in_deck = FALSE WHERE owner_id = ?", ownerId);
    }

    public void putInDeck(String cardId) {
        update("UPDATE cards SET in_deck = TRUE WHERE id = ?", cardId);
    }

    public void changeOwner(String cardId, int newOwnerId) {
        update("UPDATE cards SET owner_id = ?, in_deck = FALSE WHERE id = ?", newOwnerId, cardId);
    }

    private List<Card> query(String sql, Object param) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(sql)) {
            statement.setObject(1, param);
            ResultSet resultSet = statement.executeQuery();
            List<Card> cards = new ArrayList<>();
            while (resultSet.next()) {
                Card card = new Card(resultSet.getString("id"), resultSet.getString("name"), resultSet.getDouble("damage"));
                card.setInDeck(resultSet.getBoolean("in_deck"));
                cards.add(card);
            }
            return cards;
        } catch (SQLException e) {
            throw new DataAccessException("Select nicht erfolgreich", e);
        }
    }

    private void update(String sql, Object... params) {
        try (PreparedStatement statement = unitOfWork.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Update nicht erfolgreich", e);
        }
    }
}
