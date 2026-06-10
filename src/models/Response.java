package models;

import interfaces.Displayable;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Response implements Displayable, Serializable {
    private final int id;
    private final int surveyId;
    private final Integer userId;
    private final LocalDateTime submittedAt;
    private final List<Answer<?>> answers = new ArrayList<>();

    public Response(int id, int surveyId, Integer userId) {
        this.id         = id;
        this.surveyId   = surveyId;
        this.userId     = userId;
        this.submittedAt = LocalDateTime.now();
    }

    public void addAnswer(Answer<?> answer) {

        boolean exists =
                answers.stream()
                        .anyMatch(a ->
                                a.getQuestionId()
                                        == answer.getQuestionId());

        if (exists) {

            throw new IllegalArgumentException(
                    "Pyetja është përgjigjur më parë.");
        }

        answers.add(answer);
    }
    public List<Answer<?>> getAnswers()     { return List.copyOf(answers); }
    public int getSurveyId()                { return surveyId; }
    public Integer getUserId()              { return userId; }
    public LocalDateTime getSubmittedAt()   { return submittedAt; }
    public int getId()                      { return id; }

    @Override
    public void display() {
        String time = submittedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        System.out.println("Përgjigje #" + id +
                " | Survey: #" + surveyId +
                " | User: " + (userId != null ? "#" + userId : "Anonim") +
                " | " + time);
        for (Answer<?> a : answers) {
            System.out.println("  Pyetja #" + a.getQuestionId() + ": " + a.getValue());
        }
    }

    @Override
    public String toString() {
        return "Response{id=" + id + ", surveyId=" + surveyId
                + ", userId=" + userId + ", answers=" + answers.size() + "}";
    }
}