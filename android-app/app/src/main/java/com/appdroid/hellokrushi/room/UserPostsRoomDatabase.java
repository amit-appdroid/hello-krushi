package com.appdroid.hellokrushi.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;


@Database(entities = {UserSavePostsWithRoom.class,SearchQueryRoomHolder.class,ProductHolderForRoom.class},version = 1)
public abstract  class UserPostsRoomDatabase extends RoomDatabase {
    public abstract SavedPostsDao postsDao();

    private static volatile  UserPostsRoomDatabase INSTANCE;
    public static UserPostsRoomDatabase getInstance(Context context){
        if (INSTANCE == null){
            synchronized (UserPostsRoomDatabase.class){
                if (INSTANCE == null){
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            UserPostsRoomDatabase.class,"database")
                            .build();
                }
            }
        }
        return INSTANCE;
    }

}
