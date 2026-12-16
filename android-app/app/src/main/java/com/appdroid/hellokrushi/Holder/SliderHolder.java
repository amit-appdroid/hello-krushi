package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;
import java.util.Date;

public class SliderHolder implements Serializable {

    String image,link,flag;
    Date date;
    public SliderHolder() {
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
