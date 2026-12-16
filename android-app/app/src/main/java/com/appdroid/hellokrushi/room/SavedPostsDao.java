package com.appdroid.hellokrushi.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;


import com.appdroid.hellokrushi.Holder.ProductHolder;

import java.util.List;

@Dao
public interface SavedPostsDao {
    @Insert
    void insertPost(UserSavePostsWithRoom posts);

    @Insert
    void insertSearch(SearchQueryRoomHolder posts);

    @Insert
    void insertProduct(ProductHolderForRoom productHolderForRoom);

    @Query("SELECT * FROM user_save_posts")
    List<UserSavePostsWithRoom> getAllData();

    @Query("SELECT * FROM search")
    List<SearchQueryRoomHolder> getAllSearchHistory();

    @Delete
    void deleteSavedPosts(UserSavePostsWithRoom post);

    @Query("DELETE FROM user_save_posts WHERE docID = :docid")
     void deleteByPostDocId(String docid);

    @Query("DELETE FROM search")
    void clearAllHistory();


    @Query("SELECT EXISTS (SELECT 1 FROM products WHERE docID = :docID)")
    boolean exists(String docID);

    @Query("DELETE FROM products WHERE docID = :docID")
    void deleteProductFromRoom(String docID);


    @Query("SELECT * FROM products ORDER BY productId DESC")
    List<ProductHolderForRoom> getAllProducts();


    @Query("SELECT * FROM products")
    LiveData<List<ProductHolderForRoom>> getAllProductsWithLive();

}
