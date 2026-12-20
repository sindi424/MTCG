package mtcg.service;

import httpserver.http.HttpStatus;

/**
 * Thrown by the services when a request can't be done (not enough coins, card not owned, ...).
 * The RequestHandler turns it into an error response with the given status.
 */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
