package mtcg.controller;

import com.fasterxml.jackson.annotation.JsonAlias;
import httpserver.http.HttpStatus;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.model.CardType;
import mtcg.model.User;
import mtcg.service.ApiException;
import mtcg.service.TradingService;

import java.util.Map;

public class TradingController extends AbstractController {

    record NewDeal(@JsonAlias("Id") String id,
                   @JsonAlias("CardToTrade") String cardToTrade,
                   @JsonAlias("Type") String type,
                   @JsonAlias("MinimumDamage") double minimumDamage) {
    }

    private final TradingService tradingService = new TradingService();

    @Override
    public Response handleRequest(Request request) {
        User user = currentUser(request);
        String dealId = pathParam(request);

        return switch (request.getMethod()) {
            case GET -> ok(tradingService.getDeals());
            case POST -> dealId == null ? createDeal(request, user) : trade(request, user, dealId);
            case DELETE -> {
                tradingService.deleteDeal(user, dealId);
                yield ok(Map.of("message", "Deal deleted"));
            }
            default -> methodNotAllowed();
        };
    }

    private Response createDeal(Request request, User user) {
        NewDeal body = readBody(request, NewDeal.class);
        if (body == null || body.type() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing deal data");
        }
        CardType type = "spell".equalsIgnoreCase(body.type()) ? CardType.SPELL : CardType.MONSTER;
        return json(HttpStatus.CREATED,
                tradingService.createDeal(user, body.id(), body.cardToTrade(), type, body.minimumDamage()));
    }

    private Response trade(Request request, User user, String dealId) {
        // body is just the card id as a json string, e.g. "845f0dc7-..."
        String cardId = readBody(request, String.class);
        tradingService.trade(user, dealId, cardId);
        return ok(Map.of("message", "Trade done"));
    }
}
