package httpserver.server;

import java.util.Map;
import java.util.TreeMap;

public class HeaderMap {
    public static final String CONTENT_LENGTH_HEADER = "Content-Length";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String HEADER_NAME_VALUE_SEPARATOR = ":";

    // header names are case insensitive (browsers and curl don't always agree)
    private final Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public void ingest(String headerLine) {
        final String[] split = headerLine.split(HEADER_NAME_VALUE_SEPARATOR, 2);
        if (split.length == 2) {
            headers.put(split[0].trim(), split[1].trim());
        }
    }

    public String getHeader(String headerName) {
        return headers.get(headerName);
    }

    public int getContentLength() {
        final String header = headers.get(CONTENT_LENGTH_HEADER);
        if (header == null) {
            return 0;
        }
        return Integer.parseInt(header);
    }
}
