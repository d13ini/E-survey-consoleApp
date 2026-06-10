package repositories;

import models.Response;
import java.util.*;

public class ResponseRepository extends InMemoryRepository<Response>
        implements Repository<Response, Integer> {


    @Override
    public Response save(Response response) {
        store.put(response.getId(), response);
        return response;
    }



    public List<Response> findBySurveyId(int surveyId) {
        List<Response> result = new ArrayList<>();
        for (Response r : store.values()) {
            if (r.getSurveyId() == surveyId) result.add(r);
        }
        return result;
    }

    public List<Response> findByUserId(int userId) {
        List<Response> result = new ArrayList<>();
        for (Response r : store.values()) {
            if (r.getUserId() != null && r.getUserId() == userId) {
                result.add(r);
            }
        }
        return result;
    }
}