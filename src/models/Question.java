package models;

import enums.QuestionType;
import interfaces.Displayable;
import interfaces.Validatable;

import java.io.Serializable;

public abstract class Question <T> implements Displayable , Validatable<T>, Serializable {
    private final int id;
    private final String text;
    private final QuestionType type;
    private final boolean required;

    public Question(int id,String text,QuestionType type,boolean required) {
        this.id = id;
        this.text = text;
        this.type = type;
        this.required = required;
    }

    public int getId() {
        return id;
    }
    public String getText() {
        return text;
    }
    public QuestionType getType() {
        return type;
    }
    public boolean isRequired() {
        return required;
    }

    /*
     * Validate the provided answer value for this question.
     * Returns true if valid, false otherwise.
     */
    public abstract boolean validateAnswer(T answer);

    public abstract T parseAnswer(String raw);


    @Override
    public abstract void display();


    @Override
    public String toString() {
        return "[" + type + "] (" + id + ") " + text + (required ? " *" : "");
    }
}

