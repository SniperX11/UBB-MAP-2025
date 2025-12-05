package com.ubb.UI;

import com.ubb.Domain.TipRata;
import com.ubb.Service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class UserAddController {

    private UserService userService;
    private Runnable onSaveCallback; // Functie de apelat dupa salvare reusita

    // Elemente UI Comune
    @FXML private ComboBox<String> comboUserType;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;

    // Containere specifice
    @FXML private VBox containerPersoana;
    @FXML private VBox containerDuck;

    // Elemente Persoana
    @FXML private TextField txtNume;
    @FXML private TextField txtPrenume;
    @FXML private DatePicker dateNastere;
    @FXML private TextField txtOcupatie;
    @FXML private Slider sliderEmpatie;

    // Elemente Duck
    @FXML private ComboBox<TipRata> comboDuckType;
    @FXML private TextField txtViteza;
    @FXML private TextField txtRezistenta;

    public void setService(UserService userService, Runnable onSaveCallback) {
        this.userService = userService;
        this.onSaveCallback = onSaveCallback;
    }

    @FXML
    public void initialize() {
        // Initializare ComboBox Tip Utilizator
        comboUserType.getItems().addAll("PERSOANA", "DUCK");

        // Listener pentru schimbarea vizibilitatii in functie de tip
        comboUserType.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateVisibility(newVal);
        });

        // Initializare ComboBox Tip Rata
        comboDuckType.getItems().setAll(TipRata.values());

        // Setam default
        comboUserType.getSelectionModel().select("PERSOANA");
    }

    private void updateVisibility(String userType) {
        if ("PERSOANA".equals(userType)) {
            containerPersoana.setVisible(true);
            containerPersoana.setManaged(true);
            containerDuck.setVisible(false);
            containerDuck.setManaged(false);
        } else {
            containerPersoana.setVisible(false);
            containerPersoana.setManaged(false);
            containerDuck.setVisible(true);
            containerDuck.setManaged(true);
        }
    }

    @FXML
    private void handleSave() {
        String type = comboUserType.getValue();
        String username = txtUsername.getText();
        String email = txtEmail.getText();
        String password = txtPassword.getText();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Eroare", "Username, Email si Parola sunt obligatorii!");
            return;
        }

        try {
            if ("PERSOANA".equals(type)) {
                savePersoana(username, email, password);
            } else {
                saveDuck(username, email, password);
            }

            showAlert("Succes", "Utilizator adaugat cu succes!");

            // Apelam callback-ul pentru a face refresh in tabelul principal
            if (onSaveCallback != null) onSaveCallback.run();

            // Inchidem fereastra
            closeWindow();

        } catch (Exception e) {
            showAlert("Eroare la salvare", e.getMessage());
        }
    }

    private void savePersoana(String u, String e, String p) {
        String nume = txtNume.getText();
        String prenume = txtPrenume.getText();
        LocalDate data = dateNastere.getValue();
        String ocupatie = txtOcupatie.getText();
        int empatie = (int) sliderEmpatie.getValue();

        if (nume.isEmpty() || prenume.isEmpty()) {
            throw new RuntimeException("Numele si Prenumele sunt obligatorii pentru o persoana");
        }

        userService.addPersoana(u, e, p, nume, prenume, data, ocupatie, empatie);
    }

    private void saveDuck(String u, String e, String p) {
        TipRata tip = comboDuckType.getValue();
        String vitezaStr = txtViteza.getText();
        String rezistentaStr = txtRezistenta.getText();

        if (tip == null || vitezaStr.isEmpty() || rezistentaStr.isEmpty()) {
            throw new RuntimeException("Toate campurile pentru Rata sunt obligatorii");
        }

        double viteza = Double.parseDouble(vitezaStr);
        double rezistenta = Double.parseDouble(rezistentaStr);

        userService.addDuck(u, e, p, tip, viteza, rezistenta);
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtUsername.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert.AlertType type = title.equals("Succes") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR;
        new Alert(type, message).show();
    }
}