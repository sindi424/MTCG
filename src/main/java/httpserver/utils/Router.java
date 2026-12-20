package httpserver.utils;

import httpserver.server.RestController;

import java.util.HashMap;
import java.util.Map;

public class Router {
    private final Map<String, RestController> serviceRegistry = new HashMap<>();
    private RestController fallback;

    public void addService(String route, RestController service) {
        this.serviceRegistry.put(route, service);
    }

    public void removeService(String route) {
        this.serviceRegistry.remove(route);
    }

    // used for everything that isn't an api route (frontend files)
    public void setFallback(RestController fallback) {
        this.fallback = fallback;
    }

    public RestController resolve(String route) {
        RestController controller = route == null ? null : this.serviceRegistry.get(route);
        return controller != null ? controller : fallback;
    }
}
