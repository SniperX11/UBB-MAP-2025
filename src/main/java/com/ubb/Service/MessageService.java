package com.ubb.Service;

import com.ubb.Domain.Message;
import com.ubb.Domain.User;
import com.ubb.Repository.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;


public class MessageService {
    private final Repository<Long, Message> messageRepo;
    private final Repository<Long , User> userRepo;
    private final AtomicLong idCounter = new AtomicLong(0);

    public MessageService(Repository<Long, Message> messageRepo, Repository<Long, User> userRepo) {
        this.messageRepo = messageRepo;
        this.userRepo = userRepo;
        this.idCounter.set(StreamSupport.stream(messageRepo.findAll().spliterator(), false)
                .map(Message::getId)
                .max(Long::compare)
                .orElse(0L));
    }

    private Long getFromId(){
        return idCounter.incrementAndGet();
    }

    public Message sendMessage(Long fromId, Long toId, String content) {
        if (userRepo.findOne(fromId) == null || userRepo.findOne(toId) == null) {
            throw new IllegalArgumentException("One or both users do not exist.");
        }
        Message message = new Message(fromId, toId, content);
        Long id = getFromId();
        message.setId(id);
        return messageRepo.save(message);
    }

    public Message deleteMessage(Long id) {
        return messageRepo.delete(id);
    }

    public List<Message> getConversation(Long fromId, Long toId) {
        return StreamSupport.stream(messageRepo.findAll().spliterator(), false)
                .filter(m -> (m.getFromId().equals(fromId) && m.getToId().equals(toId)) ||
                             (m.getFromId().equals(toId) && m.getToId().equals(fromId)))
                .sorted(Comparator.comparing(Message::getTimestamp))
                .collect(Collectors.toList());
    }

    public void deleteAllMessagesForUser(Long userId) {
        List<Long> messagesToDelete = StreamSupport.stream(messageRepo.findAll().spliterator(), false)
                .filter(m -> m.getFromId().equals(userId) || m.getToId().equals(userId))
                .map(Message::getId)
                .collect(Collectors.toList());

        for (Long messageId : messagesToDelete) {
            messageRepo.delete(messageId);
        }
    }



}
