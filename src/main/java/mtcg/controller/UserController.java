package mtcg.controller;

import com.fasterxml.jackson.annotation.JsonAlias;
import httpserver.http.HttpStatus;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.service.UserService;

public class UserController extends AbstractController {

    record NewUser(@JsonAlias("Username") String username) {
    }

    private final UserService userService = new UserService();

    @Override
    public Response handleRequest(Request request) {
        String username = pathParam(request);
        return switch (request.getMethod()) {
            case GET -> username == null ? ok(userService.getAllUsers()) : ok(userService.getUser(username));
            case POST -> {
                NewUser body = readBody(request, NewUser.class);
                yield json(HttpStatus.CREATED, userService.createUser(body == null ? null : body.username()));
            }
            default -> methodNotAllowed();
        };
    }
}
