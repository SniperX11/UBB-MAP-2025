package com.ubb.Service;

import com.ubb.Domain.Card;
import com.ubb.Domain.Duck;
import com.ubb.Domain.Tuple;
import com.ubb.Domain.User;
import com.ubb.Repository.Repository;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class CardService {
    private final Repository<Long, Card> cardRepo;
    private final Repository<Long, User> userRepo;
    private final AtomicLong idCounter = new AtomicLong(0);
    public CardService(Repository<Long, Card> cardRepo, Repository<Long, User> userRepo) {
        this.cardRepo = cardRepo;
        this.userRepo = userRepo;
        this.idCounter.set(StreamSupport.stream(cardRepo.findAll().spliterator(), false)
                .map(Card::getId)
                .max(Long::compare)
                .orElse(0L));
    }

    private Long getNextId() {
        return idCounter.incrementAndGet();
    }

    public Card addCard(String numeCard) {
        Card card = new Card(numeCard);
        Long id = getNextId();
        card.setId(id);
        return cardRepo.save(card);
    }

    public Card deteleCard(Long id) {
        getCardMembers(id).forEach(duck -> {
            duck.setCardId(null);
            userRepo.update(duck);
        } );

        return cardRepo.delete(id);
    }

    public List<Duck> getCardMembers(Long cardId) {
        return StreamSupport.stream(userRepo.findAll().spliterator(), false)
                .filter(u -> u instanceof Duck)
                .map(u->(Duck)u)
                .filter(d-> Objects.equals(d.getCardId(),cardId))
                .collect(Collectors.toList());
    }

    public void addDuckToCard(Long cardId,Long duckId){
        Card card = cardRepo.findOne(cardId);
        if(card == null){
            throw new IllegalArgumentException("Cardul nu exista");
        }
        User user = userRepo.findOne(duckId);
        if(!(user instanceof Duck)){
            throw new IllegalArgumentException("Doar ratele pot fi adaugate");
        }
        Duck duck = (Duck) user;
        if(duck.getCardId() != null){
            throw new IllegalArgumentException("Rata face deja parte dintr-un card");
        }
        duck.setCardId(cardId);
        userRepo.update(duck);
    }

    public void removeDuckFromCard(Long duckId){
        User user = userRepo.findOne(duckId);
        if(!(user instanceof Duck)){
            throw new IllegalArgumentException("Doar ratele pot fi eliminate");
        }
        Duck duck = (Duck) user;
        if(duck.getCardId() == null){
            throw new IllegalArgumentException("Rata nu face parte din acest card");
        }
        duck.setCardId(null);
        userRepo.update(duck);
    }

    public Tuple<Double,Double> getPerformantaMedie(Long cardId){
        List<Duck> members = getCardMembers(cardId);
        if(members.isEmpty()){
            return new Tuple<>(0.0,0.0);
        }
        double vitezaMedie = members.stream().mapToDouble(Duck::getViteza).sum();
        double rezistentaMedie = members.stream().mapToDouble(Duck::getRezistenta).sum();
        return new Tuple<>(vitezaMedie/members.size(),rezistentaMedie/members.size());
    }

    public Iterable<Card> getAllCards(){
        return cardRepo.findAll();
    }

}
