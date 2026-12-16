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
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.MainLoginForSaatBaara;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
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

public class VillagesAdepter extends RecyclerView.Adapter<VillagesAdepter.ViewHolder> {
    private static final String TAG = "DistrictAdepter";
    Context context;
    List<VillageHolder> list;
    DistrictHolder districtHolder;
    VibhagHolder vibhagHolder;
    TalukaHolder talukaHolder;
    public VillagesAdepter(Context context, List<VillageHolder> list, DistrictHolder districtHolder,
                           VibhagHolder vibhagHolder,TalukaHolder talukaHolder) {
        this.context = context;
        this.list = list;
        this.districtHolder = districtHolder;
        this.vibhagHolder = vibhagHolder;
        this.talukaHolder = talukaHolder;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.village_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VillageHolder villageHolder = list.get(position);
        holder.districtName.setText((position+1)+") "+villageHolder.getVillage_name());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(context, MainLoginForSaatBaara.class);

                intent.putExtra("vibhagHolder",vibhagHolder);
                intent.putExtra("districtHolder",districtHolder);
                intent.putExtra("talukaHolder",talukaHolder);
                intent.putExtra("villageHolder",villageHolder);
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
        TextView districtName;
        RelativeLayout layout;
        List<VillageHolder> villageHolderList;
        Dialog dialog;
        Button yes,no;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            districtName = itemView.findViewById(R.id.districtName);
            layout = itemView.findViewById(R.id.layout);
            villageHolderList = new ArrayList<>();
            dialog = new Dialog(context);
            dialog.setContentView(R.layout.quit_dialog);
            yes = dialog.findViewById(R.id.yes);
            no = dialog.findViewById(R.id.no);
        }

        public void getList(TalukaHolder talukaHolder) {
            JSONObject jsonBody = new JSONObject();
            try {
                jsonBody.put("tid",talukaHolder.getTalukacode());
                jsonBody.put("did", districtHolder.getId());
            } catch (JSONException e) {
                e.printStackTrace();
            }



            String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getVillages";
            JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
                @SuppressLint("LongLogTag")
                @Override
                public void onResponse(JSONObject json) {

                    try {
                        String c = json.getString("d");
                        JSONArray jArray = new JSONArray(c);

                        for (int i = 0;i<jArray.length();i++){
                            JSONObject  jsonObject = jArray.getJSONObject(i);

                            String ccode = jsonObject.getString("ccode");
                            String village_name =  jsonObject.getString("village_name");
                            VillageHolder villageHolder = new VillageHolder();
                            villageHolder.setVillage_name(village_name);
                            villageHolder.setCcode(ccode);

                            Log.d(TAG, "onResponse: "+village_name);

                            villageHolderList.add(villageHolder);
                        }
                        Toast.makeText(context, ""+villageHolderList.size(), Toast.LENGTH_SHORT).show();

                        uploadListToFirebase(villageHolderList,talukaHolder,dialog);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.d(TAG, "onResponse: error "+e.getLocalizedMessage());
                    }


                    // Log.d(TAG, "JsonObjectRequest: "+response.toString());
                }
            }, new Response.ErrorListener() {
                @SuppressLint("LongLogTag")
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                }


            }){
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String,String> params = new HashMap<String, String>();
                    params.put("Content-Type","application/json; charset=utf-8");
                    return params;
                }
            };


            RequestQueue queue = Volley.newRequestQueue(context);
            queue.add(jsonObjectRequest);

        }
    }

    private void uploadListToFirebase(List<VillageHolder> list, TalukaHolder talukaHolder, Dialog dialog) {
        CollectionReference firebaseFirestore =  FirebaseFirestore.getInstance().collection("SaatBara").document(vibhagHolder.getDocID())
                .collection("District").document(districtHolder.getDocID()).collection("Talukas")
                .document(talukaHolder.getDocID())
                .collection("Villages");

        for (VillageHolder villageHolder : list){
            firebaseFirestore.add(villageHolder).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                @SuppressLint("LongLogTag")
                @Override
                public void onComplete(@NonNull Task<DocumentReference> task) {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "uploadListToFirebase: "+villageHolder.getVillage_name());
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
                }
            });
        }
        dialog.dismiss();
    }
}
