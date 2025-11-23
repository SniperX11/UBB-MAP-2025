package com.ubb;
import com.ubb.Domain.*;
import com.ubb.UI.DuckController;
import com.ubb.Validators.*;
import com.ubb.Repository.DB_Repo.*;
import com.ubb.Repository.Repository;
import com.ubb.Service.UserService;
import javafx.application.Application;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class GuiMain extends Application {

    private UserService userService;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        // 1. Initializam serviciile (Exact ca in consola, dar fara ConsoleUI)
        initServices();

        // 2. Incarcam fisierul FXML
        // Atentie: Calea trebuie sa fie relativa la folderul 'resources'
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/views/duck-view.fxml"));
        BorderPane root = fxmlLoader.load();

        // 3. Obtinem controller-ul si ii setam Service-ul
        DuckController controller = fxmlLoader.getController();
        controller.setService(userService);

        // 4. Setam scena
        Scene scene = new Scene(root, 600, 400);
        primaryStage.setTitle("Duck Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void initServices() {
        Password Password = new Password();
        final String url = "jdbc:postgresql://localhost:5432/DuckSocialNetwork";
        final String dbUser = "postgres";
        final String dbPass = Password.getPassword();

        // Validatori
        Validator<User> userValidator = new UserValidator();
        // ... alti validatori daca e nevoie (pentru User e suficient aici)

        // Repository
        Repository<Long, User> userRepo = new UserDbRepository(url, dbUser, dbPass, userValidator);

        // Service (doar UserService ne trebuie pentru Rata)
        // Aici poti pasa null la celelalte repo-uri daca UserService nu le foloseste strict pentru GetAllUsers
        // Sau initializeaza-le si pe ele daca UserService crapa fara ele.
        this.userService = new UserService(userRepo, null, null);
    }
}