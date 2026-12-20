package mtcg.controller;

import httpserver.http.Method;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.service.UserService;

/** /stats for the current user, /scoreboard for everyone */
public class StatsController extends AbstractController {

    private final UserService userService = new UserService();
    private final boolean scoreboard;

    public StatsController(boolean scoreboard) {
        this.scoreboard = scoreboard;
    }

    @Override
    public Response handleRequest(Request request) {
        if (request.getMethod() != Method.GET) {
            return methodNotAllowed();
        }
        return scoreboard ? ok(userService.getAllUsers()) : ok(currentUser(request));
    }
}
