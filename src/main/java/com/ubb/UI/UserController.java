package com.ubb.UI;

import com.ubb.Domain.Duck;
import com.ubb.Domain.Persoana;
import com.ubb.Domain.User;
import com.ubb.Service.UserService;
import com.ubb.Repository.paging.Page;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class UserController {
    private UserService userService;
    private ObservableList<User> modelUsers = FXCollections.observableArrayList();

    // Paginare
    private int currentPage = 0;
    private int pageSize = 5;
    private int totalElements = 0;

    // UI
    @FXML private TableView<User> tableUsers;
    @FXML private TableColumn<User, Long> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colTip;

    @FXML private Button btnPrevious;
    @FXML private Button btnNext;
    @FXML private Label lblPage;
    @FXML private ComboBox<Integer> comboPageSize;

    public void setService(UserService userService) {
        this.userService = userService;
        initModel();
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTip.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            if (u instanceof Persoana) return new SimpleStringProperty("PERSOANA");
            if (u instanceof Duck) return new SimpleStringProperty("RATA (" + ((Duck)u).getTipRata() + ")");
            return new SimpleStringProperty("?");
        });

        tableUsers.setItems(modelUsers);

        comboPageSize.getItems().addAll(3, 5, 10, 20);
        comboPageSize.setValue(pageSize);
        comboPageSize.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                pageSize = newVal;
                currentPage = 0;
                initModel();
            }
        });
    }

    private void initModel() {
        Page<User> page = userService.getUsersOnPage(currentPage, pageSize);
        List<User> userList = new ArrayList<>();
        page.getElementsOnPage().forEach(userList::add);

        modelUsers.setAll(userList);
        totalElements = page.getTotalElementCount();

        updatePaginationControls();
    }

    private void updatePaginationControls() {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        if (totalPages == 0) totalPages = 1;

        lblPage.setText("Pagina " + (currentPage + 1) + " din " + totalPages);

        btnPrevious.setDisable(currentPage == 0);
        btnNext.setDisable((currentPage + 1) >= totalPages);
    }

    @FXML
    public void handlePreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            initModel();
        }
    }

    @FXML
    public void handleNextPage() {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        if (currentPage < totalPages - 1) {
            currentPage++;
            initModel();
        }
    }

    @FXML
    public void handleDeleteUser() {
        User selected = tableUsers.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                userService.deleteUser(selected.getId());
                initModel();
                new Alert(Alert.AlertType.INFORMATION, "Utilizator sters!").show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Eroare la stergere: " + e.getMessage()).show();
            }
        } else {
            new Alert(Alert.AlertType.WARNING, "Selecteaza un utilizator!").show();
        }
    }

    @FXML
    public void handleAddUser() {
        try {
            //  Incarcam FXML-ul pentru fereastra noua
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/user-add-view.fxml"));
            AnchorPane root = loader.load();

            //  Cream un nou Stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Adaugare Utilizator");
            dialogStage.initModality(Modality.WINDOW_MODAL); // Blocheaza fereastra din spate
            // dialogStage.initOwner(tableUsers.getScene().getWindow());

            Scene scene = new Scene(root);
            dialogStage.setScene(scene);

            // Setam controller-ul si ii dam Service-ul + Callback-ul de refresh
            UserAddController controller = loader.getController();
            controller.setService(userService, () -> {
                // Acest cod se executa cand UserAddController salveaza cu succes
                System.out.println("Callback primit: Refresh tabel");
                initModel();
            });

            //  Afisam fereastra
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Nu s-a putut deschide fereastra: " + e.getMessage()).show();
        }
    }
}