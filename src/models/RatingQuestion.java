package models;

import enums.QuestionType;
import utils.ConsoleUtils;

public class RatingQuestion extends Question<Integer> {
    private final int min;
    private final int max;

    public RatingQuestion(int id, String text, int min, int max, boolean required) {
        super(id, text, QuestionType.RATING, required);
        if (min >= max)
            throw new IllegalArgumentException(
                    "min (" + min + ") duhet të jetë më i vogël se max (" + max + ").");
        this.min = min;
        this.max = max;
    }

    public int getMin() { return min; }
    public int getMax() { return max; }

    @Override
    public boolean validateAnswer(Integer answer) {
        if (!isRequired() && answer == null) return true;
        if (answer == null) return false;
        return answer >= min && answer <= max;
    }

    @Override
    public Integer parseAnswer(
            String raw) {

        return ConsoleUtils.parseInteger(raw);
    }

    @Override
    public void display() {
        System.out.println("\n[Vlerësim #" + getId() + "] " + getText() + (isRequired() ? " *" : ""));
        System.out.println("  Shkruaj një numër nga " + min + " deri " + max + ".");
    }

    @Override
    public String toString() {
        return super.toString() + " (Vlerë " + min + "-" + max + ")";
    }
}