package com.ubb.Validator;

public class EmailValidator implements Validator<String> {
    @Override
    public void validate(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new ValidationException("Email invalid: Trebuie să contina '@' si sa nu fie gol.");
        }
    }
}
