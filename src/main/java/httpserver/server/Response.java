package httpserver.server;

import httpserver.http.ContentType;
import httpserver.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class Response {
    private final int status;
    private final String message;
    private final String contentType;
    private final String content;

    public Response(HttpStatus httpStatus) {
        this(httpStatus, ContentType.PLAIN_TEXT, "");
    }

    public Response(HttpStatus httpStatus, ContentType contentType, String content) {
        this.status = httpStatus.code;
        this.message = httpStatus.message;
        this.contentType = contentType.type;
        this.content = content == null ? "" : content;
    }

    public int getStatus() {
        return status;
    }

    public byte[] toBytes() {
        byte[] body = content.getBytes(StandardCharsets.UTF_8);
        String localDatetime = DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(ZoneId.of("UTC")));
        String head = "HTTP/1.1 " + this.status + " " + this.message + "\r\n" +
                "Cache-Control: max-age=0\r\n" +
                "Connection: close\r\n" +
                "Date: " + localDatetime + "\r\n" +
                "Content-Type: " + this.contentType + "\r\n" +
                "Content-Length: " + body.length + "\r\n" +
                "\r\n";

        byte[] headBytes = head.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[headBytes.length + body.length];
        System.arraycopy(headBytes, 0, result, 0, headBytes.length);
        System.arraycopy(body, 0, result, headBytes.length, body.length);
        return result;
    }
}
