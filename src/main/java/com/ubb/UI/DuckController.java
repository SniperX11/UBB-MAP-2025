package com.ubb.UI;

import com.ubb.Domain.Duck;
import com.ubb.Domain.TipRata;
import com.ubb.Domain.User;
import com.ubb.Service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class DuckController {

    private UserService userService;
    private ObservableList<Duck> modelDucks = FXCollections.observableArrayList();

    // Elementele din FXML (trebuie sa aiba fx:id identic)
    @FXML
    private ComboBox<String> comboType;

    @FXML
    private TableView<Duck> tableDucks;

    @FXML
    private TableColumn<Duck, Long> colId;
    @FXML
    private TableColumn<Duck, String> colNume; // Username
    @FXML
    private TableColumn<Duck, String> colEmail;
    @FXML
    private TableColumn<Duck, TipRata> colTip;
    @FXML
    private TableColumn<Duck, Double> colViteza;
    @FXML
    private TableColumn<Duck, Double> colRezistenta;

    // Metoda de setare a service-ului (apelata din Main)
    public void setService(UserService service) {
        this.userService = service;
        loadData(); // Incarcam datele imediat ce avem service-ul
    }

    @FXML
    public void initialize() {
        // 1. Configurare Coloane Tabel
        // String-urile trebuie sa corespunda cu numele campurilor din clasa Duck/User
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNume.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTip.setCellValueFactory(new PropertyValueFactory<>("tipRata"));
        colViteza.setCellValueFactory(new PropertyValueFactory<>("viteza"));
        colRezistenta.setCellValueFactory(new PropertyValueFactory<>("rezistenta"));

        // 2. Configurare ComboBox
        comboType.getItems().add("TOATE");
        for (TipRata tip : TipRata.values()) {
            comboType.getItems().add(tip.toString());
        }

        // 3. Ascultator pentru schimbarea selectiei
        comboType.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            filterData(newVal);
        });

        comboType.getSelectionModel().select("TOATE");
    }

    private void loadData() {
        // Luam toti userii, filtram doar Ratele
        Iterable<User> users = userService.getAllUsers();
        List<Duck> ducks = StreamSupport.stream(users.spliterator(), false)
                .filter(u -> u instanceof Duck)
                .map(u -> (Duck) u)
                .collect(Collectors.toList());

        modelDucks.setAll(ducks);
        tableDucks.setItems(modelDucks);
    }

    private void filterData(String tipSelectat) {
        if (tipSelectat == null || tipSelectat.equals("TOATE")) {
            tableDucks.setItems(modelDucks);
        } else {
            // Filtram lista existenta fara sa facem query nou in DB
            List<Duck> filtered = modelDucks.stream()
                    .filter(d -> d.getTipRata().toString().equals(tipSelectat))
                    .collect(Collectors.toList());
            tableDucks.setItems(FXCollections.observableArrayList(filtered));
        }
    }
}