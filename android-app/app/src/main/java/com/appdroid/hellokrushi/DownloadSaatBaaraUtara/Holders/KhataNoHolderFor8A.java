package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import java.io.Serializable;

public class KhataNoHolderFor8A implements Serializable {
    String khata_no,cookies;

    public KhataNoHolderFor8A(String khata_no, String cookies) {
        this.khata_no = khata_no;
        this.cookies = cookies;
    }

    public KhataNoHolderFor8A() {
    }

    public String getKhata_no() {
        return khata_no;
    }

    public void setKhata_no(String khata_no) {
        this.khata_no = khata_no;
    }

    public String getCookies() {
        return cookies;
    }

    public void setCookies(String cookies) {
        this.cookies = cookies;
    }
}
