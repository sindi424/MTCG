package mtcg.service;

import httpserver.http.HttpStatus;
import mtcg.model.Card;
import mtcg.model.User;
import mtcg.persistence.UnitOfWork;
import mtcg.persistence.repository.CardRepository;
import mtcg.persistence.repository.TradingRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class CardService {
    public static final int DECK_SIZE = 4;

    public List<Card> getCards(User user) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new CardRepository(unitOfWork).findByOwner(user.getId());
        }
    }

    public List<Card> getDeck(User user) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new CardRepository(unitOfWork).findDeck(user.getId());
        }
    }

    public List<Card> configureDeck(User user, List<String> cardIds) {
        if (cardIds == null || cardIds.size() != DECK_SIZE || new HashSet<>(cardIds).size() != DECK_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A deck needs exactly " + DECK_SIZE + " different cards");
        }

        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            CardRepository cardRepository = new CardRepository(unitOfWork);
            TradingRepository tradingRepository = new TradingRepository(unitOfWork);

            for (String cardId : cardIds) {
                if (!Objects.equals(cardRepository.findOwnerId(cardId), user.getId())) {
                    throw new ApiException(HttpStatus.FORBIDDEN, "Card " + cardId + " doesn't belong to you");
                }
                if (tradingRepository.existsForCard(cardId)) {
                    throw new ApiException(HttpStatus.CONFLICT, "Card " + cardId + " is offered for trading");
                }
            }

            cardRepository.clearDeck(user.getId());
            cardIds.forEach(cardRepository::putInDeck);
            List<Card> deck = cardRepository.findDeck(user.getId());
            unitOfWork.commitTransaction();
            return deck;
        }
    }
}
