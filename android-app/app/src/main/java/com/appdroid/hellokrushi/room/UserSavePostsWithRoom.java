package com.appdroid.hellokrushi.room;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "user_save_posts")
public class UserSavePostsWithRoom implements Serializable {
    @Ignore
    public UserSavePostsWithRoom() {
    }

    @PrimaryKey(autoGenerate = true)
    private int roomPostId;

    @ColumnInfo(name = "postTitle")
    private String postTitle;

    @ColumnInfo(name = "image")
    private String image;


    @ColumnInfo(name = "userId")
    private String userId;

    @ColumnInfo(name = "docID")
    private String docID;

    @ColumnInfo(name = "vdisc")
    private String vdisc;


    public UserSavePostsWithRoom(int roomPostId, String postTitle, String image, String userId, String docID, String vdisc) {
        this.roomPostId = roomPostId;
        this.postTitle = postTitle;
        this.image = image;
        this.userId = userId;
        this.docID = docID;
        this.vdisc = vdisc;
    }

    public int getRoomPostId() {
        return roomPostId;
    }

    public void setRoomPostId(int roomPostId) {
        this.roomPostId = roomPostId;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public String getVdisc() {
        return vdisc;
    }

    public void setVdisc(String vdisc) {
        this.vdisc = vdisc;
    }
}
