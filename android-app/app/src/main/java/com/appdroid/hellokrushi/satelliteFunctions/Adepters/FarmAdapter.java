package com.appdroid.hellokrushi.satelliteFunctions.Adepters;

import static android.content.Context.MODE_PRIVATE;



import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.FarmsListFromSat;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.appdroid.hellokrushi.satelliteFunctions.ViewFarmDetails;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class FarmAdapter extends RecyclerView.Adapter<FarmAdapter.FarmViewHolder> {
    private List<Farm> farmList;
    Context context;
    String TAG = "FarmAdapterTAG";
    SharedPreferences sharedPref;

    public FarmAdapter(List<Farm> farmList, FarmsListFromSat farmsListFromSat) {
        this.farmList = farmList;
        this.context = farmsListFromSat;
    }

    @NonNull
    @Override
    public FarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.farm_item, parent, false);
        sharedPref = context.getSharedPreferences("userData", MODE_PRIVATE);

        return new FarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FarmViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Farm farm = farmList.get(position);
        holder.textViewName.setText(farm.getName());
        holder.textViewDistrict.setText(farm.getDistrict());
        holder.textViewArea.setText("Area: " + String.format("%.2f", farm.getArea()) + " Acres");

        Log.d(TAG, "onBindViewHolder: "+farm.getDemo());
        try {
            if (farm.getDemo() .equals("YES")){
                holder.delete.setVisibility(View.GONE);
                holder.satImg.setVisibility(View.VISIBLE);
            }

        }catch (Exception e){

        }


        holder.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Confirm before deleting
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Delete Farm")
                        .setMessage(R.string.are_you_sure_you_want_to_delete_this_farm)
                        .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                holder.deleteFarm(farm, position);
                            }
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });

        if (farm.getStatus().equals("paid")){
            holder.lockIcon.setVisibility(View.GONE);
        }else {
            holder.lockIcon.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public int getItemCount() {
        return farmList.size();
    }

    class FarmViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewDistrict, textViewArea;
        ImageView delete,lockIcon, satImg;
        public FarmViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewDistrict = itemView.findViewById(R.id.textViewDistrict);
            textViewArea = itemView.findViewById(R.id.textViewArea);
            delete = itemView.findViewById(R.id.delete);
            lockIcon = itemView.findViewById(R.id.lockIcon);
            satImg = itemView.findViewById(R.id.satImage);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Farm farm = farmList.get(position);
                        Log.d(TAG, "setOnClickListener: "+farm.getDocID());
                        Intent intent = new Intent(v.getContext(), ViewFarmDetails.class);
                        intent.putExtra("FARM_DETAILS", farm);
                        intent.putExtra("farmFirebaseDocID",farm.getDocID());
                        intent.putExtra("DEMO",farm.getDemo());
                        v.getContext().startActivity(intent);
                    }
                }
            });


        }

        private void deleteFarm(Farm farm, int position) {

            int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

            String url = "https://micro.satyukt.com/deletePolygon?key="+context.getString(R.string.apiKey)+"&farmID=" + farm.getFarmID();
            RequestQueue queue = Volley.newRequestQueue(context);
            StringRequest request = new StringRequest(Request.Method.GET, url,
                    response -> {
                        try {

                            Log.d(TAG, "deleteFarm: "+sharedPref.getString("docID",""));
                            Log.d(TAG, "deleteFarm: "+farm.getFarmID());

                            JSONObject jsonObject = new JSONObject(response);

                            if (jsonObject.getString("status").equals("Deactivated")) {
                                FirebaseFirestore db = FirebaseFirestore.getInstance();
                                db.collection("Userinfo").document(sharedPref.getString("docID", ""))
                                        .collection("SatToFarm").document(farm.getDocID())

                                        .delete()
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                try {
                                                    farmList.remove(position);
                                                    notifyItemRemoved(position);

                                                    Toast.makeText(context, "Farm deleted..!", Toast.LENGTH_SHORT).show();
                                                } catch (Exception e) {
                                                    Log.d(TAG, "addOnSuccessListener:error " + e.getLocalizedMessage());

                                                }
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Log.d(TAG, "addOnFailureListener: " + e.getLocalizedMessage());
                                            }
                                        });
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Error parsing deletion response", Toast.LENGTH_SHORT).show();
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                }
            }
            );

            request.setRetryPolicy(policy);

            queue.add(request);
        }

    }
}
