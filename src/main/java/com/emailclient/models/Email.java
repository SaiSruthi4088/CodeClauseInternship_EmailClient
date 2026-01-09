package com.emailclient.models;

public class Email {

    private String from;
    private String subject;
    private String body;

    public Email() {}

    public Email(String from, String subject, String body) {
        this.from = from;
        this.subject = subject;
        this.body = body;
    }

    @Override
    public String toString() {
        return from + " | " + subject;
    }

    public String getFrom() { return from; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }

    public void setFrom(String from) { this.from = from; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setBody(String body) { this.body = body; }
}
