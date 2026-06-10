package storage;

import models.Response;


import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ResponseStorage {

    private static final String FILE =
            "data/responses.dat";

    public static void save(
            List<Response> users) {

        try (ObjectOutputStream out =
                     new ObjectOutputStream(
                             new FileOutputStream(FILE))) {

            out.writeObject(users);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Response> load() {
        {

            File file = new File(FILE);

            if (!file.exists()) {
                return new ArrayList<>();
            }

            try (ObjectInputStream in =
                         new ObjectInputStream(
                                 new FileInputStream(FILE))) {

                return (List<Response>)
                        in.readObject();

            } catch (Exception e) {

                return new ArrayList<>();
            }
        }
    }
}