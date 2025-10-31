package com.ubb.Validator;


public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}