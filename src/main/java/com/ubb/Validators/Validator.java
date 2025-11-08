package com.ubb.Validators;

public interface Validator<T> {
    void validate(T Entity) throws ValidationException;
}
