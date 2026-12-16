package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;
import java.util.Date;

public class PostHolder implements Serializable {
    String uid;
    String imgUri, caption, postId,uploaderName;
    Date date;

    public PostHolder(String uid, String imgUri, String caption, String postId, String uploaderName, Date date) {
        this.uid = uid;
        this.imgUri = imgUri;
        this.caption = caption;
        this.postId = postId;
        this.uploaderName = uploaderName;
        this.date = date;
    }

    public PostHolder() {
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getImgUri() {
        return imgUri;
    }

    public void setImgUri(String imgUri) {
        this.imgUri = imgUri;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getUploaderName() {
        return uploaderName;
    }

    public void setUploaderName(String uploaderName) {
        this.uploaderName = uploaderName;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
