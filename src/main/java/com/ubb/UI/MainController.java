package com.ubb.UI;

import com.ubb.Service.FriendshipService;
import com.ubb.Service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.Node; // Import necesar

import java.io.IOException;

public class MainController {

    @FXML private AnchorPane userTabContent;
    @FXML private AnchorPane friendshipTabContent;
    @FXML private AnchorPane statsTabContent;

    private UserService userService;
    private FriendshipService prietenieService;


    public void setServices(UserService userService, FriendshipService prietenieService) {
        this.userService = userService;
        this.prietenieService = prietenieService;

        loadUserTab();
        loadFriendshipTab();
        loadStatsTab();
    }

    private void loadUserTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/user-view.fxml"));

            Node view = loader.load();

            UserController ctrl = loader.getController();
            ctrl.setService(userService);

            setNode(userTabContent, view);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadFriendshipTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/friendship-view.fxml"));
            Node view = loader.load();
            FriendshipController ctrl = loader.getController();
            ctrl.setService(prietenieService, userService);
            setNode(friendshipTabContent, view);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadStatsTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/stats-view.fxml"));
            Node view = loader.load();
            StatsController ctrl = loader.getController();
            ctrl.setService(prietenieService);
            setNode(statsTabContent, view);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void setNode(AnchorPane parent, Node child) {
        parent.getChildren().setAll(child);
        AnchorPane.setTopAnchor(child, 0.0);
        AnchorPane.setBottomAnchor(child, 0.0);
        AnchorPane.setLeftAnchor(child, 0.0);
        AnchorPane.setRightAnchor(child, 0.0);
    }
}