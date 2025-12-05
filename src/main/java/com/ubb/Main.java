package com.ubb;

import com.ubb.Domain.*;
import com.ubb.Factory.EventFactory;
import com.ubb.Repository.DB_Repo.*;
import com.ubb.Repository.FileRepo.*;
import com.ubb.Repository.Repository;
import com.ubb.Repository.paging.PagingRepository;
import com.ubb.Service.*;
import com.ubb.UI.ConsoleUI;
import com.ubb.Validators.*;

public class Main {

    public static void main(String[] args) {
        // Validatori
        UserValidator userValidator = new UserValidator();
        FriendshipValidator friendshipValidator = new FriendshipValidator();
        CardValidator cardValidator = new CardValidator();
        EventValidator eventValidator = new EventValidator();
        MessageValidator messageValidator = new MessageValidator();

        //Numele fisierelor de date
//        String usersFile = "data/users.csv";
//        String cardsFile = "data/cards.csv";
//        String eventsFile = "data/events.csv";
//        String friendshipsFile = "data/friendships.csv";
//        String messagesFile = "data/messages.csv";

        //Initializare repo
//        UserFileRepository userRepo = new UserFileRepository(usersFile, userValidator);
//        FriendshipFileRepository friendshipRepo = new FriendshipFileRepository(friendshipsFile, friendshipValidator);
//        CardFileRepository cardRepo = new CardFileRepository(cardValidator, cardsFile);
//        EventFileRepositoru eventRepo = new EventFileRepositoru(eventValidator, eventsFile);
//        MessageFileRepository messageRepo = new MessageFileRepository(messagesFile, messageValidator);

        Password Password = new Password();
        final String url = "jdbc:postgresql://localhost:5432/DuckSocialNetwork";
        final String dbUser = "postgres";
        final String dbPass = Password.getPassword();

        PagingRepository<Long,User> userRepo = new UserDbRepository(url,dbUser,dbPass,userValidator);
        Repository<Tuple<Long,Long>, Friendship> friendshipRepo = new FriendshipDbRepository(url,dbUser,dbPass,friendshipValidator);
        Repository<Long, Message> messageRepo = new MessageDbRepository(url,dbUser,dbPass,messageValidator);
        Repository<Long, Event> eventRepo = new EventDbRepository(url,dbUser,dbPass,eventValidator);
        Repository<Long,Card> cardRepo = new CardDbRepository(url,dbUser,dbPass,cardValidator);


        //Initializare Factory
        EventFactory eventFactory = EventFactory.getInstance();


        //Initializare Service
        UserService userService = new UserService(userRepo,messageRepo,friendshipRepo);
        FriendshipService friendshipService = new FriendshipService(userRepo,friendshipRepo);
        CardService cardService = new CardService(cardRepo,userRepo);
        MessageService messageService = new MessageService(messageRepo,userRepo);
        EventService eventService = new EventService(eventRepo,userRepo,eventFactory);

        // Initializare UI
        ConsoleUI consoleUI = new ConsoleUI(userService,friendshipService,cardService,messageService,eventService);
        consoleUI.run();

        System.out.println("Stop");

    }
}