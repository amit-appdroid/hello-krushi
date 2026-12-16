package com.appdroid.hellokrushi.retrofit;

import com.appdroid.hellokrushi.Holder.DistrictDataSet;
import com.appdroid.hellokrushi.retrofit.Holders.DataSetForVillage;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OurRetrofit {
    @POST("/aaplichawdi/Home/GetTahsil")
    Call<List<TalukaHolders>> PostData(@Body DistrictDataSet districtDataSet);
    @POST("/aaplichawdi/Home/GetVillage/")
    Call<String> PostDataForGettingVillages(@Body DataSetForVillage dataSetForVillage);
}
