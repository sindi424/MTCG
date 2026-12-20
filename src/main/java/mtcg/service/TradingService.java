package mtcg.service;

import httpserver.http.HttpStatus;
import mtcg.model.Card;
import mtcg.model.CardType;
import mtcg.model.TradingDeal;
import mtcg.model.User;
import mtcg.persistence.UnitOfWork;
import mtcg.persistence.repository.CardRepository;
import mtcg.persistence.repository.TradingRepository;
import mtcg.persistence.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class TradingService {

    public List<TradingDeal> getDeals() {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new TradingRepository(unitOfWork).findAll();
        }
    }

    public TradingDeal createDeal(User user, String dealId, String cardId, CardType requiredType, double minimumDamage) {
        if (cardId == null || requiredType == null || minimumDamage < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Card, type and minimum damage are required");
        }
        if (dealId == null || dealId.isBlank()) {
            dealId = UUID.randomUUID().toString();
        }

        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            TradingRepository tradingRepository = new TradingRepository(unitOfWork);
            Card card = requireOwnCard(new CardRepository(unitOfWork), cardId, user);

            if (card.isInDeck()) {
                throw new ApiException(HttpStatus.CONFLICT, "Cards in your deck can't be traded");
            }
            if (tradingRepository.existsForCard(cardId)) {
                throw new ApiException(HttpStatus.CONFLICT, "This card is already offered");
            }
            if (tradingRepository.findById(dealId).isPresent()) {
                throw new ApiException(HttpStatus.CONFLICT, "A deal with this id already exists");
            }

            tradingRepository.create(dealId, cardId, user.getId(), requiredType, minimumDamage);
            TradingDeal deal = tradingRepository.findById(dealId).orElseThrow();
            unitOfWork.commitTransaction();
            return deal;
        }
    }

    public void deleteDeal(User user, String dealId) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            TradingRepository tradingRepository = new TradingRepository(unitOfWork);
            TradingDeal deal = requireDeal(tradingRepository, dealId);
            if (!deal.getOwner().equals(user.getUsername())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "You can only delete your own deals");
            }
            tradingRepository.delete(dealId);
            unitOfWork.commitTransaction();
        }
    }

    /** user gives offeredCardId and gets the card from the deal */
    public void trade(User user, String dealId, String offeredCardId) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            TradingRepository tradingRepository = new TradingRepository(unitOfWork);
            CardRepository cardRepository = new CardRepository(unitOfWork);

            TradingDeal deal = requireDeal(tradingRepository, dealId);
            if (deal.getOwner().equals(user.getUsername())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "You can't trade with yourself");
            }

            Card offered = requireOwnCard(cardRepository, offeredCardId, user);
            if (offered.isInDeck() || tradingRepository.existsForCard(offeredCardId)) {
                throw new ApiException(HttpStatus.CONFLICT, "That card is in your deck or already offered");
            }
            if (!deal.accepts(offered)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Your card doesn't meet the requirements ("
                        + deal.getRequiredType().name().toLowerCase() + ", min " + deal.getMinimumDamage() + " damage)");
            }

            User dealOwner = new UserRepository(unitOfWork).findByUsername(deal.getOwner()).orElseThrow();
            tradingRepository.delete(dealId);
            cardRepository.changeOwner(deal.getCard().getId(), user.getId());
            cardRepository.changeOwner(offeredCardId, dealOwner.getId());
            unitOfWork.commitTransaction();
        }
    }

    private TradingDeal requireDeal(TradingRepository tradingRepository, String dealId) {
        return tradingRepository.findById(dealId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trading deal not found"));
    }

    private Card requireOwnCard(CardRepository cardRepository, String cardId, User user) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found"));
        if (!Objects.equals(cardRepository.findOwnerId(cardId), user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Card doesn't belong to you");
        }
        return card;
    }
}
