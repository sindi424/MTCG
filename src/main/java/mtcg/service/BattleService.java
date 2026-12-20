package mtcg.service;

import httpserver.http.HttpStatus;
import mtcg.battle.Battle;
import mtcg.battle.BattleResult;
import mtcg.model.Card;
import mtcg.model.User;
import mtcg.persistence.UnitOfWork;
import mtcg.persistence.repository.BattleRepository;
import mtcg.persistence.repository.CardRepository;
import mtcg.persistence.repository.UserRepository;

import java.util.List;

public class BattleService {
    public static final int ELO_WIN = 3;
    public static final int ELO_LOSS = -5;

    public BattleResult battle(User player, String opponentName) {
        if (opponentName == null || opponentName.equals(player.getUsername())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Pick another player to fight against");
        }

        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            UserRepository userRepository = new UserRepository(unitOfWork);
            CardRepository cardRepository = new CardRepository(unitOfWork);

            User opponent = userRepository.findByUsername(opponentName)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User " + opponentName + " not found"));

            List<Card> deck1 = cardRepository.findDeck(player.getId());
            List<Card> deck2 = cardRepository.findDeck(opponent.getId());
            if (deck1.size() != CardService.DECK_SIZE) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "You need a deck of 4 cards first");
            }
            if (deck2.size() != CardService.DECK_SIZE) {
                throw new ApiException(HttpStatus.BAD_REQUEST, opponentName + " has no deck yet");
            }

            BattleResult result = new Battle(player.getUsername(), deck1, opponent.getUsername(), deck2).fight();

            if (result.isDraw()) {
                userRepository.addBattleResult(player.getId(), 0, 0, 0, 1);
                userRepository.addBattleResult(opponent.getId(), 0, 0, 0, 1);
            } else {
                boolean playerWon = result.winner().equals(player.getUsername());
                User winner = playerWon ? player : opponent;
                User loser = playerWon ? opponent : player;
                userRepository.addBattleResult(winner.getId(), ELO_WIN, 1, 0, 0);
                userRepository.addBattleResult(loser.getId(), ELO_LOSS, 0, 1, 0);
            }
            new BattleRepository(unitOfWork).save(result);

            unitOfWork.commitTransaction();
            return result;
        }
    }

    public List<BattleResult> history(User user) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new BattleRepository(unitOfWork).findLatest(user.getUsername(), 10);
        }
    }
}
