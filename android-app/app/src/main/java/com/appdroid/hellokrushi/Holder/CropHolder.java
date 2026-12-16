package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;
import java.util.Date;

public class CropHolder implements Serializable {
    String cropName, cropImage, aantarPik, annadravya, beejPrakriya, havaman, jaati, jalSandharan, jamin, jaminichiTayari;
    String khatFavarani, khatVyavasthan, paniVyavasthapan, perniAntar, perniVel, tanNiyantran, vechni, docId;
    Date date;

    public CropHolder() {
    }

    public CropHolder(String cropName, String cropImage, String aantarPik, String annadravya, String beejPrakriya, String havaman,
                      String jaati, String jalSandharan, String jamin, String jaminichiTayari, String khatFavarani,
                      String khatVyavasthan, String paniVyavasthapan, String perniAntar, String perniVel, String tanNiyantran,
                      String vechni, String docId, Date date) {
        this.cropName = cropName;
        this.cropImage = cropImage;
        this.aantarPik = aantarPik;
        this.annadravya = annadravya;
        this.beejPrakriya = beejPrakriya;
        this.havaman = havaman;
        this.jaati = jaati;
        this.jalSandharan = jalSandharan;
        this.jamin = jamin;
        this.jaminichiTayari = jaminichiTayari;
        this.khatFavarani = khatFavarani;
        this.khatVyavasthan = khatVyavasthan;
        this.paniVyavasthapan = paniVyavasthapan;
        this.perniAntar = perniAntar;
        this.perniVel = perniVel;
        this.tanNiyantran = tanNiyantran;
        this.vechni = vechni;
        this.docId = docId;
        this.date = date;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getCropImage() {
        return cropImage;
    }

    public void setCropImage(String cropImage) {
        this.cropImage = cropImage;
    }

    public String getAantarPik() {
        return aantarPik;
    }

    public void setAantarPik(String aantarPik) {
        this.aantarPik = aantarPik;
    }

    public String getAnnadravya() {
        return annadravya;
    }

    public void setAnnadravya(String annadravya) {
        this.annadravya = annadravya;
    }

    public String getBeejPrakriya() {
        return beejPrakriya;
    }

    public void setBeejPrakriya(String beejPrakriya) {
        this.beejPrakriya = beejPrakriya;
    }

    public String getHavaman() {
        return havaman;
    }

    public void setHavaman(String havaman) {
        this.havaman = havaman;
    }

    public String getJaati() {
        return jaati;
    }

    public void setJaati(String jaati) {
        this.jaati = jaati;
    }

    public String getJalSandharan() {
        return jalSandharan;
    }

    public void setJalSandharan(String jalSandharan) {
        this.jalSandharan = jalSandharan;
    }

    public String getJamin() {
        return jamin;
    }

    public void setJamin(String jamin) {
        this.jamin = jamin;
    }

    public String getJaminichiTayari() {
        return jaminichiTayari;
    }

    public void setJaminichiTayari(String jaminichiTayari) {
        this.jaminichiTayari = jaminichiTayari;
    }

    public String getKhatFavarani() {
        return khatFavarani;
    }

    public void setKhatFavarani(String khatFavarani) {
        this.khatFavarani = khatFavarani;
    }

    public String getKhatVyavasthan() {
        return khatVyavasthan;
    }

    public void setKhatVyavasthan(String khatVyavasthan) {
        this.khatVyavasthan = khatVyavasthan;
    }

    public String getPaniVyavasthapan() {
        return paniVyavasthapan;
    }

    public void setPaniVyavasthapan(String paniVyavasthapan) {
        this.paniVyavasthapan = paniVyavasthapan;
    }

    public String getPerniAntar() {
        return perniAntar;
    }

    public void setPerniAntar(String perniAntar) {
        this.perniAntar = perniAntar;
    }

    public String getPerniVel() {
        return perniVel;
    }

    public void setPerniVel(String perniVel) {
        this.perniVel = perniVel;
    }

    public String getTanNiyantran() {
        return tanNiyantran;
    }

    public void setTanNiyantran(String tanNiyantran) {
        this.tanNiyantran = tanNiyantran;
    }

    public String getVechni() {
        return vechni;
    }

    public void setVechni(String vechni) {
        this.vechni = vechni;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
