package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class DistrictHolder implements Serializable {
    String docID,id,name;

    public DistrictHolder(String docID, String id, String name) {
        this.docID = docID;
        this.id = id;
        this.name = name;
    }

    public DistrictHolder(  String id, String name) {

        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return name;  // Only show name in spinner
    }


    public DistrictHolder() {
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
