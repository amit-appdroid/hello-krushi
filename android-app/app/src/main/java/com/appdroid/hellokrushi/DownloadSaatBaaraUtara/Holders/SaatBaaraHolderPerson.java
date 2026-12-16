package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import java.io.Serializable;

public class SaatBaaraHolderPerson implements Serializable {

    String fullname,khata_no,surveypins,docID,websiteCookie;

    public SaatBaaraHolderPerson(String fullname, String khata_no, String surveypins, String docID, String websiteCookie) {
        this.fullname = fullname;
        this.khata_no = khata_no;
        this.surveypins = surveypins;
        this.docID = docID;
        this.websiteCookie = websiteCookie;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getKhata_no() {
        return khata_no;
    }

    public void setKhata_no(String khata_no) {
        this.khata_no = khata_no;
    }

    public String getSurveypins() {
        return surveypins;
    }

    public void setSurveypins(String surveypins) {
        this.surveypins = surveypins;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public String getWebsiteCookie() {
        return websiteCookie;
    }

    public void setWebsiteCookie(String websiteCookie) {
        this.websiteCookie = websiteCookie;
    }

    public SaatBaaraHolderPerson() {
    }
}
