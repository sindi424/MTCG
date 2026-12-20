import httpserver.server.Server;
import httpserver.utils.Router;
import mtcg.controller.*;
import mtcg.persistence.DatabaseManager;
import mtcg.service.CardService;
import mtcg.service.PackageService;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.INSTANCE.createTables();

        Server server = new Server(10001, configureRouter());
        try {
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Router configureRouter() {
        PackageService packageService = new PackageService();
        CardService cardService = new CardService();

        Router router = new Router();
        router.addService("/users", new UserController());
        router.addService("/packages", new PackageController(packageService));
        router.addService("/transactions", new TransactionController(packageService));
        router.addService("/cards", new CardController(cardService));
        router.addService("/deck", new DeckController(cardService));
        router.addService("/stats", new StatsController(false));
        router.addService("/scoreboard", new StatsController(true));
        router.addService("/battles", new BattleController());
        router.addService("/tradings", new TradingController());
        router.setFallback(new StaticFileController());
        return router;
    }
}
