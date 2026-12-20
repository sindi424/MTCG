package mtcg.controller;

import httpserver.http.Method;
import httpserver.server.Request;
import httpserver.server.Response;
import mtcg.service.PackageService;

public class TransactionController extends AbstractController {

    private final PackageService packageService;

    public TransactionController(PackageService packageService) {
        this.packageService = packageService;
    }

    @Override
    public Response handleRequest(Request request) {
        if (request.getMethod() == Method.POST && "packages".equals(pathParam(request))) {
            return ok(packageService.buyPackage(currentUser(request)));
        }
        return methodNotAllowed();
    }
}
