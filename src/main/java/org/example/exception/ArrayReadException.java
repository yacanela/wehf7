package org.example;

public class ArrayReadException extends Exception {
    public ArrayReadException(String message) {
        super(message);
    }
    public ArrayReadException(String message, Throwable cause) {
        super(message, cause);
    }
}