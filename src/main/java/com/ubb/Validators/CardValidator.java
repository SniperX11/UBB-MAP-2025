package com.ubb.Validators;

import com.ubb.Domain.Card;

public class CardValidator implements Validator<Card> {
    @Override
    public void validate(Card entity) throws ValidationException {
        if(entity.getNumeCard() == null || entity.getNumeCard().trim().isEmpty()) {
            throw new ValidationException("Numele cardului nu poate fi null sau gol.");
        }
    }
}
