package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class YojnaHolder implements Serializable {
     String intro, img, title, description, applyLink,docID;

    public YojnaHolder(String intro, String img, String title, String description, String applyLink) {
        this.intro = intro;
        this.img = img;
        this.title = title;
        this.description = description;
        this.applyLink = applyLink;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public YojnaHolder() {
    }

    public String getApplyLink() {
        return applyLink;
    }

    public void setApplyLink(String applyLink) {
        this.applyLink = applyLink;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
