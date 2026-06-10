package models;

import enums.QuestionType;

public class TextQuestion extends Question<String> {

    public TextQuestion(int id, String text, boolean required) {
        super(id, text, QuestionType.TEXT, required);
    }

    @Override
    public boolean validateAnswer(String answer) {
        if (!isRequired() && (answer == null || answer.trim().isEmpty())) return true;
        return answer != null && !answer.trim().isEmpty();
    }



    @Override
    public String parseAnswer(
            String raw) {

        String value = raw.trim();

        return value.isEmpty()
                ? null
                : value;
    }

    @Override
    public void display() {
        System.out.println("\n[Tekst #" + getId() + "] " + getText() + (isRequired() ? " *" : ""));
        System.out.println("  Shkruaj përgjigjen tuaj:");
    }

    @Override
    public String toString() {
        return super.toString() + " [Tekst i lirë]";
    }
}