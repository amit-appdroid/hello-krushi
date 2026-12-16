package com.appdroid.hellokrushi.Holder;

import java.util.Date;

public class NotificationHolder {
    String  postHolderUserId,postId,massage,commenterUserId;
    Date date;

    public NotificationHolder(String postHolderUserId, String postId, String massage, String commenterUserId, Date date) {
        this.postHolderUserId = postHolderUserId;
        this.postId = postId;
        this.massage = massage;
        this.commenterUserId = commenterUserId;
        this.date = date;
    }

    public NotificationHolder() {
    }

    public String getPostHolderUserId() {
        return postHolderUserId;
    }

    public void setPostHolderUserId(String postHolderUserId) {
        this.postHolderUserId = postHolderUserId;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getMassage() {
        return massage;
    }

    public void setMassage(String massage) {
        this.massage = massage;
    }

    public String getCommenterUserId() {
        return commenterUserId;
    }

    public void setCommenterUserId(String commenterUserId) {
        this.commenterUserId = commenterUserId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
