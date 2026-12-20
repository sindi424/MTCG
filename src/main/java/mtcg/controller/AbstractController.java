package mtcg.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import httpserver.http.ContentType;
import httpserver.http.HttpStatus;
import httpserver.server.HeaderMap;
import httpserver.server.Request;
import httpserver.server.Response;
import httpserver.server.RestController;
import mtcg.model.User;
import mtcg.service.ApiException;
import mtcg.service.UserService;

public abstract class AbstractController implements RestController {

    protected static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

    private static final String TOKEN_SUFFIX = "-mtcgToken";

    private final UserService userService = new UserService();

    /**
     * No login on purpose, the token is just "Bearer username-mtcgToken" like in the curl script.
     */
    protected User currentUser(Request request) {
        String header = request.getHeaderMap().getHeader(HeaderMap.AUTHORIZATION_HEADER);
        if (header == null || !header.startsWith("Bearer ") || !header.endsWith(TOKEN_SUFFIX)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Missing or invalid token");
        }
        String username = header.substring("Bearer ".length(), header.length() - TOKEN_SUFFIX.length());
        try {
            return userService.getUser(username);
        } catch (ApiException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unknown user in token");
        }
    }

    protected <T> T readBody(Request request, Class<T> type) {
        if (request.getBody() == null || request.getBody().isBlank()) {
            return null;
        }
        try {
            return MAPPER.readValue(request.getBody(), type);
        } catch (JsonProcessingException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid JSON body");
        }
    }

    protected Response json(HttpStatus status, Object body) {
        try {
            return new Response(status, ContentType.JSON, MAPPER.writeValueAsString(body));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    protected Response ok(Object body) {
        return json(HttpStatus.OK, body);
    }

    /** the part of the path after the route, e.g. "/tradings/123" -> "123" */
    protected String pathParam(Request request) {
        return request.getPathParts().size() > 1 ? request.getPathParts().get(1) : null;
    }

    protected Response methodNotAllowed() {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Method not supported for this route");
    }
}
