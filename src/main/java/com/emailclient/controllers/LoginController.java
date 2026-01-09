package com.emailclient.controllers;

import com.emailclient.services.EmailService;
import jakarta.mail.Message;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    public void handleLogin() {
        try {
            String email = emailField.getText();
            String appPassword = passwordField.getText(); // Use App Password
            EmailService emailService = new EmailService(email, appPassword);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/inbox.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle("Inbox - " + email);

            InboxController inboxController = loader.getController();
            inboxController.setEmailService(emailService);
            inboxController.loadInbox(); // load messages

            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Login failed. Check credentials or use App Password.");
        }
    }
}
