package services;

import exceptions.UserNotFoundException;
import models.User;
import repositories.UserRepository;
import java.util.List;
import storage.UserStorage;


public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) {

        this.repo = repo;

        List<User> users = UserStorage.load();

        for (User user : users) {
            repo.save(user);
        }
    }
    public User createUser(User user) {

        repo.save(user);

        UserStorage.save(
                repo.findAll());

        return user;
    }

    public User getUser(int id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User nuk u gjet: " + id));
    }
    public List<User> listUsers() { return repo.findAll(); }

    public User getUserByName(String name) {
        return repo.findByName(name);
    }
}
