package mtcg.controller;

import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.model.User;
import mtcg.service.CardService;

import java.util.Arrays;

public class DeckController extends AbstractController {

    private final CardService cardService;

    public DeckController(CardService cardService) {
        this.cardService = cardService;
    }

    @Override
    public Response handleRequest(Request request) {
        User user = currentUser(request);
        return switch (request.getMethod()) {
            case GET -> ok(cardService.getDeck(user));
            case PUT -> {
                String[] ids = readBody(request, String[].class);
                yield ok(cardService.configureDeck(user, ids == null ? null : Arrays.asList(ids)));
            }
            default -> methodNotAllowed();
        };
    }
}
