package models;

import enums.QuestionType;
import utils.ConsoleUtils;

public class TrueFalseQuestion extends Question<Boolean> {

    public TrueFalseQuestion(int id, String text, boolean required) {
        super(id, text, QuestionType.TRUE_FALSE, required);
    }

    @Override
    public boolean validateAnswer(Boolean answer) {
        if (!isRequired() && answer == null) return true;
        return answer != null;
    }

    @Override
    public Boolean parseAnswer(String raw) {

        return ConsoleUtils.parseBoolean(raw);
    }

    @Override
    public void display() {
        System.out.println("\n[Po/Jo #" + getId() + "] " + getText() + (isRequired() ? " *" : ""));
        System.out.println("  Opsionet: true / false   (ose: yes/no, y/n)");
    }

    @Override
    public String toString() {
        return super.toString() + " [Po/Jo]";
    }
}