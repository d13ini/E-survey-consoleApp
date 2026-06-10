package utils;

import models.Answer;
import models.Question;

public final class ConsoleUtils {
    private ConsoleUtils() {}

    /**
     * Validate a Question<?> with an Object value.
     * Centralizes the unchecked cast in one place.
     */
    @SuppressWarnings("unchecked")
    public static <T> boolean validateQuestionAnswer(Question<T> q, Object value) {
        return q.validateAnswer((T) value);
    }

    /**
     * Create an Answer<?> instance from a question id and a value.
     * Uses Object as the generic type to avoid inference issues in callers.
     */
    public static Answer<Object> createAnswer(int questionId, Object value) {
        return new Answer<>(questionId, (Object) value);
    }

    /**
     * Parse a boolean-like string into Boolean.
     * Returns null if input is empty or cannot be parsed.
     */
    public static Boolean parseBoolean(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("t") || s.equalsIgnoreCase("po") || s.equalsIgnoreCase("yes") || s.equalsIgnoreCase("y"))
            return Boolean.TRUE;
        if (s.equalsIgnoreCase("false") || s.equalsIgnoreCase("f") || s.equalsIgnoreCase("jo") || s.equalsIgnoreCase("no") || s.equalsIgnoreCase("n"))
            return Boolean.FALSE;
        return null;
    }

    /**
     * Parse an integer string into Integer.
     * Returns null if input is empty or cannot be parsed.
     */
    public static Integer parseInteger(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
