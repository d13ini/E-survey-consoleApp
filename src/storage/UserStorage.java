package storage;

import models.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserStorage {

    private static final String FILE =
            "data/users.dat";

    public static void save(
            List<User> users) {

        try(ObjectOutputStream out =
                    new ObjectOutputStream(
                            new FileOutputStream(FILE))) {

            out.writeObject(users);

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<User> load() {

        File file = new File(FILE);

        if(!file.exists()) {
            return new ArrayList<>();
        }

        try(ObjectInputStream in =
                    new ObjectInputStream(
                            new FileInputStream(FILE))) {

            return (List<User>)
                    in.readObject();

        } catch(Exception e) {

            return new ArrayList<>();
        }
    }
}