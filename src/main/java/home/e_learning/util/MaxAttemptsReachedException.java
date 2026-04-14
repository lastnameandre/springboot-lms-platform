package home.e_learning.util;

public class MaxAttemptsReachedException extends RuntimeException{
    public MaxAttemptsReachedException(String message) {
        super(message);
    }
}
