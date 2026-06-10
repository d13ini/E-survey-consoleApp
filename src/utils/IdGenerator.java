package utils;

public class IdGenerator {

    private static IdGenerator instance;
    private int counter = 1;

    private IdGenerator() {}

    public static synchronized IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }

    public synchronized int nextId() {
        return counter++;
    }

    public synchronized void setCounter(int counter) {
        this.counter = counter;
    }

    public synchronized int getCounter() {
        return counter;
    }
}