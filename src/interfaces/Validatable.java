package interfaces;
@FunctionalInterface
public interface Validatable<T> {
    boolean validateAnswer(T answer);
}
