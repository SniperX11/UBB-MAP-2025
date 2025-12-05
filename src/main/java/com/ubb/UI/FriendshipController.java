package com.ubb.UI;

import com.ubb.Domain.Friendship;
import com.ubb.Domain.User;
import com.ubb.Service.FriendshipService;
import com.ubb.Service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FriendshipController {
    private FriendshipService prietenieService;
    private UserService userService;
    private ObservableList<Friendship> modelPrietenii = FXCollections.observableArrayList();

    @FXML private TableView<Friendship> tableFriendships;
    @FXML private TableColumn<Friendship, String> colId1;
    @FXML private TableColumn<Friendship, String> colId2;
    @FXML private TableColumn<Friendship, String> colDate;

    @FXML private TextField txtId1;
    @FXML private TextField txtId2;

    public void setService(FriendshipService prietenieService, UserService userService) {
        this.prietenieService = prietenieService;
        this.userService = userService;
        initModel();
    }

    @FXML
    public void initialize() {

        colId1.setCellValueFactory(cellData -> {
            Long userId = cellData.getValue().getUserId1();
            User user = userService != null ? userService.findUserById(userId) : null;
            return new SimpleStringProperty(user != null ? user.getUsername() : "ID: " + userId);
        });

        colId2.setCellValueFactory(cellData -> {
            Long userId = cellData.getValue().getUserId2();
            User user = userService != null ? userService.findUserById(userId) : null;
            return new SimpleStringProperty(user != null ? user.getUsername() : "ID: " + userId);
        });

        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFriendsFrom().toString())
        );

        tableFriendships.setItems(modelPrietenii);
    }

    private void initModel() {
        // Incarcam toate prieteniile
        Iterable<Friendship> list = prietenieService.getAllFriendships();
        modelPrietenii.clear();
        list.forEach(modelPrietenii::add);
    }

    @FXML
    public void handleAddFriendship() {
        try {
            String username1 = txtId1.getText().trim();
            String username2 = txtId2.getText().trim();

            if (username1.isEmpty() || username2.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Introduceti ambele username-uri!").show();
                return;
            }

            // Cautam userii dupa username
            User user1 = findUserByUsername(username1);
            User user2 = findUserByUsername(username2);

            if (user1 == null) {
                new Alert(Alert.AlertType.ERROR, "Username-ul '" + username1 + "' nu exista!").show();
                return;
            }

            if (user2 == null) {
                new Alert(Alert.AlertType.ERROR, "Username-ul '" + username2 + "' nu exista!").show();
                return;
            }

            prietenieService.addFriendship(user1.getId(), user2.getId());
            initModel(); // Refresh tabel

            txtId1.clear();
            txtId2.clear();
            new Alert(Alert.AlertType.INFORMATION, "Prietenie creata intre " + username1 + " si " + username2).show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    private User findUserByUsername(String username) {
        for (User user : userService.getAllUsers()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    @FXML
    public void handleDeleteFriendship() {
        Friendship selected = tableFriendships.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                prietenieService.removeFriendship(selected.getUserId1(), selected.getUserId2());
                initModel();
                new Alert(Alert.AlertType.INFORMATION, "Prietenie stearsa!").show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            }
        } else {
            new Alert(Alert.AlertType.WARNING, "Selecteaza o prietenie din tabel!").show();
        }
    }
}