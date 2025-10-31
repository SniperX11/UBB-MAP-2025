package com.ubb.Validator;

public class PositiveDoubleValidator implements Validator<Double> {
    @Override
    public void validate(Double value) throws ValidationException {
        if (value == null || value <= 0) {
            throw new ValidationException("Valoarea numerica (viteza/rezistenta) trebuie sa fie pozitiva.");
        }
    }
}
