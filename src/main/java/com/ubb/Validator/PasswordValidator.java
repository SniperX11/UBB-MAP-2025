package com.ubb.Validator;

public class PasswordValidator implements Validator<String> {
    @Override
    public void validate(String password) throws ValidationException {
        if (password == null || password.length() < 4) {
            throw new ValidationException("Parola invalida: Trebuie sa aiba minim 4 caractere.");
        }
    }
}