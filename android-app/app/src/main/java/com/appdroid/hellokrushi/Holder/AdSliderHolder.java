package com.appdroid.hellokrushi.Holder;

import java.util.Date;

public class AdSliderHolder {
    String link,title,image;
    Date date;

    public AdSliderHolder(String link, String title, String image, Date date) {
        this.link = link;
        this.title = title;
        this.image = image;
        this.date = date;
    }

    public AdSliderHolder() {
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
