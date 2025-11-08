package com.ubb.Domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class User extends Entity<Long> {

    private String username;
    private String email;
    private String password;
    private List<User> friends;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.friends = new ArrayList<>();
    }

    public void login() {
        System.out.println(username + " s-a logat.");
    }

    public void logout() {
        System.out.println(username + " s-a delogat.");
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public List<User> getPrieteni() {
        return friends;
    }
    public void addFriend(User user) {
       if(!friends.contains(user))
           friends.add(user);
    }

    public void removeFriend(User user) {
        friends.remove(user);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(username, user.username) &&
               Objects.equals(email, user.email);
    }
    @Override
    public int hashCode() {
        return Objects.hash(username, email);
    }
    @Override
    public String toString() {
        return " User{" +
                "id= " + getId() +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}