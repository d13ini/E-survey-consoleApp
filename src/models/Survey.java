package models;

import interfaces.Displayable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Survey implements Displayable, Serializable {
    private final int id;
    private String title;
    private final List<Question<?>> questions = new ArrayList<>();

    public Survey(int id, String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Titulli i survey nuk mund të jetë bosh.");
        this.id = id;
        this.title = title;
    }

    public int getId()       { return id; }
    public String getTitle() { return title; }

    public void setTitle(String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Titulli nuk mund të jetë bosh.");
        this.title = title;
    }

    public List<Question<?>> getQuestions() { return List.copyOf(questions); }

    public void addQuestion(Question<?> q) {
        if (q == null) throw new IllegalArgumentException("Pyetja nuk mund të jetë null.");
        questions.add(q);
    }

    public boolean removeQuestionById(int questionId) {
        return questions.removeIf(q -> q.getId() == questionId);
    }

    public Question<?> findQuestionById(int questionId) {
        for (Question<?> q : questions) {
            if (q.getId() == questionId) return q;
        }
        return null;
    }

    @Override
    public void display() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.printf("  Survey #%d: %s%n", id, title);
        System.out.println("  Numri i pyetjeve: " + questions.size());
        System.out.println("╚══════════════════════════════════════╝");
        if (questions.isEmpty()) {
            System.out.println("  (Ky survey nuk ka pyetje ende.)");
        } else {
            for (Question<?> q : questions) {
                q.display();   // ← polimorfizëm: çdo nënklasë shfaq veten ndryshe
            }
        }
    }

    @Override
    public String toString() {
        return "Survey{id=" + id + ", title='" + title + "', questions=" + questions.size() + "}";
    }
}