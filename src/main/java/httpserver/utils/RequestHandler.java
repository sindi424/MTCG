package httpserver.utils;

import httpserver.http.ContentType;
import httpserver.http.HttpStatus;
import httpserver.server.Request;
import httpserver.server.Response;
import httpserver.server.RestController;
import mtcg.service.ApiException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class RequestHandler implements Runnable {
    private final Socket clientSocket;
    private final Router router;

    public RequestHandler(Socket clientSocket, Router router) {
        this.clientSocket = clientSocket;
        this.router = router;
    }

    @Override
    public void run() {
        try (Socket socket = this.clientSocket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            Request request = new RequestBuilder().buildRequest(reader);
            Response response = handle(request);

            System.out.println(request.getMethod() + " " + request.getUrlContent() + " -> " + response.getStatus());
            out.write(response.toBytes());
            out.flush();
        } catch (IOException e) {
            System.err.println(Thread.currentThread().getName() + " Error: " + e.getMessage());
        }
    }

    private Response handle(Request request) {
        if (request.getMethod() == null || request.getPathname() == null) {
            return error(HttpStatus.BAD_REQUEST, "Bad request");
        }

        RestController controller = this.router.resolve(request.getServiceRoute());
        if (controller == null) {
            return error(HttpStatus.NOT_FOUND, "Not found");
        }

        try {
            return controller.handleRequest(request);
        } catch (ApiException e) {
            return error(e.getStatus(), e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on the server");
        }
    }

    private Response error(HttpStatus status, String message) {
        String json = "{\"error\":\"" + message.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
        return new Response(status, ContentType.JSON, json);
    }
}
