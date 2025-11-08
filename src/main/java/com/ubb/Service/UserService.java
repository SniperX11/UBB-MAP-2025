package com.ubb.Service;

import com.ubb.Domain.*;
import com.ubb.Repository.FriendshipFileRepository;
import com.ubb.Repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class UserService {
    private final Repository<Long, User> userRepo;
    private final Repository<Long , Message> messageRepo;
    private final AtomicLong idCounter = new AtomicLong(0); // folosim atomic pentru a nu avea Race Condition
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;


    public UserService(Repository<Long, User> userRepo, Repository<Long, Message> messageRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.messageRepo = messageRepo;
        this.friendshipRepo = friendshipRepo;
        this.idCounter.set(findMaxID());
    }

    private long findMaxID() {
        long maxId = 0;
        for (User user : userRepo.findAll()) {
            if (user.getId() != null && user.getId() > maxId) {
                maxId = user.getId();
            }
        }
        return maxId;
    }

    private Long getNextId() {
        return idCounter.incrementAndGet();
    }
    public User addPersoana(String username, String email, String password, String nume, String prenume, LocalDate dataNasterii, String ocupatie, int nivelEmpatie) {
        User persoana = new Persoana(username, email, password, nume, prenume, dataNasterii, ocupatie, nivelEmpatie);
        Long id = getNextId();
        persoana.setId(id);
        return userRepo.save(persoana);
    }
    public User addDuck(String username, String email, String password, TipRata tip ,double viteza,double rezistenta) {
        User duck = new Duck(username, email, password, tip, viteza, rezistenta);
        Long id = getNextId();
        duck.setId(id);
        return userRepo.save(duck);
    }

    public User deleteUser(Long id) {
        List<Tuple<Long, Long>> friendshipsToDelete = new ArrayList<>();
        for (Friendship friendship : friendshipRepo.findAll()) {
            if (friendship.getUserId1().equals(id) || friendship.getUserId2().equals(id)) {
                friendshipsToDelete.add(friendship.getId());
            }
        }

        for (Tuple<Long, Long> friendshipId : friendshipsToDelete) {
            friendshipRepo.delete(friendshipId);
        }

        //Stergem si mesajele asociate utilizatorului
        List<Long> messagesToDelete = new ArrayList<>();
        for (Message message : messageRepo.findAll()) {
            if (message.getFromId().equals(id) || message.getToId().equals(id)) {
                messagesToDelete.add(message.getId());
            }
        }
        for (Long messageId : messagesToDelete) {
            messageRepo.delete(messageId);
        }
        return userRepo.delete(id);
    }

   public User findUserById(Long id) {
        return userRepo.findOne(id);
    }

    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }

}
