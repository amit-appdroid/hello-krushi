package com.appdroid.hellokrushi.Holder;

public class CommentHolder {
    private String comment;
    private String published;
    private long time;

    public CommentHolder() {
    }

    public CommentHolder(String comment, String published, long time) {
        this.comment = comment;
        this.published = published;
        this.time = time;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getPublished() {
        return published;
    }

    public void setPublished(String published) {
        this.published = published;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}
