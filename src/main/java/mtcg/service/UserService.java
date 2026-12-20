package mtcg.service;

import httpserver.http.HttpStatus;
import mtcg.model.User;
import mtcg.persistence.UnitOfWork;
import mtcg.persistence.repository.UserRepository;

import java.util.List;

public class UserService {

    public User createUser(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username must be 3-20 characters (letters, numbers, _)");
        }
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            UserRepository users = new UserRepository(unitOfWork);
            if (users.findByUsername(username).isPresent()) {
                throw new ApiException(HttpStatus.CONFLICT, "User " + username + " already exists");
            }
            users.create(username);
            User user = users.findByUsername(username).orElseThrow();
            unitOfWork.commitTransaction();
            return user;
        }
    }

    public User getUser(String username) {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new UserRepository(unitOfWork).findByUsername(username)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User " + username + " not found"));
        }
    }

    public List<User> getAllUsers() {
        try (UnitOfWork unitOfWork = new UnitOfWork()) {
            return new UserRepository(unitOfWork).findAll();
        }
    }
}
