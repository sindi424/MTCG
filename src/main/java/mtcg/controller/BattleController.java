package mtcg.controller;

import com.fasterxml.jackson.annotation.JsonAlias;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.model.User;
import mtcg.service.BattleService;

public class BattleController extends AbstractController {

    record BattleRequest(@JsonAlias("Opponent") String opponent) {
    }

    private final BattleService battleService = new BattleService();

    @Override
    public Response handleRequest(Request request) {
        User user = currentUser(request);
        return switch (request.getMethod()) {
            case GET -> ok(battleService.history(user));
            case POST -> {
                BattleRequest body = readBody(request, BattleRequest.class);
                yield ok(battleService.battle(user, body == null ? null : body.opponent()));
            }
            default -> methodNotAllowed();
        };
    }
}
