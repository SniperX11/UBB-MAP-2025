package com.ubb.Domain;

import java.time.LocalDateTime;

public class Friendship extends Entity<Tuple<Long, Long>> {

    LocalDateTime friendsFrom;

    public Friendship(Long userId1, Long userId2) {
        if(userId1 < userId2) {
            this.setId(new Tuple<>(userId1, userId2));
        } else {
            this.setId(new Tuple<>(userId2, userId1));
        }
        this.friendsFrom = LocalDateTime.now();
    }
    public Friendship(Long userId1,Long userId2,LocalDateTime friendsFrom) {
        if(userId1 < userId2) {
            this.setId(new Tuple<>(userId1, userId2));
        } else {
            this.setId(new Tuple<>(userId2, userId1));
        }
        this.friendsFrom = friendsFrom;
    }
    public LocalDateTime getFriendsFrom() {
        return friendsFrom;
    }
    public Long getUserId1() {
        return this.getId().getE1();
    }
    public Long getUserId2() {
        return this.getId().getE2();
    }
    @Override
    public String toString() {
        return "Friendship{" +
                "userId1=" + getUserId1() +
                ", userId2=" + getUserId2() +
                ", friendsFrom=" + friendsFrom +
                '}';
    }
}
