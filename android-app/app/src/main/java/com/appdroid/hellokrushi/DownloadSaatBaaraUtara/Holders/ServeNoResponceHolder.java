package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import java.io.Serializable;

public class ServeNoResponceHolder implements Serializable {
    String sno,snov,cookies;

    public ServeNoResponceHolder(String sno, String snov, String cookies) {
        this.sno = sno;
        this.snov = snov;
        this.cookies = cookies;
    }

    public ServeNoResponceHolder() {
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getSnov() {
        return snov;
    }

    public void setSnov(String snov) {
        this.snov = snov;
    }

    public String getCookies() {
        return cookies;
    }

    public void setCookies(String cookies) {
        this.cookies = cookies;
    }
}
