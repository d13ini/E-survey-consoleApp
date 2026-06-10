package services;

import models.*;
import repositories.ResponseRepository;
import repositories.SurveyRepository;
import exceptions.InvalidAnswerException;
import java.util.List;
import storage.ResponseStorage;

public class ResponseService {
    private final ResponseRepository responseRepo;
    private final SurveyRepository   surveyRepo;

    public ResponseService(
            ResponseRepository responseRepo,
            SurveyRepository surveyRepo) {

        this.responseRepo = responseRepo;
        this.surveyRepo = surveyRepo;

        List<Response> responses =
                ResponseStorage.load();

        for (Response response : responses) {

            responseRepo.save(response);
        }
    }

    public Response submitResponse(Response response) {
        Survey survey = surveyRepo.findById(response.getSurveyId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Survey nuk u gjet: " + response.getSurveyId()));

        for (Question<?> q : survey.getQuestions()) {

            if (q.isRequired()) {

                boolean found =
                        response.getAnswers()
                                .stream()
                                .anyMatch(a ->
                                        a.getQuestionId()
                                                == q.getId());

                if (!found) {

                    throw new InvalidAnswerException(
                            "Pyetja e detyrueshme mungon: "
                                    + q.getText());
                }
            }
        }

        for (Answer<?> ans : response.getAnswers()) {
            Question<?> q = survey.findQuestionById(ans.getQuestionId());
            if (q == null)
                throw new InvalidAnswerException("Pyetja nuk u gjet: " + ans.getQuestionId());
            boolean valid;
            try {
                valid = validateGeneric(q, ans.getValue());
            } catch (ClassCastException e) {
                throw new InvalidAnswerException(
                        "Tipi i gabuar i përgjigjes për pyetjen " + q.getId());
            }
            if (!valid)
                throw new InvalidAnswerException(
                        "Përgjigje e pavlefshme për pyetjen " + q.getId());
        }

        responseRepo.save(response);

        ResponseStorage.save(
                responseRepo.findAll());

        return response;
    }

    @SuppressWarnings("unchecked")
    private <T> boolean validateGeneric(Question<T> q, Object value) {
        return q.validateAnswer((T) value);
    }

    public List<Response> getResponsesForSurvey(int surveyId) {
        return responseRepo.findBySurveyId(surveyId);
    }

    public List<Response> getResponsesForUser(int userId) {
        return responseRepo.findByUserId(userId);
    }
}