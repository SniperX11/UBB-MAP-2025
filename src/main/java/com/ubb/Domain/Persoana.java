package com.ubb.Domain;

import java.util.Date;

public class Persoana extends User {
    private String nume;
    private String prenume;
    private Date dataNasterii;
    private String ocupatie;

    public Persoana(String username, String email, String password, String nume, String prenume, Date dataNasterii, String ocupatie) {
        super(username, email, password);
        this.nume = nume;
        this.prenume = prenume;
        this.dataNasterii = dataNasterii;
        this.ocupatie = ocupatie;
    }
    public String getNumeComplet() {
        return nume + " " + prenume;
    }

    @Override
    public String toString() {
        return "Persoana: " + getNumeComplet()+ " (@" + username + ", id: " + id + ")";
    }
}
