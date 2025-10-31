package com.ubb;

import com.ubb.Repository.FriendshipRepository;
import com.ubb.Repository.UserRepository;
import com.ubb.Repository.InMemoryFriendshipRepository;
import com.ubb.Repository.InMemoryUserRepository;
import com.ubb.Service.DuckSocialNetwork;
import com.ubb.Service.NetworkService;
import com.ubb.UI.ConsoleUI;

public class Main {

    public static void main(String[] args) {

        UserRepository userRepo = new InMemoryUserRepository();
        FriendshipRepository friendRepo = new InMemoryFriendshipRepository();

        NetworkService networkService = new DuckSocialNetwork(userRepo, friendRepo);

        ConsoleUI ui = new ConsoleUI(networkService);

        ui.run();
    }
}