package com.emailclient.controllers;

import com.emailclient.services.EmailService;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.Message;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.File;

public class ComposeController {

    @FXML
    private TextField toField;

    @FXML
    private TextField subjectField;

    @FXML
    private TextArea bodyArea;

    @FXML
    private Label attachmentLabel;

    private File selectedAttachment;
    private EmailService emailService;

    public void setEmailService(EmailService service) {
        this.emailService = service;
    }

    @FXML
    public void handleAttachFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Attachment");
        selectedAttachment = fileChooser.showOpenDialog(null);

        if (selectedAttachment != null) {
            attachmentLabel.setText(selectedAttachment.getName());
        } else {
            attachmentLabel.setText("No file selected");
        }
    }

    @FXML
    public void handleSend() {
        String to = toField.getText();
        String subject = subjectField.getText();
        String body = bodyArea.getText();

        if (to.isEmpty() || subject.isEmpty() || body.isEmpty()) {
            showAlert("All fields are required.");
            return;
        }

        try {
            if (selectedAttachment != null) {
                sendEmailWithAttachment(to, subject, body, selectedAttachment);
            } else {
                emailService.sendEmail(to, subject, body);
            }
            showAlert("Email sent successfully!");
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to send email: " + e.getMessage());
        }
    }

    private void sendEmailWithAttachment(String to, String subject, String body, File file) throws Exception {
        MimeMessage message = new MimeMessage(emailService.getSession());
        message.setFrom(new InternetAddress(emailService.getEmail()));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);

        // Body text
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body);

        // Attachment
        MimeBodyPart attachmentPart = new MimeBodyPart();
        DataSource source = new FileDataSource(file);
        attachmentPart.setDataHandler(new DataHandler(source));
        attachmentPart.setFileName(file.getName());

        // Combine
        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(attachmentPart);

        message.setContent(multipart);

        // Send using Transport with login
        Transport transport = emailService.getSession().getTransport("smtp");
        transport.connect("smtp.gmail.com", emailService.getEmail(), emailService.getPassword());
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Compose Email");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        toField.clear();
        subjectField.clear();
        bodyArea.clear();
        attachmentLabel.setText("No file selected");
        selectedAttachment = null;
    }
}
