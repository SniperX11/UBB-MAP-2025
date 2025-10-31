package com.ubb.Domain;


public class Duck extends User {
    private TipRata tipRata;
    private double viteza;
    private double rezistenta;

    public Duck(String username, String email, String password, TipRata tipRata, double viteza, double rezistenta) {
        super(username, email, password);
        this.tipRata = tipRata;
        this.viteza = viteza;
        this.rezistenta = rezistenta;
    }
    public TipRata getTipRata() {
        return tipRata;
    }
    public double getViteza() {
        return viteza;
    }
    public double getRezistenta() {
        return rezistenta;
    }

    @Override
    public String toString() {
        return "Duck: " + username + " (ID: " + id + ", TipRata: " + tipRata + ")" ;
    }


}
