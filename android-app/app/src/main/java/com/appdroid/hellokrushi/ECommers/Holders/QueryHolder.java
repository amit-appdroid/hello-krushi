package com.appdroid.hellokrushi.ECommers.Holders;

import java.util.Date;

public class QueryHolder {
    String  email,fullname,message,subject,docID;
    Date date;

    public QueryHolder() {
    }

    public QueryHolder(String email, String fullname, String message, String subject, String docID, Date date) {
        this.email = email;
        this.fullname = fullname;
        this.message = message;
        this.subject = subject;
        this.docID = docID;
        this.date = date;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
