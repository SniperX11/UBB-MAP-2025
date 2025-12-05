package com.ubb.UI;

import com.ubb.Domain.User;
import com.ubb.Service.FriendshipService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

public class StatsController {
    private FriendshipService prietenieService;

    @FXML private Label lblNrComunitati;
    @FXML private ListView<String> listMostSociable;

    public void setService(FriendshipService prietenieService) {
        this.prietenieService = prietenieService;
    }

    @FXML
    public void handleCalculateStats() {
        if (prietenieService == null) return;

        //  Numar Comunitati
        int nr = prietenieService.getNumberOfCommunities();
        lblNrComunitati.setText(String.valueOf(nr));

        //  Cea mai sociabila comunitate
        List<User> sociabila = prietenieService.getMostSociableCommunity();
        ObservableList<String> items = FXCollections.observableArrayList();

        if (sociabila != null && !sociabila.isEmpty()) {
            for (User u : sociabila) {
                items.add(u.getUsername() + " (ID: " + u.getId() + ")");
            }
        } else {
            items.add("Nu exista comunitati.");
        }

        listMostSociable.setItems(items);
    }
}