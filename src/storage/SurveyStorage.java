package storage;

import models.Survey;


import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SurveyStorage {

    private static final String FILE =
            "data/surveys.dat";

    public static void save(
            List<Survey> users) {

        try (ObjectOutputStream out =
                     new ObjectOutputStream(
                             new FileOutputStream(FILE))) {

            out.writeObject(users);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Survey> load() {
        {

            File file = new File(FILE);

            if (!file.exists()) {
                return new ArrayList<>();
            }

            try (ObjectInputStream in =
                         new ObjectInputStream(
                                 new FileInputStream(FILE))) {

                return (List<Survey>)
                        in.readObject();

            } catch (Exception e) {

                return new ArrayList<>();
            }
        }
    }
}