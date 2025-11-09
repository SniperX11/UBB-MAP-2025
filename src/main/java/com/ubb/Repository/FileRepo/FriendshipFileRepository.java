package com.ubb.Repository.FileRepo;

import com.ubb.Domain.Friendship;
import com.ubb.Domain.Tuple;
import com.ubb.Validators.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class FriendshipFileRepository extends AbstractFileRepository<Tuple<Long,Long>, Friendship> {
    public FriendshipFileRepository( String fileName, Validator<Friendship> validator) {
        super(fileName, validator);
    }

    @Override
    public Friendship extractEntity(List<String> attributes) {
        Long userId1 = Long.parseLong(attributes.get(0));
        Long userId2 = Long.parseLong(attributes.get(1));
        LocalDateTime friendsFrom = LocalDateTime.parse(attributes.get(2));

        return new Friendship(userId1, userId2, friendsFrom);
    }

    @Override
    protected String createEntityAsString(Friendship entity) {
        return entity.getUserId1() + ";" + entity.getUserId2() + ";" + entity.getFriendsFrom();
    }
}
