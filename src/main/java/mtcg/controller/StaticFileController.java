package mtcg.controller;

import httpserver.http.ContentType;
import httpserver.http.HttpStatus;
import httpserver.http.Method;
import httpserver.server.Request;
import httpserver.server.Response;
import httpserver.server.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** serves the frontend from src/main/resources/public */
public class StaticFileController implements RestController {

    @Override
    public Response handleRequest(Request request) {
        String path = request.getPathname();
        if (request.getMethod() != Method.GET || path.contains("..")) {
            return new Response(HttpStatus.NOT_FOUND, ContentType.PLAIN_TEXT, "Not found");
        }
        if (path.equals("/")) {
            path = "/index.html";
        }

        try (InputStream in = getClass().getResourceAsStream("/public" + path)) {
            if (in == null) {
                return new Response(HttpStatus.NOT_FOUND, ContentType.PLAIN_TEXT, "Not found");
            }
            return new Response(HttpStatus.OK, contentTypeFor(path), new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new Response(HttpStatus.INTERNAL_SERVER_ERROR, ContentType.PLAIN_TEXT, "Could not read file");
        }
    }

    private ContentType contentTypeFor(String path) {
        if (path.endsWith(".css")) return ContentType.CSS;
        if (path.endsWith(".js")) return ContentType.JAVASCRIPT;
        return ContentType.HTML;
    }
}
