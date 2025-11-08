package com.ubb.Validators;

import com.ubb.Domain.Friendship;

public class FriendshipValidator implements Validator<Friendship> {
    @Override
    public void validate(Friendship entity) throws ValidationException {
        if(entity.getUserId1().equals(entity.getUserId2())) {
            throw new ValidationException("Prietenia nu poate fi creata intre acelasi utilizator.");
        }
    }
}
