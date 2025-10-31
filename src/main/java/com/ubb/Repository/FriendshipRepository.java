package com.ubb.Repository;

import java.util.Set;

public interface FriendshipRepository {
    void add(long userId1, long userId2);
    void remove(long userId1, long userId2);
    Set<Long> findFriendsByUserId(long userId);
    void removeAllForUser(long userId);
}