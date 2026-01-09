package com.emailclient.services;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;

import java.io.File;
import java.util.Properties;

public class EmailService {

    private String email;
    private String password;
    private Store store;
    private Folder inboxFolder;
    private Folder sentFolder;
    private Session session;

    public EmailService(String email, String password) throws Exception {
        this.email = email;
        this.password = password;

        // Setup properties for IMAP and SMTP
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        session = Session.getInstance(props);

        // Connect to IMAP
        store = session.getStore("imaps");
        store.connect("imap.gmail.com", email, password);

        inboxFolder = store.getFolder("INBOX");
        inboxFolder.open(Folder.READ_ONLY);

        sentFolder = store.getFolder("[Gmail]/Sent Mail");
        sentFolder.open(Folder.READ_ONLY);
    }

    /** Get last 50 inbox messages */
    public Message[] getInboxMessages() throws Exception {
        Message[] messages = inboxFolder.getMessages();
        int start = Math.max(0, messages.length - 50);
        Message[] last50 = new Message[messages.length - start];
        System.arraycopy(messages, start, last50, 0, messages.length - start);
        return last50;
    }

    /** Get last 50 sent messages */
    public Message[] getSentMessages() throws Exception {
        Message[] messages = sentFolder.getMessages();
        int start = Math.max(0, messages.length - 50);
        Message[] last50 = new Message[messages.length - start];
        System.arraycopy(messages, start, last50, 0, messages.length - start);
        return last50;
    }

    /** Send a simple email (Step 4) */
    public void sendEmail(String to, String subject, String body) throws Exception {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(email));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(body);

        Transport transport = session.getTransport("smtp");
        transport.connect("smtp.gmail.com", email, password);
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }

    /** Send email with attachment (Step 5) */
    public void sendEmailWithAttachment(String to, String subject, String body, File file) throws Exception {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(email));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);

        // Text part
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body);

        // Attachment part
        MimeBodyPart attachmentPart = new MimeBodyPart();
        DataSource source = new FileDataSource(file);
        attachmentPart.setDataHandler(new DataHandler(source));
        attachmentPart.setFileName(file.getName());

        // Combine parts
        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(attachmentPart);

        message.setContent(multipart);

        Transport transport = session.getTransport("smtp");
        transport.connect("smtp.gmail.com", email, password);
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }

    /** Getters needed for ComposeController */
    public Session getSession() {
        return this.session;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPassword() {
        return this.password;
    }

    /** Close folders and store */
    public void close() throws Exception {
        if (inboxFolder != null && inboxFolder.isOpen()) inboxFolder.close(false);
        if (sentFolder != null && sentFolder.isOpen()) sentFolder.close(false);
        if (store != null) store.close();
    }
}
