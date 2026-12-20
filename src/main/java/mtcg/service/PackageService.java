package mtcg.service;

import httpserver.http.HttpStatus;
import mtcg.model.Card;
import mtcg.model.User;
import mtcg.persistence.UnitOfWork;
import mtcg.persistence.repository.CardRepository;
import mtcg.persistence.repository.PackageRepository;
import mtcg.persistence.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class PackageService {
    public static final int PACKAGE_SIZE = 5;
    public static final int PACKAGE_PRICE = 5;

    private static final String[] CARD_NAMES = {
            "Goblin", "WaterGoblin", "FireGoblin", "Dragon", "FireDragon", "Wizard", "Ork", "Knight",
            "Kraken", "FireElf", "WaterElf", "Troll", "FireTroll", "WaterSpell", "FireSpell", "RegularSpell"
    };

    private final Random random = new Random();

    /** creates a package from the given cards, or 5 random cards if none are given */
    public List<Card> createPackage(List<Card> cards) {
        if (cards == null || cards.isEmpty()) {
            cards = randomCards();
        }
        if (cards.size() != PACKAGE_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A package needs exactly " + PACKAGE_SIZE + " cards");
        }

        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            CardRepository cardRepository = new CardRepository(unitOfWork);
            int packageId = new PackageRepository(unitOfWork).create();

            for (Card card : cards) {
                if (card.getName() == null || card.getName().isBlank() || card.getDamage() <= 0) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Every card needs a name and damage > 0");
                }
                if (card.getId() == null || card.getId().isBlank()) {
                    card.setId(UUID.randomUUID().toString());
                }
                if (cardRepository.findById(card.getId()).isPresent()) {
                    throw new ApiException(HttpStatus.CONFLICT, "Card " + card.getId() + " already exists");
                }
                cardRepository.insert(card, packageId);
            }
            unitOfWork.commitTransaction();
            return cards;
        }
    }

    public List<Card> buyPackage(User buyer) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            // read the user again inside the transaction so the coins are up to date
            UserRepository userRepository = new UserRepository(unitOfWork);
            User user = userRepository.findByUsername(buyer.getUsername()).orElseThrow();
            if (user.getCoins() < PACKAGE_PRICE) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Not enough coins, a package costs " + PACKAGE_PRICE);
            }

            Integer packageId = new PackageRepository(unitOfWork).findNextAvailable();
            if (packageId == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, "No packages left in the shop");
            }

            CardRepository cardRepository = new CardRepository(unitOfWork);
            cardRepository.giveToUser(packageId, user.getId());
            userRepository.updateCoins(user.getId(), user.getCoins() - PACKAGE_PRICE);
            List<Card> cards = cardRepository.findByPackage(packageId);
            unitOfWork.commitTransaction();
            return cards;
        }
    }

    public int availablePackages() {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new PackageRepository(unitOfWork).countAvailable();
        }
    }

    private List<Card> randomCards() {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < PACKAGE_SIZE; i++) {
            String name = CARD_NAMES[random.nextInt(CARD_NAMES.length)];
            int damage = 5 * (1 + random.nextInt(12)); // 5, 10, ... 60
            cards.add(new Card(UUID.randomUUID().toString(), name, damage));
        }
        return cards;
    }
}
