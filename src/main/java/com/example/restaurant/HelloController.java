package com.example.restaurant;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HelloController implements Initializable {

    @FXML
    private StackPane     rootPane;
    @FXML
    private TextField     usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label         errorLabel;
    @FXML
    private Button        enterButton;
    @FXML
    private Button        exitButton;
    @FXML
    private Text          restaurantName;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {


        Glow titleGlow = new Glow(0.0);
        restaurantName.setEffect(titleGlow);
        Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO,        new KeyValue(titleGlow.levelProperty(), 0.0)),
                new KeyFrame(Duration.millis(900),  new KeyValue(titleGlow.levelProperty(), 0.7)),
                new KeyFrame(Duration.millis(1800), new KeyValue(titleGlow.levelProperty(), 0.0))
        );
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();


        rootPane.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(900), rootPane);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();


        usernameField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            DropShadow glow = new DropShadow();
            glow.setColor(Color.web("#c8902a"));
            glow.setRadius(8);
            usernameField.setEffect(newVal ? glow : null);
        });


        passwordField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            DropShadow glow = new DropShadow();
            glow.setColor(Color.web("#c8902a"));
            glow.setRadius(8);
            passwordField.setEffect(newVal ? glow : null);
        });

        enterButton.setOnMouseEntered(e ->
                enterButton.setStyle(
                        "-fx-background-color: #c8902a; -fx-text-fill: white;" +
                                "-fx-font-size: 14px; -fx-font-weight: bold;" +
                                "-fx-padding: 11 22; -fx-background-radius: 10; -fx-cursor: hand;"
                )
        );
        enterButton.setOnMouseExited(e ->
                enterButton.setStyle(
                        "-fx-background-color: #7a1f1f; -fx-text-fill: white;" +
                                "-fx-font-size: 14px; -fx-font-weight: bold;" +
                                "-fx-padding: 11 22; -fx-background-radius: 10; -fx-cursor: hand;"
                )
        );

        passwordField.setOnAction(e -> onEnterClicked());
    }

    @FXML
    private void onEnterClicked() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty()) {
            errorLabel.setText("Please enter your name.");
            shakeNode(usernameField);
            return;
        }
        if (password.isEmpty()) {
            errorLabel.setText("Please enter your password.");
            shakeNode(passwordField);
            return;
        }

        errorLabel.setText("");

        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), rootPane);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(ev -> openOrderScreen(username));
        fadeOut.play();
    }

    @FXML
    private void onExitClicked() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Application");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Thank you for visiting Tasty Bites Restaurant!");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK)
                ((Stage) rootPane.getScene().getWindow()).close();
        });
    }

    private void openOrderScreen(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("order-view.fxml"));
            Scene scene = new Scene(loader.load(), 920, 660);

            OrderController controller = loader.getController();
            controller.initData(username);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Tasty Bites — Order Screen");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void shakeNode(javafx.scene.Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }
}