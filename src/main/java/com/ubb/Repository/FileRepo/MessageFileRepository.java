package com.ubb.Repository.FileRepo;

import com.ubb.Domain.Message;
import com.ubb.Validators.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class MessageFileRepository extends AbstractFileRepository<Long, Message> {
    public MessageFileRepository(String filename, Validator<Message> validator) {
        super(filename, validator);
    }

    @Override
    protected Message extractEntity(List<String> atributes) {
        //Format: id;fromId;toId;content;timestamp
        Long id = Long.parseLong(atributes.get(0));
        Long fromId = Long.parseLong(atributes.get(1));
        Long toId = Long.parseLong(atributes.get(2));
        String content = atributes.get(3);
        LocalDateTime timestamp = LocalDateTime.parse(atributes.get(4));

        Message message = new Message(fromId, toId, content,timestamp);
        message.setId(id);
        return message;
    }

    @Override
    protected String createEntityAsString(Message entity) {
        //Format: id;fromId;toId;content;timestamp
        return entity.getId() + ";"
                + entity.getFromId() + ";"
                + entity.getToId() + ";"
                + entity.getContent() + ";"
                + entity.getTimestamp();
    }
}
