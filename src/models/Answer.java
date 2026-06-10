package models;

import java.io.Serializable;

public class Answer<T> implements Serializable {
    private final int questionId;
    private final T value;

    public Answer(int questionId, T value) {
        this.questionId = questionId;
        this.value = value;
    }

    public int getQuestionId() { return questionId; }
    public T getValue() { return value; }

    @Override
    public String toString() {
        return "Answer{questionId=" + questionId + ", value=" + value + "}";
    }
}
