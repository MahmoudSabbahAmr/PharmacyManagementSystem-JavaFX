package com.example.pharmacy.ui;

import com.example.pharmacy.dao.UserRepositoryDB;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginApp extends Application {

    @Override
    public void start(Stage stage) {

        Label title = new Label("Pharmacy Login");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginBtn = new Button("Login");

        loginBtn.setOnAction(e -> {

            String user = usernameField.getText();
            String pass = passwordField.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                showAlert("Error", "Please enter username and password");
                return;
            }

            boolean success = UserRepositoryDB.login(user, pass);

            if (success) {
                try {
                    new MainApp().start(new Stage());
                    stage.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                showAlert("Login Failed", "Invalid username or password");
            }
        });

        VBox root = new VBox(10, title, usernameField, passwordField, loginBtn);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-alignment: center;");

        Scene scene = new Scene(root, 300, 250);
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
    }
    //Alert
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
