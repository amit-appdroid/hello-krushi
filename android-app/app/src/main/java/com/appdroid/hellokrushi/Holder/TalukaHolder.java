package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class TalukaHolder implements Serializable {
    int talukacode;
    String dtname,docID,value;

    public TalukaHolder(int talukacode, String dtname, String docID) {
        this.talukacode = talukacode;
        this.dtname = dtname;
        this.docID = docID;
    }

    public TalukaHolder(String value, String dtname) {
        this.value = value;
        this.dtname = dtname;
    }
    @Override
    public String toString() {
        return dtname;  // Only show name in spinner
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public TalukaHolder() {
    }

    public int getTalukacode() {
        return talukacode;
    }

    public void setTalukacode(int talukacode) {
        this.talukacode = talukacode;
    }

    public String getDtname() {
        return dtname;
    }

    public void setDtname(String dtname) {
        this.dtname = dtname;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }
}
