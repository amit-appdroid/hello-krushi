package com.appdroid.hellokrushi.Notification;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface APIService {

    @Headers({
            "Content-Type:application/json",
            "Authorization:key=AAAAayv-kSg:APA91bEd5MW_wz01uW_zjpYcftDAeMk3_n464hR2EJlgMQca0VcuRWvMk8hMa2VwsL1jyAeT6FIKJgQo1Irj52DQidV6zhREjRz88QC4zseN58YnLil4fJXYFZf4DiEU7vZeiCsRksc9"
    })

    @POST("fcm/send")
        Call<Responce> sendNotification(@Body Sender body);


}
