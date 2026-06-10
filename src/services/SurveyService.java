package services;

import models.Survey;
import repositories.SurveyRepository;
import exceptions.SurveyNotFoundException;
import storage.SurveyStorage;

import java.util.List;

public class SurveyService {
    private final SurveyRepository repo;

    public SurveyService(SurveyRepository repo) { this.repo = repo;
        List<Survey> surveys = SurveyStorage.load();

        for (Survey survey : surveys) {
            repo.save(survey);
        }
    }

    public Survey createSurvey(Survey survey) {
        Survey savedSurvey = repo.save(survey);
        SurveyStorage.save(repo.findAll());
        return savedSurvey;
    }

    public Survey getSurvey(int id) {
        return repo.findById(id).orElseThrow(() -> new SurveyNotFoundException("Survey not found: " + id));
    }

    public List<Survey> listSurveys() {
        return repo.findAll();
    }

    public void deleteSurvey(int id) {
        repo.deleteById(id);
        SurveyStorage.save(repo.findAll());
    }

    public void saveChanges() {

        SurveyStorage.save(
                repo.findAll());
    }
}
