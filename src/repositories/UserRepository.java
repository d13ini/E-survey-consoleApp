package repositories;

import models.User;
import java.util.*;

public class UserRepository extends InMemoryRepository<User>
        implements Repository<User, Integer> {


    @Override
    public User save(User user) {
        store.put(user.getId(), user);
        return user;
    }


    public User findByName(String name) {

        for (User user : store.values()) {

            if (user.getName().equalsIgnoreCase(name)) {
                return user;
            }
        }

        return null;
    }
}
