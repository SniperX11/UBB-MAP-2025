package com.ubb;

import com.ubb.Domain.*;
import com.ubb.Validators.*;
import com.ubb.Repository.DB_Repo.*;
import com.ubb.Repository.paging.PagingRepository;
import com.ubb.Repository.Repository;
import com.ubb.Service.FriendshipService;
import com.ubb.Service.UserService;
import com.ubb.UI.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class GuiMain extends Application {
    private UserService userService;
    private FriendshipService prietenieService;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        initServices();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main-view.fxml"));
        AnchorPane root = loader.load();

        MainController controller = loader.getController();
        controller.setServices(userService, prietenieService);

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle("Duck Social Network");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void initServices() {
        final String url = "jdbc:postgresql://localhost:5432/DuckSocialNetwork";
        final String dbUser = "postgres";
        Password password = new Password();
        final String dbPass = password.getPassword();

        // Repo
        PagingRepository<Long, User> userRepo = new UserDbRepository(url, dbUser, dbPass, new UserValidator());
        Repository<Tuple<Long, Long>, Friendship> prietenieRepo = new FriendshipDbRepository(url, dbUser, dbPass, new FriendshipValidator());
        Repository<Long, Message> messageRepo = new MessageDbRepository(url, dbUser, dbPass, new MessageValidator()); // ADD THIS

        // Initializam service-urile
        this.userService = new UserService(userRepo, messageRepo, prietenieRepo);
        this.prietenieService = new FriendshipService(userRepo, prietenieRepo);
    }
}