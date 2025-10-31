package com.ubb.Repository;
import com.ubb.Domain.User;

import java.util.Collection;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    Optional<User> findById(long id);
    Collection<User> findAll();
    void deleteById(long id);
}