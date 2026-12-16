package com.appdroid.hellokrushi.Adapter;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.FarmDetails;
import com.appdroid.hellokrushi.BajarbhavDataPack.BajarBhavData;
import com.appdroid.hellokrushi.Holder.PikeHolderForBajarBhav;
import com.appdroid.hellokrushi.Holder.ShetiHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.makeramen.roundedimageview.RoundedImageView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ShetiAdapter extends RecyclerView.Adapter<ShetiAdapter.ViewHolder> {

    List<ShetiHolder> list;
    Context context;
    private static final String TAG = "appdroidTech";

    public ShetiAdapter(List<ShetiHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sheti_item, parent,false);

        return new ShetiAdapter.ViewHolder(view);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        ShetiHolder shetiHolder = list.get(position);

        holder.pikName.setText(shetiHolder.getCrop());
        Glide.with(context).load(shetiHolder.getPikImage()).into(holder.pikImage);

        holder.area.setText(shetiHolder.getFarmArea()+" "+shetiHolder.getSelectedFarmAreaUnit());
        holder.pikachaPrakar.setText(shetiHolder.getCropMainCat());
        holder.jaminichaPrakar.setText(shetiHolder.getLandType());
        holder.date.setText(shetiHolder.getCropDateString());
        holder.jilha.setText(shetiHolder.getDistrict());
        holder.taluka.setText(shetiHolder.getTahsil());
        holder.gaav.setText(shetiHolder.getVillage());


        holder.moreOptions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(context, view);
                popupMenu.getMenuInflater().inflate(R.menu.product_more_menu_options, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()) {

                            case R.id.delete:

                                Dialog  dialog = new Dialog(context);
                                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                                dialog.setContentView(R.layout.delete_dialog);
                                TextView text = dialog.findViewById(R.id.txt);
                                text.setText(context.getString(R.string.do_you_want_to_delete_farm));

                                Button yes = dialog.findViewById(R.id.yes);
                                Button no = dialog.findViewById(R.id.no);

                                yes.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        holder.deleteShetiItem(position,shetiHolder,dialog);
                                    }
                                });

                                no.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        dialog.dismiss();
                                    }
                                });
                                dialog.show();

                                break;

                            case R.id.edit:

                                Intent intent = new Intent(context, FarmDetails.class);
                                intent.putExtra("all",shetiHolder);
                                intent.putExtra("docId",shetiHolder.getDocID());
                                intent.setAction("updateSheti");

                                context.startActivity(intent);


                                break;
                            case R.id.viewBajarBhav:

                              String data =  holder.getShetingCode();
                                JSONArray jsonArray = null;
                                try {
                                    jsonArray = new JSONArray(data);
                                    for (int i = 0;i<jsonArray.length();i++){

                                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                                        PikeHolderForBajarBhav pikeHolderForBajarBhav = new PikeHolderForBajarBhav();
                                        pikeHolderForBajarBhav.setPikeName(jsonObject.getString("name"));
                                        pikeHolderForBajarBhav.setValue(jsonObject.getString("value"));

                                        if (pikeHolderForBajarBhav.getPikeName().equals(shetiHolder.getCrop())){
                                            Intent i1 = new Intent(context, BajarBhavData.class);
                                            i1.putExtra("all",pikeHolderForBajarBhav);
                                            i1.putExtra("flag","shetmaalNihayBajar");
                                            context.startActivity(i1);
                                            break;
                                        }else if (i==(jsonArray.length()-1)){
                                            Toast.makeText(context, "Not Found.!", Toast.LENGTH_SHORT).show();
                                        }

                                    }


                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }


                                break;

                        }
                        return false;
                    }
                });

                popupMenu.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        CircleImageView pikImage;
        TextView pikName,jaminichaPrakar,pikachaPrakar,area,date,jilha,taluka,gaav;
        ImageView moreOptions;

        public ViewHolder(@NonNull View view) {
            super(view);
            pikName = view.findViewById(R.id.pikName);
            pikImage = view.findViewById(R.id.pikImage);
            jaminichaPrakar = view.findViewById(R.id.jaminichaPrakar);
            pikachaPrakar = view.findViewById(R.id.pikachaPrakar);
            area = view.findViewById(R.id.area);
            date = view.findViewById(R.id.date);
            jilha = view.findViewById(R.id.jilha);
            taluka = view.findViewById(R.id.taluka);
            gaav = view.findViewById(R.id.gaav);
            moreOptions = view.findViewById(R.id.moreOptions);
        }


        public void deleteShetiItem(int position, ShetiHolder shetiHolder, Dialog dialog) {

            DocumentReference firestore  =FirebaseFirestore.getInstance().collection("Sheti").document(shetiHolder.getDocID());

            firestore.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {


                    if (list.size()==1){
                        list.clear();
                        notifyDataSetChanged();
                        dialog.dismiss();
                    }else {

                        try {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position,list.size());



                            dialog.dismiss();
                        }catch (Exception e){

                            if (dialog.isShowing()){
                                dialog.dismiss();
                            }

                        }

                    }

                    updateInUserCollection(shetiHolder);


                }
            });

        }

        public String getShetingCode() {
            String json = null;
            try {
                InputStream inputStream = null;


                inputStream = context.getAssets().open("PikNameList.json");



                int size = inputStream.available();
                byte[] buBytes = new byte[size];
                inputStream.read(buBytes);
                inputStream.close();
                json = new String(buBytes,"UTF-8");
            }catch (Exception e){
                Log.d(TAG, "loadJsonFromAsset: "+e.getLocalizedMessage());
                return null;
            }
            return json;
        }
    }

    private void updateInUserCollection(ShetiHolder shetiHolder) {


        SharedPreferences  sharedPreferences1 = context.getSharedPreferences("userData",MODE_PRIVATE);
        String currentUserDocId = sharedPreferences1.getString("docID","");
        int farmCount = sharedPreferences1.getInt("farmCount",0);

        DocumentReference documentReference = FirebaseFirestore.getInstance()
                .collection("Userinfo").document(currentUserDocId);
        documentReference.update("ShetiCat", FieldValue.arrayRemove(shetiHolder.getCropMainCat()));
        documentReference.update("ShetiCrop", FieldValue.arrayRemove(shetiHolder.getCrop()));

        documentReference.update("shetiCount",farmCount-1).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()){
                    SharedPreferences.Editor editor = context.getSharedPreferences("userData",MODE_PRIVATE).edit();
                    editor.putInt("farmCount",farmCount-1);
                    editor.apply();
                }
            }
        });
    }
}
