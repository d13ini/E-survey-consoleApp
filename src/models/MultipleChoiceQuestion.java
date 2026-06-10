package models;

import enums.QuestionType;
import java.util.List;

public class MultipleChoiceQuestion extends Question<String> {
    private final List<String> options;

    public MultipleChoiceQuestion(int id, String text, List<String> options, boolean required) {
        super(id, text, QuestionType.MULTIPLE_CHOICE, required);
        if (options == null || options.size() < 2)
            throw new IllegalArgumentException("Duhet të ketë të paktën 2 opsione.");
        this.options = List.copyOf(options);
    }

    public List<String> getOptions() { return options; }

    @Override
    public boolean validateAnswer(
            String answer) {

        if (!isRequired() &&
                (answer == null ||
                        answer.trim().isEmpty()))
            return true;

        if (answer == null)
            return false;

        return options.stream()
                .anyMatch(opt ->
                        opt.equalsIgnoreCase(answer));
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
        System.out.println("\n[Zgjedhje #" + getId() + "] " + getText() + (isRequired() ? " *" : ""));
        for (int i = 0; i < options.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + options.get(i));
        }
        System.out.println("  Shkruaj saktësisht njërin prej opsioneve.");
    }

    @Override
    public String toString() {
        return super.toString() + " Opsionet: " + String.join(", ", options);
    }
}