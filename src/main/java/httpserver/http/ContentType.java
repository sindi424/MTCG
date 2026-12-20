package httpserver.http;

public enum ContentType {
    PLAIN_TEXT("text/plain; charset=utf-8"),
    HTML("text/html; charset=utf-8"),
    CSS("text/css; charset=utf-8"),
    JAVASCRIPT("application/javascript; charset=utf-8"),
    JSON("application/json; charset=utf-8");

    public final String type;

    ContentType(String type) {
        this.type = type;
    }
}
