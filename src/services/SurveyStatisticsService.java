package services;

import models.*;
import repositories.ResponseRepository;
import repositories.SurveyRepository;

import java.util.*;

public class SurveyStatisticsService {

    private final ResponseRepository responseRepo;
    private final SurveyRepository   surveyRepo;

    public SurveyStatisticsService(
            ResponseRepository responseRepo,
            SurveyRepository   surveyRepo) {

        this.responseRepo = responseRepo;
        this.surveyRepo   = surveyRepo;
    }

    public int totalResponses(int surveyId) {
        return responseRepo.findBySurveyId(surveyId).size();
    }

    public OptionalDouble averageRating(int surveyId, int questionId) {
        return responseRepo.findBySurveyId(surveyId).stream()
                .flatMap(r -> r.getAnswers().stream())
                .filter(a -> a.getQuestionId() == questionId
                        && a.getValue() instanceof Integer)
                .mapToInt(a -> (Integer) a.getValue())
                .average();
    }

    public Map<String, Long> trueFalseDistribution(int surveyId, int questionId) {
        List<Response> responses = responseRepo.findBySurveyId(surveyId);
        long trueCount  = responses.stream().flatMap(r -> r.getAnswers().stream())
                .filter(a -> a.getQuestionId() == questionId && Boolean.TRUE.equals(a.getValue())).count();
        long falseCount = responses.stream().flatMap(r -> r.getAnswers().stream())
                .filter(a -> a.getQuestionId() == questionId && Boolean.FALSE.equals(a.getValue())).count();
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("Po (true)",  trueCount);
        result.put("Jo (false)", falseCount);
        return result;
    }

    public Map<String, Long> multipleChoiceDistribution(int surveyId, int questionId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        Survey survey = surveyRepo.findById(surveyId).orElse(null);
        if (survey != null) {
            Question<?> q = survey.findQuestionById(questionId);
            if (q instanceof MultipleChoiceQuestion mcq)
                for (String opt : mcq.getOptions()) counts.put(opt, 0L);
        }
        for (Response r : responseRepo.findBySurveyId(surveyId))
            for (Answer<?> a : r.getAnswers())
                if (a.getQuestionId() == questionId && a.getValue() instanceof String val)
                    counts.merge(val, 1L, Long::sum);
        Map<String, Long> sorted = new LinkedHashMap<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    public List<String> textAnswers(int surveyId, int questionId) {
        List<String> texts = new ArrayList<>();
        for (Response r : responseRepo.findBySurveyId(surveyId))
            for (Answer<?> a : r.getAnswers())
                if (a.getQuestionId() == questionId && a.getValue() instanceof String val)
                    texts.add(val);
        return texts;
    }

    public void printSurveyStatistics(int surveyId) {
        Survey survey = surveyRepo.findById(surveyId).orElse(null);
        if (survey == null) { System.out.println("Survey nuk u gjet."); return; }

        int total = totalResponses(surveyId);
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.printf("  STATISTIKAT: %s%n", survey.getTitle());
        System.out.println("  Përgjigje totale: " + total);
        System.out.println("╚══════════════════════════════════════════╝");

        if (total == 0) { System.out.println("  (Nuk ka ende përgjigje.)"); return; }

        for (Question<?> q : survey.getQuestions()) {
            System.out.println("\n──────────────────────────────────────────");
            System.out.println("Pyetja #" + q.getId() + ": " + q.getText());

            switch (q.getType()) {
                case RATING -> {
                    OptionalDouble avg = averageRating(surveyId, q.getId());
                    RatingQuestion rq = (RatingQuestion) q;
                    if (avg.isPresent()) {
                        System.out.printf("  Mesatarja: %.2f  (shkalla %d–%d)%n",
                                avg.getAsDouble(), rq.getMin(), rq.getMax());
                        int filled = (int) Math.round(
                                (avg.getAsDouble() - rq.getMin()) / (rq.getMax() - rq.getMin()) * 20);
                        System.out.println("  [" + "█".repeat(filled) + "░".repeat(20 - filled) + "]");
                    } else System.out.println("  (Pa përgjigje)");
                }
                case TRUE_FALSE -> {
                    Map<String, Long> dist = trueFalseDistribution(surveyId, q.getId());
                    long ans = dist.values().stream().mapToLong(Long::longValue).sum();
                    dist.forEach((k, v) -> System.out.printf("  %-12s : %d  (%.1f%%)%n",
                            k, v, ans > 0 ? v * 100.0 / ans : 0));
                }
                case MULTIPLE_CHOICE -> {
                    Map<String, Long> dist = multipleChoiceDistribution(surveyId, q.getId());
                    long ans = dist.values().stream().mapToLong(Long::longValue).sum();
                    dist.forEach((k, v) -> System.out.printf("  %-20s : %d  (%.1f%%)%n",
                            k, v, ans > 0 ? v * 100.0 / ans : 0));
                }
                case TEXT -> {
                    List<String> texts = textAnswers(surveyId, q.getId());
                    System.out.println("  Përgjigje tekst (" + texts.size() + "):");
                    for (int i = 0; i < texts.size(); i++)
                        System.out.println("  " + (i + 1) + ". \"" + texts.get(i) + "\"");
                }
            }
        }
        System.out.println("\n══════════════════════════════════════════");
    }
}