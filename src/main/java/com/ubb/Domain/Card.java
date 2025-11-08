package com.ubb.Domain;

public class Card extends Entity<Long>{
    private String numeCard;

    public Card(String numeCard) {
        this.numeCard = numeCard;
    }
    public String getNumeCard() {
        return numeCard;
    }
    public void setNumeCard(String numeCard) {
        this.numeCard = numeCard;
    }

    @Override
    public String toString() {
        return "Card{" +
                "id=" + getId() +
                ", numeCard='" + numeCard + '\'' +
                '}';
    }
}
