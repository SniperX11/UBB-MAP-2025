package com.ubb.Validators;

import com.ubb.Domain.User;

public class UserValidator implements Validator<User> {
    @Override
    public void validate(User entity) throws ValidationException {
        StringBuilder errors = new StringBuilder();

        if (entity.getUsername() == null || entity.getUsername().trim().isEmpty()) {
            errors.append("Username cannot be null or empty.\n");
        }

        if (entity.getPassword() == null || entity.getPassword().length() < 6) {
            errors.append("Password cannot be null or empty.\n");
        }

        if(entity.getEmail() == null || entity.getEmail().trim().isEmpty()) {
            errors.append("Email cannot be null or empty.\n");
        }

        if(!errors.toString().isEmpty()) {
            throw new ValidationException(errors.toString().trim());
        }
    }

}
