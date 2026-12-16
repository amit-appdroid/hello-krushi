package com.appdroid.hellokrushi.room;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "products")
public class ProductHolderForRoom implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int productId;

    @ColumnInfo(name = "docID")
    private String docID;

    public ProductHolderForRoom() {
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }
}
