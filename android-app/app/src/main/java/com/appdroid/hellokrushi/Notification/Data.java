package com.appdroid.hellokrushi.Notification;

public class Data {
    private  String to,body,title,bigImage,senderProfile,postId;
    private Integer icon;


    public Data() {
    }



    public Data(String to, String body, String title, String bigImage, String senderProfile, String postId, Integer icon) {
        this.to = to;
        this.body = body;
        this.title = title;
        this.bigImage = bigImage;
        this.senderProfile = senderProfile;
        this.postId = postId;
        this.icon = icon;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBigImage() {
        return bigImage;
    }

    public void setBigImage(String bigImage) {
        this.bigImage = bigImage;
    }

    public String getSenderProfile() {
        return senderProfile;
    }

    public void setSenderProfile(String senderProfile) {
        this.senderProfile = senderProfile;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public Integer getIcon() {
        return icon;
    }

    public void setIcon(Integer icon) {
        this.icon = icon;
    }
}
