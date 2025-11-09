package com.ubb.Repository.FileRepo;

import com.ubb.Domain.Card;
import com.ubb.Validators.Validator;

import java.util.List;

public class CardFileRepository extends AbstractFileRepository<Long, Card> {

    public CardFileRepository(Validator<Card> validator, String fileName) {
        super(fileName, validator);
    }
    @Override
    protected Card extractEntity(List<String> atributes) {
        //Format: id;numeCard
        Long id = Long.parseLong(atributes.get(0));
        String numeCard = atributes.get(1);
        Card card = new Card( numeCard);
        card.setId(id);
        return card;
    }

    @Override
    protected String createEntityAsString(Card entity) {
        return entity.getId() + ";" + entity.getNumeCard();
    }
}
