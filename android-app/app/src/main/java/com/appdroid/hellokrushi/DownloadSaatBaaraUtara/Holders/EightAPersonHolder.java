package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import java.io.Serializable;

public class EightAPersonHolder implements Serializable {
    String khata_no,full_name,cookie;

    public EightAPersonHolder(String khata_no, String full_name, String cookie) {
        this.khata_no = khata_no;
        this.full_name = full_name;
        this.cookie = cookie;
    }

    public EightAPersonHolder() {
    }

    public String getKhata_no() {
        return khata_no;
    }

    public void setKhata_no(String khata_no) {
        this.khata_no = khata_no;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getCookie() {
        return cookie;
    }

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }
}
