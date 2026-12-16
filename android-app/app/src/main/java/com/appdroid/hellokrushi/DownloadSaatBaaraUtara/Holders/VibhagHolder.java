package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import java.io.Serializable;

public class VibhagHolder implements Serializable {
    String name,no,docID,call,baseText;

    public VibhagHolder() {
    }

    public VibhagHolder(String name, String no, String docID, String call, String baseText) {
        this.name = name;
        this.no = no;
        this.docID = docID;
        this.call = call;
        this.baseText = baseText;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = no;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public String getCall() {
        return call;
    }

    public void setCall(String call) {
        this.call = call;
    }

    public String getBaseText() {
        return baseText;
    }

    public void setBaseText(String baseText) {
        this.baseText = baseText;
    }
}
