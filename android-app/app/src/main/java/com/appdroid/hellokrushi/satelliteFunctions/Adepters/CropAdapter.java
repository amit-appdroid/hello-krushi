package com.appdroid.hellokrushi.satelliteFunctions.Adepters;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropHolderSat;
import com.bumptech.glide.Glide;

import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropAdapter.CropViewHolder> {

    private List<CropHolderSat> cropList;
    private OnCropClickListener listener;
    private int currentPosition = -1;
    Context context;

    String localeName;
    public CropAdapter(List<CropHolderSat> cropList, OnCropClickListener listener) {
        this.cropList = cropList;
        this.listener = listener;
        this.context = (Context) listener;
        SharedPreferences sharedPreferences = context.getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang","mr");

    }

    @NonNull
    @Override
    public CropViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sat_crop_item, parent, false);



        return new CropViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CropViewHolder holder, int position) {
        CropHolderSat crop = cropList.get(position);
        holder.bind(crop, listener, position, currentPosition,localeName);
    }

    @Override
    public int getItemCount() {
        return cropList.size();
    }

    public interface OnCropClickListener {
        void onCropClick(CropHolderSat crop, int position);
    }

    public void setCurrentPosition(int position) {
        currentPosition = position;
        notifyDataSetChanged();
    }

    static class CropViewHolder extends RecyclerView.ViewHolder {
        private ImageView cropImage, check;
        private TextView cropName, cropMarathi;
        private RelativeLayout layout;

        CropViewHolder(@NonNull View itemView) {
            super(itemView);
            cropImage = itemView.findViewById(R.id.pikImage);
            cropName = itemView.findViewById(R.id.pikName);

            layout = itemView.findViewById(R.id.layout);
            check = itemView.findViewById(R.id.check);
        }

        void bind(CropHolderSat crop, OnCropClickListener listener, int position, int currentPosition, String localeName) {

            if (localeName.equals("mr")){
                cropName.setText(crop.getMarathi());
            }else {
                cropName.setText(crop.getEnglish());
            }


            Glide.with(itemView.getContext()).load(crop.getImage()).into(cropImage);

            if (currentPosition == position) {
                layout.setBackgroundResource(R.drawable.border);
                check.setBackgroundResource(R.drawable.login_btn);
            } else {
                layout.setBackgroundResource(R.drawable.transparant_bg);
                check.setBackgroundResource(R.drawable.grey_btn);
            }

            itemView.setOnClickListener(v -> {
                listener.onCropClick(crop, position);
            });
        }
    }
}
