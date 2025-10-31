package com.ubb.Domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class User {
    private static long idCounter = 0;

    protected long id;
    protected String username;
    protected String email;
    protected String password;
    //protected List<User> prieteni;

    public User(String username, String email, String password) {
        this.id = ++idCounter;
        this.username = username;
        this.email = email;
        this.password = password;
      //  this.prieteni = new ArrayList<>();
    }

    public void login() {
        System.out.println(username + " s-a logat.");
    }

    public void logout() {
        System.out.println(username + " s-a delogat.");
    }

    // Metode pentru gestiunea prietenilor
//    public void addPrieten(User prieten) {
//        if (!this.prieteni.contains(prieten)) {
//            this.prieteni.add(prieten);
//        }
//    }
//
//    public void removePrieten(User prieten) {
//        this.prieteni.remove(prieten);
//    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
//
//    public List<User> getPrieteni() {
//        return prieteni;
//    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return username + " (ID: " + id + ")";
    }
}