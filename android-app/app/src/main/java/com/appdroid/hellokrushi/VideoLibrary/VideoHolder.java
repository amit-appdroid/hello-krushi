package com.appdroid.hellokrushi.VideoLibrary;

import java.io.Serializable;
import java.util.Date;

public class VideoHolder implements Serializable {
    String  title,link,description,docID;
    Date date;

    public VideoHolder(String title, String link, String description, String docID, Date date) {
        this.title = title;
        this.link = link;
        this.description = description;
        this.docID = docID;
        this.date = date;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public VideoHolder() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
