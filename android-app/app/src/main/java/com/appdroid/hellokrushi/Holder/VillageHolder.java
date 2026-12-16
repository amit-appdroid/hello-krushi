package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class VillageHolder implements Serializable {
    String ccode,village_name,docId;

    public VillageHolder(String ccode, String village_name, String docId) {
        this.ccode = ccode;
        this.village_name = village_name;
        this.docId = docId;
    }

    public VillageHolder(String ccode, String village_name) {
        this.ccode = ccode;
        this.village_name = village_name;
    }

    public VillageHolder() {
    }

    public String getCcode() {
        return ccode;
    }

    public void setCcode(String ccode) {
        this.ccode = ccode;
    }

    public String getVillage_name() {
        return village_name;
    }

    public void setVillage_name(String village_name) {
        this.village_name = village_name;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }
    @Override
    public String toString() {
        return village_name;  // Only show name in spinner
    }
}
