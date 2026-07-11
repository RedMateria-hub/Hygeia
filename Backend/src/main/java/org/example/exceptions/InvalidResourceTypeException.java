package org.example.exceptions;

public class InvalidResourceTypeException extends RuntimeException {

    public InvalidResourceTypeException(String message) {
        super(message);
    }
}
