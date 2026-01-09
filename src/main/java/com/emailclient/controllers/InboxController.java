package com.emailclient.controllers;

import com.emailclient.services.EmailService;
import jakarta.mail.Message;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;

public class InboxController {

    @FXML
    private ListView<String> inboxListView;

    private EmailService emailService;
    private Message[] currentMessages;

    // Call this after login to inject the EmailService
    public void setEmailService(EmailService service) {
        this.emailService = service;
        loadInbox(); // Load inbox automatically
    }

    @FXML
    public void loadInbox() {
        try {
            currentMessages = emailService.getInboxMessages();
            List<String> subjects = Arrays.stream(currentMessages)
                    .map(msg -> {
                        try { return msg.getSubject(); }
                        catch (Exception e) { return "Error reading subject"; }
                    }).toList();

            ObservableList<String> items = FXCollections.observableArrayList(subjects);
            inboxListView.setItems(items);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void loadSent() {
        try {
            currentMessages = emailService.getSentMessages();
            List<String> subjects = Arrays.stream(currentMessages)
                    .map(msg -> {
                        try { return msg.getSubject(); }
                        catch (Exception e) { return "Error reading subject"; }
                    }).toList();

            ObservableList<String> items = FXCollections.observableArrayList(subjects);
            inboxListView.setItems(items);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void handleCompose() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/compose.fxml"));
            Parent root = loader.load();

            ComposeController controller = loader.getController();
            controller.setEmailService(emailService); // pass the logged-in service

            Stage stage = new Stage();
            stage.setTitle("Compose Email");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void handleEmailDoubleClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            int index = inboxListView.getSelectionModel().getSelectedIndex();
            if (index >= 0 && currentMessages != null && index < currentMessages.length) {
                openEmailPopup(currentMessages[index]);
            }
        }
    }

    private void openEmailPopup(Message message) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/read_email.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Read Email");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(loader.load()));

            ReadEmailController controller = loader.getController();
            controller.setMessage(message);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
