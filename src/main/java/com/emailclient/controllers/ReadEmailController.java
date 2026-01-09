package com.emailclient.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import jakarta.mail.*;
import jakarta.mail.internet.MimeBodyPart;

import java.io.File;

public class ReadEmailController {

    @FXML
    private Label fromLabel;

    @FXML
    private Label subjectLabel;

    @FXML
    private TextArea bodyArea;

    @FXML
    private ListView<MimeBodyPart> attachmentListView;

    // Called when inbox opens an email
    public void showEmail(Message message) {
        try {
            fromLabel.setText(message.getFrom()[0].toString());
            subjectLabel.setText(message.getSubject());

            bodyArea.clear();
            attachmentListView.getItems().clear();

            Object content = message.getContent();

            if (content instanceof Multipart) {
                Multipart multipart = (Multipart) content;

                for (int i = 0; i < multipart.getCount(); i++) {
                    BodyPart part = multipart.getBodyPart(i);

                    // MESSAGE BODY
                    if (part.isMimeType("text/plain") && part.getDisposition() == null) {
                        bodyArea.setText(part.getContent().toString());
                    }

                    // ATTACHMENT
                    if (Part.ATTACHMENT.equalsIgnoreCase(part.getDisposition())) {
                        attachmentListView.getItems().add((MimeBodyPart) part);
                    }
                }
            } else {
                bodyArea.setText(content.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Inbox already calls this method
    public void setMessage(Message message) {
        showEmail(message);
    }

    // Download attachment
    @FXML
    private void downloadAttachment() {
        try {
            MimeBodyPart part =
                    attachmentListView.getSelectionModel().getSelectedItem();

            if (part == null) return;

            FileChooser chooser = new FileChooser();
            chooser.setInitialFileName(part.getFileName());

            File file = chooser.showSaveDialog(null);

            if (file != null) {
                part.saveFile(file);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Show attachment name in list
    @FXML
    public void initialize() {
        attachmentListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(MimeBodyPart item, boolean empty) {
                super.updateItem(item, empty);
                try {
                    setText(empty || item == null ? null : item.getFileName());
                } catch (Exception e) {
                    setText(null);
                }
            }
        });
    }
}
