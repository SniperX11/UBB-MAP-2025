package com.ubb.Validator;

public interface Validator<T> {
    void validate(T data) throws ValidationException;
}