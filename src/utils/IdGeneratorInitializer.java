package utils;

import models.Response;
import models.Survey;
import models.User;

import java.util.List;

public class IdGeneratorInitializer {

    public static void initialize(
            List<User> users,
            List<Survey> surveys,
            List<Response> responses) {

        int maxUserId = users.stream()
                .mapToInt(User::getId)
                .max()
                .orElse(0);

        int maxSurveyId = surveys.stream()
                .mapToInt(Survey::getId)
                .max()
                .orElse(0);

        int maxResponseId = responses.stream()
                .mapToInt(Response::getId)
                .max()
                .orElse(0);

        int maxId = Math.max(
                maxUserId,
                Math.max(maxSurveyId, maxResponseId));

        IdGenerator.getInstance()
                .setCounter(maxId + 1);
    }
}