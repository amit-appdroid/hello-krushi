package com.appdroid.hellokrushi.room;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;


public class ProductsViewModel extends AndroidViewModel {

    UserPostsRoomDatabase roomDatabase;
    public ProductsViewModel(@NonNull Application application) {
        super(application);
        roomDatabase = UserPostsRoomDatabase.getInstance(application.getApplicationContext());

    }
    public LiveData<List<ProductHolderForRoom>> getAllNews(){
        return roomDatabase.postsDao().getAllProductsWithLive();
    }


}
