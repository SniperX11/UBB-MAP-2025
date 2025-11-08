package com.ubb.Domain;


public class Duck extends User {
    private TipRata tip;
    private double viteza;
    private double rezistenta;
    private Long cardId;

    public Duck(String username, String email, String password, TipRata tipRata, double viteza, double rezistenta) {
        super(username, email, password);
        this.tip = tipRata;
        this.viteza = viteza;
        this.rezistenta = rezistenta;
        this.cardId = null;
    }
    public TipRata getTipRata() {
        return tip;
    }
    public void setTipRata(TipRata tipRata) {
        this.tip = tipRata;
    }
    public double getViteza() {
        return viteza;
    }
    public void setViteza(double viteza) {
        this.viteza = viteza;
    }
    public double getRezistenta() {
        return rezistenta;
    }
    public void setRezistenta(double rezistenta) {
        this.rezistenta = rezistenta;
    }

    public Long getCardId() {
        return this.cardId;
    }
    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }


    @Override
    public String toString() {
        return "Duck {"+
                "ID: " + getId() +
                ", Username: " + getUsername() +
                ", Tip Rata: " + tip +
                "}";
    }

}
