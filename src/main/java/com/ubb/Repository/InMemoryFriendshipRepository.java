package com.ubb.Repository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InMemoryFriendshipRepository implements FriendshipRepository {

    private final Map<Long, Set<Long>> friendships = new HashMap<>();

    @Override
    public void add(long userId1, long userId2) {

        Set<Long> friendsOfUser1 = friendships.get(userId1);

        if (friendsOfUser1 == null) {
            friendsOfUser1 = new HashSet<>();
            friendships.put(userId1, friendsOfUser1);
        }

        friendsOfUser1.add(userId2);

        Set<Long> friendsOfUser2 = friendships.get(userId2);

        if (friendsOfUser2 == null) {
            friendsOfUser2 = new HashSet<>();
            friendships.put(userId2, friendsOfUser2);
        }

        friendsOfUser2.add(userId1);
    }

    @Override
    public void remove(long userId1, long userId2) {
        Set<Long> friendsOfUser1 = friendships.get(userId1);

        if (friendsOfUser1 != null) {
            friendsOfUser1.remove(userId2);
        }

        Set<Long> friendsOfUser2 = friendships.get(userId2);

        if (friendsOfUser2 != null) {
            friendsOfUser2.remove(userId1);
        }
    }

    @Override
    public Set<Long> findFriendsByUserId(long userId) {
        return friendships.getOrDefault(userId, Set.of());
    }

    @Override
    public void removeAllForUser(long userId) {
        Set<Long> friendsOfUserToRemove = findFriendsByUserId(userId);

        for (long friendId : friendsOfUserToRemove) {
            Set<Long> listOfTheFriend = friendships.get(friendId);
            if (listOfTheFriend != null) {
                listOfTheFriend.remove(userId);
            }
        }
        friendships.remove(userId);
    }
}