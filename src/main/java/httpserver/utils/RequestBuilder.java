package httpserver.utils;

import httpserver.http.Method;
import httpserver.server.Request;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Locale;

public class RequestBuilder {
    public Request buildRequest(BufferedReader bufferedReader) throws IOException {
        Request request = new Request();
        String line = bufferedReader.readLine();

        if (line == null || line.isBlank()) {
            return request;
        }

        String[] splitFirstLine = line.split(" ");
        request.setMethod(getMethod(splitFirstLine[0]));
        request.setUrlContent(splitFirstLine[1]);

        line = bufferedReader.readLine();
        while (line != null && !line.isEmpty()) {
            request.getHeaderMap().ingest(line);
            line = bufferedReader.readLine();
        }

        int contentLength = request.getHeaderMap().getContentLength();
        if (contentLength > 0) {
            // read() can return less than asked for, so keep reading until we have everything
            char[] buffer = new char[contentLength];
            int read = 0;
            while (read < contentLength) {
                int n = bufferedReader.read(buffer, read, contentLength - read);
                if (n == -1) break;
                read += n;
            }
            request.setBody(new String(buffer, 0, read));
        }

        return request;
    }

    private Method getMethod(String methodString) {
        return Method.valueOf(methodString.toUpperCase(Locale.ROOT));
    }
}
