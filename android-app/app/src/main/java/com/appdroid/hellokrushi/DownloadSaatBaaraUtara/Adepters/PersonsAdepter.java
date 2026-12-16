package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.FinalResultActivity;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.MainLoginForSaatBaara;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PersonsAdepter extends RecyclerView.Adapter<PersonsAdepter.ViewHolder> {
    private static final String TAG = "DistrictAdepter";
    Context context;
    List<SaatBaaraHolderPerson> list;

    String websiteCookie;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    VillageHolder villageHolder;

    public PersonsAdepter(Context context, List<SaatBaaraHolderPerson> list, String websiteCookie, VibhagHolder vibhagHolder, DistrictHolder districtHolder, TalukaHolder talukaHolder, VillageHolder villageHolder) {
        this.context = context;
        this.list = list;
        this.websiteCookie  = websiteCookie;

        this.vibhagHolder = vibhagHolder;
        this.districtHolder =districtHolder;
        this.talukaHolder = talukaHolder;
        this.villageHolder = villageHolder;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.saat_baara_holder_person,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SaatBaaraHolderPerson saatBaaraHolderPerson = list.get(position);
        holder.personName.setText((position+1)+") "+saatBaaraHolderPerson.getFullname());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainLoginForSaatBaara.retryCountForSatBara = 0;
                saatBaaraHolderPerson.setWebsiteCookie(websiteCookie);
                Intent intent = new Intent(context, FinalResultActivity.class);
                intent.putExtra("all",saatBaaraHolderPerson);
                intent.putExtra("itsA","7/12");
                intent.putExtra("vibhagHolder",vibhagHolder);
                intent.putExtra("districtHolder",districtHolder);
                intent.putExtra("talukaHolder",talukaHolder);
                intent.putExtra("villageHolder",villageHolder);
                intent.putExtra("containsServeNo","no");
                context.startActivity(intent);

            }
        });
    }

    public int getItemCount() {
        return list.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView personName;
        RelativeLayout layout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            personName = itemView.findViewById(R.id.personName);
            layout = itemView.findViewById(R.id.layout);

        }
    }

}
