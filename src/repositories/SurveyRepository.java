package repositories;

import models.Survey;
import java.util.*;

public class SurveyRepository extends InMemoryRepository<Survey>
        implements Repository<Survey, Integer> {

    @Override
    public Survey save(Survey survey) {
        store.put(survey.getId(), survey);
        return survey;
    }


}
