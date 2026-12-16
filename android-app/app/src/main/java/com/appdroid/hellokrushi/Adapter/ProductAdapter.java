package com.appdroid.hellokrushi.Adapter;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.AsyncTask;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.ListOfProducts;
import com.appdroid.hellokrushi.Activities.OfflineSavedProducts;
import com.appdroid.hellokrushi.Activities.ProductList;
import com.appdroid.hellokrushi.Activities.ProductServiceDetails;
import com.appdroid.hellokrushi.Activities.UpdateProductService;
import com.appdroid.hellokrushi.Activities.UploadProductServiceActivity;
import com.appdroid.hellokrushi.Activities.UserProfile;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.ProductHolderForRoom;
import com.appdroid.hellokrushi.room.SearchQueryRoomHolder;
import com.appdroid.hellokrushi.room.UserPostsRoomDatabase;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.auth.User;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    List<ProductHolder> list;
    Context context;
    private static final String TAG = "appdroidTech";
    String flagFOR;

    String latitude,longitude;

    public ProductAdapter(List<ProductHolder> list, Context context,String flag) {
        this.list = list;
        this.context = context;
        this.flagFOR = flag;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_item, parent,false);
        SharedPreferences sharedPreferences  =context.getSharedPreferences("Location",MODE_PRIVATE);
        longitude = sharedPreferences.getString("longitude","");
        latitude = sharedPreferences.getString("latitude","");

        return new ProductAdapter.ViewHolder(view);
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

        String unit;
        ProductHolder model = list.get(position);

        holder.checkIsProductInCard(model.getDocId());

        holder.save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Thread  thread  = new Thread(new Runnable() {
                    @Override
                    public void run() {

                        boolean flag = UserPostsRoomDatabase.getInstance(context)
                                .postsDao()
                                .exists(model.getDocId());

                        if (context instanceof ProductList){
                            ((ProductList)context).runOnUiThread(new Runnable() {

                                @Override
                                public void run() {
                                    if (flag){

                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));

                                        holder.deleteProductFromRoom(model.getDocId());

                                    }else {
                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));

                                        ProductHolderForRoom productHolderForRoom = new ProductHolderForRoom();
                                        productHolderForRoom.setDocID(model.getDocId());

                                        InsertTask insertTask = new InsertTask();
                                        insertTask.execute(productHolderForRoom);
                                        Toast.makeText(context, "Save", Toast.LENGTH_SHORT).show();

                                    }

                                    notifyDataSetChanged();

                                }
                            });
                        }else if (context instanceof UserProfile){
                            ((UserProfile)context).runOnUiThread(new Runnable() {

                                @Override
                                public void run() {
                                    if (flag){

                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));

                                        holder.deleteProductFromRoom(model.getDocId());


                                    }else {
                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));

                                        ProductHolderForRoom productHolderForRoom = new ProductHolderForRoom();
                                        productHolderForRoom.setDocID(model.getDocId());

                                        InsertTask insertTask = new InsertTask();
                                        insertTask.execute(productHolderForRoom);
                                        Toast.makeText(context, "Save", Toast.LENGTH_SHORT).show();

                                    }

                                    notifyDataSetChanged();

                                }
                            });
                        }else if (context instanceof ListOfProducts){
                            ((ListOfProducts)context).runOnUiThread(new Runnable() {

                                @Override
                                public void run() {
                                    if (flag){

                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));

                                        holder.deleteProductFromRoom(model.getDocId());

                                    }else {
                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));


                                        ProductHolderForRoom productHolderForRoom = new ProductHolderForRoom();
                                        productHolderForRoom.setDocID(model.getDocId());

                                        InsertTask insertTask = new InsertTask();
                                        insertTask.execute(productHolderForRoom);
                                        Toast.makeText(context, "Save", Toast.LENGTH_SHORT).show();

                                    }

                                    notifyDataSetChanged();

                                }
                            });
                        }else if (context instanceof OfflineSavedProducts){
                            ((OfflineSavedProducts)context).runOnUiThread(new Runnable() {

                                @Override
                                public void run() {
                                    if (flag){

                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));

                                        holder.deleteProductFromRoom(model.getDocId());

                                        try {
                                            Log.d(TAG, "onSuccessAAAAAAAAAAAA: "+list.size());

                                            if (flagFOR.equals("fromNormal")){
                                                list.remove(position);
                                            }
                                            notifyItemRemoved(position);
                                            notifyItemRangeChanged(position,list.size());

                                            Log.d(TAG, "onSuccessAAAAAAAAAAAA: "+list.size());
                                        }catch (Exception e){

                                        }

                                    }else {
                                        holder.save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));

                                        ProductHolderForRoom productHolderForRoom = new ProductHolderForRoom();
                                        productHolderForRoom.setDocID(model.getDocId());

                                        InsertTask insertTask = new InsertTask();
                                        insertTask.execute(productHolderForRoom);
                                        Toast.makeText(context, "Save", Toast.LENGTH_SHORT).show();

                                    }

                                    notifyDataSetChanged();

                                }
                            });
                        }

                    }
                });
                thread.start();

            }
        });

        Log.d(TAG, "onBindViewHolder: "+model.getNearDis());

        if (model.getImage() == null){
            Glide.with(context).load(model.getImages().get(1)).into(holder.productImage);
        }else {
            Glide.with(context).load(model.getImage()).into(holder.productImage);
        }
        holder.discount.setText(model.getDiscount()+"% सूट");
        unit = model.getUnit();
        holder.unitQuantity.setText("1 "+unit);
        holder.title.setText(model.getTitle());
        holder.mrp.setText(model.getPrice());
        holder.place.setText(context.getString(R.string.village)+model.getVillage()+context.getString(R.string.teh)+model.getTahsil());

        Log.d(TAG, "onBindViewHolderCHETAN: "+model.getPrice());

        try{
            Boolean isVerified = model.isVerified();

            if (isVerified == null) {
                holder.verifiedTag.setVisibility(View.GONE);
            } else if (isVerified) {
                holder.verifiedTag.setVisibility(View.VISIBLE);
            } else {
                holder.verifiedTag.setVisibility(View.GONE);
            }
            Log.d(TAG, "verifiedTag: "+isVerified);

        }catch(Exception e){
            Log.d(TAG, "verifiedException: "+e.getLocalizedMessage());
        }

        if (model.getCategory().equals("शेतमाल")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
        }else if (model.getCategory().equals("कृषी सेवा केंद्र - कीटकनाशक,खते") || model.getCategory().equals("खत दुकान / कृषी सेवा केंद्र")){



            if (model.getPrice().isEmpty()){
                holder.discount.setVisibility(View.INVISIBLE);
                holder.txtMrpLayout.setVisibility(View.INVISIBLE);
                holder.txtRealPrice.setVisibility(View.INVISIBLE);
            }else {
                holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
            }


        }else if (model.getCategory().equals("भाडेतत्वावर सेवा")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
        }else if (model.getCategory().equals("रोपवाटीका")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
        }else if (model.getCategory().equals("खते")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
        }else if (model.getCategory().equals("अवजारे व वाहने")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice());
        }else if (model.getCategory().equals("जमीन खरेदी विक्री")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
        }else if (model.getCategory().equals("पशू खरेदी विक्री")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice());
            holder.unitQuantity.setVisibility(View.GONE);
        }else if (model.getCategory().equals("बी-बियाणे खरेदी विक्री")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+unit);
        }else if (model.getCategory().equals("शेतीपूरक व्यवसाय")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice());
        }else if (model.getCategory().equals("कृषी पर्यटन केंद्र")){
            if (!model.getDiscountPrice().isEmpty()){
                holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/व्यक्ती");
            }else {
                holder.discountPrice.setVisibility(View.GONE);
            }

        }

        else if (model.getCategory().equals("मजूर/कामगार/चिटबाॅय")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("प्लंबर/वायरमन")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("पशू चिकित्सक")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("पोल्ट्री फार्म")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("शेळी/मेंढीपालन")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("दुग्धव्यवसाय")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("शेतीविषयक सेवा")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("कृषी प्रक्रीया उद्योग")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }else if (model.getCategory().equals("इतर व्यवसाय")){
            holder.discountPrice.setText("Rs"+model.getDiscountPrice() + "/"+model.getUnit());
        }

        if (model.getPrice().equals("")){
            holder.discount.setVisibility(View.INVISIBLE);
            holder.txtMrpLayout.setVisibility(View.INVISIBLE);
            holder.rupeySymbol.setVisibility(View.INVISIBLE);
        }

        holder.productItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ProductServiceDetails.class);
                intent.putExtra("all",model);
                context.startActivity(intent);
            }
        });

        if (FirebaseAuth.getInstance().getCurrentUser().getUid().equals(model.getOwnerId())){
            holder.moreOptions.setVisibility(View.VISIBLE);
        }else {
            holder.moreOptions.setVisibility(View.INVISIBLE);
        }

        holder.moreOptions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(context,  holder.moreOptions);

                popupMenu.getMenuInflater().inflate(R.menu.product_more_menu_options, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {

                        if (menuItem.getTitle().equals("Delete")){

                            holder.deleteProduct(model,position);

                        }else if (menuItem.getTitle().equals("Edit")){

                            Intent intent = new Intent(context, UploadProductServiceActivity.class);
                            intent.setAction("comingForEdit");
                            intent.putExtra("all",model);
                            context.startActivity(intent);
                        }
                        return true;
                    }
                });

                popupMenu.show();
            }
        });

       int km = holder.calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(model.getLatitude()),Double.parseDouble(model.getLongitude()));
       if (km>=1){
            holder.distance.setText((km+context.getString(R.string.km_distance)));
       }else {
           holder.distance.setText(context.getString(R.string.less_than_1_km_distance));
       }

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        RelativeLayout productItem;
        RelativeLayout priceLayout;
        TextView discount, txtOutOfStock, unitQuantity, title, mrp, discountPrice,distance, place,rupeySymbol;
        RoundedImageView productImage;
        ImageView moreOptions;
        LinearLayout txtMrpLayout,txtRealPrice,verifiedTag;

        ImageView save;

        public final static double AVERAGE_RADIUS_OF_EARTH_KM = 6371;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productItem = itemView.findViewById(R.id.productItem);
            discount = itemView.findViewById(R.id.perOff);
            txtOutOfStock = itemView.findViewById(R.id.txtOutOfStock);
            unitQuantity = itemView.findViewById(R.id.unitQuantity);
            place = itemView.findViewById(R.id.villageCity);
            title = itemView.findViewById(R.id.txt_Title);
            mrp = itemView.findViewById(R.id.mrp);
            discountPrice = itemView.findViewById(R.id.txt_price);
            productImage = itemView.findViewById(R.id.img_product);
            moreOptions = itemView.findViewById(R.id.moreOptions);
            priceLayout = itemView.findViewById(R.id.priceLayout);
            distance = itemView.findViewById(R.id.distance);
            verifiedTag = itemView.findViewById(R.id.verifiedTag);

            txtMrpLayout = itemView.findViewById(R.id.txtMrpLayout);
            txtRealPrice = itemView.findViewById(R.id.txtRealPrice);
            rupeySymbol = itemView.findViewById(R.id.rupeySymbol);

            save = itemView.findViewById(R.id.save);
        }


        public int calculateDistanceInKilometer(double userLat, double userLng,
                                                double venueLat, double venueLng) {

            double latDistance = Math.toRadians(userLat - venueLat);
            double lngDistance = Math.toRadians(userLng - venueLng);

            Log.d(TAG, "calculateDistanceInKilometer: userLat :"+userLat+" lngDis:"+userLng);
            Log.d(TAG, "calculateDistanceInKilometer: venueLat "+venueLat+" lngDis:"+venueLng);

            double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                    + Math.cos(Math.toRadians(userLat)) * Math.cos(Math.toRadians(venueLat))
                    * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);

            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));


            Log.d(TAG, "calculateDistanceInKilometer: "+(Math.round(AVERAGE_RADIUS_OF_EARTH_KM * c)));
            return (int) (Math.round(AVERAGE_RADIUS_OF_EARTH_KM * c));
        }

        private void deleteProductFromRoom(String docID) {

            AsyncTask.execute(new Runnable() {
                @Override
                public void run() {
                    // Insert Data
                    UserPostsRoomDatabase.getInstance(context).postsDao()
                            .deleteProductFromRoom(docID);

                    if (context instanceof ProductList){
                        ((ProductList)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                Toast.makeText(context, "Deleted.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }else if (context instanceof UserProfile){
                        ((UserProfile)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                Toast.makeText(context, "Deleted.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }else if (context instanceof ListOfProducts){
                        ((ListOfProducts)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                Toast.makeText(context, "Deleted.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }else if (context instanceof OfflineSavedProducts){
                        ((OfflineSavedProducts)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                Toast.makeText(context, "Deleted.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                }
            });

        }

        public void deleteProduct(ProductHolder model, int position) {

            StorageReference storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(model.getImage());

            storageRef.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void aVoid) {

                    DocumentReference firestore  =FirebaseFirestore.getInstance().collection("ECommerce").document(model.getDocId());

                    firestore.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {

                            try {
                                Log.d(TAG, "onSuccessAAAAAAAAAAAA: "+list.size());

                                if (flagFOR.equals("fromNormal")){
                                    list.remove(position);
                                }
                                notifyItemRemoved(position);
                                notifyItemRangeChanged(position,list.size());

                                Log.d(TAG, "onSuccessAAAAAAAAAAAA: "+list.size());
                            }catch (Exception e){

                            }

                        }
                    });

                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception exception) {
                    // Uh-oh, an error occurred!
                    DocumentReference firestore  =FirebaseFirestore.getInstance().collection("ECommerce").document(model.getDocId());

                    firestore.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            if (flagFOR.equals("fromNormal")){

                                try {
                                    list.remove(position);
                                    notifyItemRemoved(position);
                                    notifyItemRangeChanged(position,list.size());
                                }catch (Exception e){

                                }

                            }

                        }
                    });

                    //Toast.makeText(context, "fail", Toast.LENGTH_SHORT).show();
                }
            });
        }

        public void checkIsProductInCard(String docID) {
            Thread  thread  = new Thread(new Runnable() {
                @Override
                public void run() {

                    boolean flag = UserPostsRoomDatabase.getInstance(context)
                            .postsDao()
                            .exists(docID);

                    if (context instanceof ProductList){
                        ((ProductList)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if (flag){
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));
                                }else {
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));
                                }

                            }
                        });
                    }else if (context instanceof UserProfile){
                        ((UserProfile)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if (flag){
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));
                                }else {
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));
                                }

                            }
                        });
                    }else if (context instanceof ListOfProducts){
                        ((ListOfProducts)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if (flag){
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));
                                }else {
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));
                                }

                            }
                        });
                    }else if (context instanceof OfflineSavedProducts){
                        ((OfflineSavedProducts)context).runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if (flag){
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_filled));
                                }else {
                                    save.setImageDrawable(context.getResources().getDrawable(R.drawable.save_holo));
                                }

                            }
                        });
                    }

                }
            });
            thread.start();

        }
    }

    public class InsertTask extends AsyncTask<ProductHolderForRoom,Void,Void> {
        @Override
        protected Void doInBackground(ProductHolderForRoom... productHolderForRooms) {
            UserPostsRoomDatabase.getInstance(context)
                    .postsDao()
                    .insertProduct(productHolderForRooms[0]);

            return null;
        }
    }

}
