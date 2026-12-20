package mtcg.controller;

import httpserver.http.Method;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.service.CardService;

public class CardController extends AbstractController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @Override
    public Response handleRequest(Request request) {
        if (request.getMethod() == Method.GET) {
            return ok(cardService.getCards(currentUser(request)));
        }
        return methodNotAllowed();
    }
}
