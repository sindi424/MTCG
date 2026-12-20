package mtcg.controller;

import httpserver.http.HttpStatus;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.model.Card;
import mtcg.service.PackageService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class PackageController extends AbstractController {

    private final PackageService packageService;

    public PackageController(PackageService packageService) {
        this.packageService = packageService;
    }

    @Override
    public Response handleRequest(Request request) {
        return switch (request.getMethod()) {
            case GET -> ok(Map.of("available", packageService.availablePackages(), "price", PackageService.PACKAGE_PRICE));
            case POST -> {
                // body is optional, without one we get a random package
                Card[] cards = readBody(request, Card[].class);
                List<Card> created = packageService.createPackage(cards == null ? null : Arrays.asList(cards));
                yield json(HttpStatus.CREATED, created);
            }
            default -> methodNotAllowed();
        };
    }
}
