package com.ubb.Service;

import com.ubb.Domain.User;

import java.util.Collection;
import java.util.Set;

public interface NetworkService {
    void addUser(User user);
    void removeUser(long userId);
    void addFriendship(long userId1, long userId2);
    void removeFriendship(long userId1, long userId2);
    Collection<User> getAllUsers();
    int getNumarComunitati();
    void afiseazaCeaMaiSociabilaComunitate();
}