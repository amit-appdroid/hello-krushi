package com.appdroid.hellokrushi.GraphicBanner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Activities.EditProfile;
import com.appdroid.hellokrushi.Activities.PaymentActivity;
import com.appdroid.hellokrushi.Activities.UserProfile;
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.ECommers.ShopDetails;
import com.appdroid.hellokrushi.ECommers.UpdateLinks;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.FarmsListFromSat;
import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.kwabenaberko.openweathermaplib.model.common.Main;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainGraphicActivity extends AppCompatActivity   implements AllBannerAdapter.OnImageClickListener{

    private ImageView graphicImage, downloadLock, shareLock;
    private CircleImageView userPic;
    private TextView userName, userContact, userAddress;
    private BannerHolder bannerHolder;
    private LinearLayout download, shareImage;
    private RelativeLayout mainGraphicLayout;
    private Uri imageUri;
    private String currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    private UserInfo userInfo;
    ImageView uploadDataForFrames;

    int LAUNCH_SECOND_ACTIVITY = 1;
    int UPDATE_BUSINESS = 2;
    ImageView back;

    RecyclerView allCatRecyclerView;
    private List<BannerHolder>  allBannerList;
    private AllBannerAdapter allAdapter;
    ShimmerFrameLayout shimmerEffectAllGraphic;
    RelativeLayout layoutLast,businessFrame,normalFrame;

    CircleImageView businessLogo;
    ImageView hello_logo;
    TextView businessName,businessContact,businessAddress;
    TextView  personal_frame,business_frame, downloadApp;

    LinearLayout lay1;

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }

    String isPaidUser,isPaidUserForSatToFarm;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_main_graphic);

        lay1 = findViewById(R.id.lay1);

        allCatRecyclerView = findViewById(R.id.allImageRecyclerView);
        allCatRecyclerView.hasFixedSize();
        allCatRecyclerView.setLayoutManager(new GridLayoutManager(MainGraphicActivity.this,3));
        allBannerList = new ArrayList<>();
        layoutLast = findViewById(R.id.layoutLast);

        hello_logo = findViewById(R.id.hello_logo);
        downloadApp = findViewById(R.id.downloadApp);

        businessFrame = findViewById(R.id.businessFrame);
        businessName = findViewById(R.id.businessName);
        businessContact = findViewById(R.id.businessContact);
        businessAddress = findViewById(R.id.businessAddress);
        normalFrame = findViewById(R.id.normalFrame);
        businessLogo = findViewById(R.id.businessLogo);

        business_frame = findViewById(R.id.business_frame);
        personal_frame = findViewById(R.id.personal_frame);
        downloadLock = findViewById(R.id.downloadLock);
        shareLock = findViewById(R.id.shareLock);


        shimmerEffectAllGraphic = findViewById(R.id.shimmerEffectAllGraphic);
        bannerHolder = (BannerHolder) getIntent().getSerializableExtra("graphic");

        graphicImage = findViewById(R.id.graphicImage);
        userPic = findViewById(R.id.userPic);
        uploadDataForFrames = findViewById(R.id.uploadDataForFrames);
        back = findViewById(R.id.back);

        userName = findViewById(R.id.userName);
        userContact = findViewById(R.id.userContact);
        userAddress = findViewById(R.id.userAddress);
        download = findViewById(R.id.download);
        shareImage = findViewById(R.id.shareImage);
        mainGraphicLayout = findViewById(R.id.mainGraphicLayout);
        allAdapter = new AllBannerAdapter(allBannerList, MainGraphicActivity.this);
        allCatRecyclerView.setAdapter(allAdapter);
        getCurrentUserInfo();


        //Log.d("TAG", "currentID: "+currentId);

        Glide.with(this).load(bannerHolder.getImage()).into(graphicImage);

        userName.setOnClickListener(v -> updateUserText(userName, "userName"));
        userContact.setOnClickListener(v -> updateUserText(userContact, "userContact"));
        userAddress.setOnClickListener(v -> updateUserText(userAddress, "userAddress"));

        businessName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserText(businessName, "businessName");
            }
        });

        businessContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserText(businessContact, "businessContact");
            }
        });

        businessAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserText(businessAddress, "businessAddress");
            }
        });


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                allAboutActivation("download");


                Log.d("TAG", "imageUri: "+imageUri);
            }
        });
        shareImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                allAboutActivation("share");

                Log.d("TAG", "imageUri: "+imageUri);
            }
        });

        uploadDataForFrames.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (shopHolder != null){
                    showUpdateChoseDialog();
                }else {
                    Intent i = new Intent(MainGraphicActivity.this, EditProfile.class);
                    i.putExtra("userInfo", userInfo);
                    startActivityForResult(i, LAUNCH_SECOND_ACTIVITY);
                }



            }
        });

        loadInitialData();
        setupScrollListener();

        business_frame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (shopHolder != null){
                    setUpShopFrame();
                }
            }
        });

        personal_frame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setUpUserFrame();
            }
        });

        // getAllBanners();

    }

    private void showUpdateChoseDialog() {

        TextView business_profile,personal_profile;
        Dialog choseUpdateDialog = new Dialog(MainGraphicActivity.this);
        choseUpdateDialog.setContentView(R.layout.profile_or_shop_dialog);
        personal_profile = choseUpdateDialog.findViewById(R.id.personal_profile);
        business_profile = choseUpdateDialog.findViewById(R.id.business_profile);

        personal_profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainGraphicActivity.this, EditProfile.class);
                i.putExtra("userInfo", userInfo);
                startActivityForResult(i, LAUNCH_SECOND_ACTIVITY);

                choseUpdateDialog.dismiss();
            }
        });

        business_profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (shopHolder != null){
                    Intent i = new Intent(MainGraphicActivity.this, UpdateLinks.class);
                    i.putExtra("all",shopHolder);
                    startActivityForResult(i, UPDATE_BUSINESS);
                    choseUpdateDialog.dismiss();
                }

            }
        });

        choseUpdateDialog.show();

    }

    private void allAboutActivation(String flag) {
        if (isPaidUser != null){
            if (isPaidUser.equals("true")){
              saveOfDownloadImage(flag);
            }else {
                if (isPaidUserForSatToFarm != null){
                    if (isPaidUserForSatToFarm.equals("true")){
                        saveOfDownloadImage(flag);
                    }else {
                        shopDialogOfNoPackageFound();
                    }
                }else {
                    shopDialogOfNoPackageFound();
                }

            }
        }else {
            if (isPaidUserForSatToFarm != null){
                if (isPaidUserForSatToFarm.equals("true")){
                    saveOfDownloadImage(flag);
                }else {
                    shopDialogOfNoPackageFound();
                }
            }else {
                shopDialogOfNoPackageFound();
            }
        }
    }

    private void saveOfDownloadImage(String flag) {
        Bitmap graphicBitmap = captureView(mainGraphicLayout);
        imageUri = saveBitmap(graphicBitmap, MainGraphicActivity.this);

        if (flag.equals("share")){
            shareImageUri(imageUri, MainGraphicActivity.this);
        }
    }

    private void shopDialogOfNoPackageFound() {
        Button shopPlan, satPlan;
        Dialog noPackageFoundDialog = new Dialog(MainGraphicActivity.this);
        noPackageFoundDialog.setContentView(R.layout.no_plan_dialog);
        shopPlan = noPackageFoundDialog.findViewById(R.id.shopPlan);
        satPlan = noPackageFoundDialog.findViewById(R.id.satPlan);
        noPackageFoundDialog.show();

        shopPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainGraphicActivity.this, PaymentActivity.class);
                startActivity(intent);
            }
        });

        satPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainGraphicActivity.this, NewSatelliteService.class));
            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == LAUNCH_SECOND_ACTIVITY) {
            if(resultCode == Activity.RESULT_OK){
                String result = data.getStringExtra("result");
                if (result.equals("update")){
                    getCurrentUserInfo();
                }


            }
            if (resultCode == Activity.RESULT_CANCELED) {
                // Write your code if there's no result
            }
        }else if (requestCode == UPDATE_BUSINESS){
            if(resultCode == Activity.RESULT_OK){
                String result = data.getStringExtra("shop_data_flag");
                if (result.equals("updatedShopInfo")){
                    getShopName();
                }


            }
            if (resultCode == Activity.RESULT_CANCELED) {
                // Write your code if there's no result
            }
        }
    }
    private DocumentSnapshot lastVisible;
    private int pageSize = 10; // Number of items you want per page

    private void setupScrollListener() {
        allCatRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                GridLayoutManager layoutManager = (GridLayoutManager) recyclerView.getLayoutManager();
                int totalItemCount = layoutManager.getItemCount();
                int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();

                if (totalItemCount <= lastVisibleItemPosition + 3) {
                    loadMoreData();
                }
            }
        });
    }


    private void loadMoreData() {
        Query query = FirebaseFirestore.getInstance()
                .collection("BannerContent")
                .orderBy("date", Query.Direction.DESCENDING)
                .startAfter(lastVisible)
                .limit(pageSize);

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<BannerHolder> fetchedList = new ArrayList<>();
                for (DocumentSnapshot document : task.getResult()) {
                    fetchedList.add(document.toObject(BannerHolder.class));
                }
                allBannerList.addAll(fetchedList);
                allAdapter.notifyDataSetChanged();

                if (!task.getResult().isEmpty()) {
                    lastVisible = task.getResult().getDocuments()
                            .get(task.getResult().size() - 1);
                }
            } else {
                Log.e("Firestore", "Error getting documents: ", task.getException());
            }
        });
    }

    private void loadInitialData() {
        Query query = FirebaseFirestore.getInstance()
                .collection("BannerContent")
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(pageSize);

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<BannerHolder> fetchedList = new ArrayList<>();
                for (DocumentSnapshot document : task.getResult()) {
                    fetchedList.add(document.toObject(BannerHolder.class));
                }
                allBannerList.clear();
                allBannerList.addAll(fetchedList);
                allAdapter.notifyDataSetChanged();
                allAdapter.setOnImageClickListener(MainGraphicActivity.this);
                if (!task.getResult().isEmpty()) {
                    lastVisible = task.getResult().getDocuments()
                            .get(task.getResult().size() - 1);
                }
            } else {
                Log.e("Firestore", "Error getting documents: ", task.getException());
            }
        });
    }


    SharedPreferences.Editor editor;


    private void updateUserText(TextView textView, String key) {

        editor = getSharedPreferences("FrameData",MODE_PRIVATE).edit();

        // Example using a simple AlertDialog for input

        Dialog dialog = new Dialog(MainGraphicActivity.this);
        dialog.setContentView(R.layout.dialog_update_text);

        EditText updatedText = dialog.findViewById(R.id.enterNewText);
        Button submitBTN  = dialog.findViewById(R.id.submit);
        updatedText.setText(textView.getText().toString());

        submitBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newText = updatedText.getText().toString();
                editor.putString(key,newText);
                textView.setText(newText);
                dialog.dismiss();

                editor.apply();
            }
        });

        dialog.show();
    }

    public Bitmap captureView(View view) {
        view.setDrawingCacheEnabled(true);
        Bitmap bitmap = Bitmap.createBitmap(view.getDrawingCache());
        view.setDrawingCacheEnabled(false);
        return bitmap;
    }
    public Uri saveBitmap(Bitmap bitmap, Context context) {
        FileOutputStream fileOutputStream;
        try {
            File directory = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File file = new File(directory, "shared_image_" + System.currentTimeMillis() + ".png");
            fileOutputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, fileOutputStream);
            fileOutputStream.flush();
            fileOutputStream.close();
            saveImageToGallery(file);
            return FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public void shareImageUri(Uri uri, Context context) {
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.setType("image/png");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(shareIntent, "Share Image"));
    }

    private void saveImageToGallery(File file) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            addToMediaStore(file.getName(), "image/png", "DCIM/Hello Krushi", file);
        } else {
            notifyMediaStoreScanner(file);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void addToMediaStore(String displayName, String mimeType, String relativePath, File file) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath);

        ContentResolver resolver = getContentResolver();
        Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        try (OutputStream os = resolver.openOutputStream(uri)) {
            Files.copy(file.toPath(), os);
            Toast.makeText(this, "Image Saved...", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void notifyMediaStoreScanner(final File file) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Intent scanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            scanIntent.setData(Uri.fromFile(file));
            sendBroadcast(scanIntent);
        }
        /*try {
            MediaScannerConnection.scanFile(
                    this,
                    new String[]{file.toString()},
                    null,
                    new MediaScannerConnection.OnScanCompletedListener() {
                        public void onScanCompleted(String path, Uri uri) {
                            Log.i("ExternalStorage", "Scanned " + path + ":");
                            Log.i("ExternalStorage", "-> uri=" + uri);
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Media Scanner", "Error scanning file: " + e.getMessage());
        }*/
    }

    private void getCurrentUserInfo() {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID", currentId).limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    userInfo = new UserInfo();

                    userInfo = documentSnapshot.toObject(UserInfo.class);
                    userInfo.setDocID(documentSnapshot.getId());


                    isPaidUser = documentSnapshot.getString("isPaidUser");
                    isPaidUserForSatToFarm = documentSnapshot.getString("isPaidUserForSatToFarm");



                    if (!userInfo.getUserProfilePic().equals("")) {
                        Glide.with(MainGraphicActivity.this).load(userInfo.getUserProfilePic()).into(userPic);
                    }else {
                        loadProfilePic(userInfo.getUserName());
                    }

                    if (isPaidUser != null){
                        if (isPaidUser.equals("true")) {
                            shareLock.setVisibility(View.GONE);
                            downloadLock.setVisibility(View.GONE);
                            hello_logo.setVisibility(View.GONE);
                            downloadApp.setVisibility(View.GONE);
                        }
                    }
                    if (isPaidUserForSatToFarm != null){
                        if (isPaidUserForSatToFarm.equals("true")) {
                            shareLock.setVisibility(View.GONE);
                            downloadLock.setVisibility(View.GONE);
                            hello_logo.setVisibility(View.GONE);
                            downloadApp.setVisibility(View.GONE);
                        }
                    }
                    getShopName();

                }

            }
        });
    }
    ShopHolder shopHolder = null;
    private void getShopName() {
        Query query = FirebaseFirestore.getInstance().collection("Shops")
                .whereEqualTo("userDocID",FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                if (queryDocumentSnapshots.getDocuments().size()==0){
                    lay1.setVisibility(View.GONE);
                    setUpUserFrame();
                }

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    shopHolder = documentSnapshot.toObject(ShopHolder.class);
                    shopHolder.setDocID(documentSnapshot.getId());

                    Log.d("getShopName", "getShopName: "+shopHolder.getShopLogo());
                    if (shopHolder != null){
                        setUpShopFrame();
                        lay1.setVisibility(View.VISIBLE);
                    }else {
                        lay1.setVisibility(View.GONE);
                        setUpUserFrame();
                    }

                }

            }
        });
    }

    private void setUpUserFrame() {

        SharedPreferences sharedPreferences = getSharedPreferences("FrameData",MODE_PRIVATE);
        String userAddressTXT = sharedPreferences.getString("userAddress","emp");
        userName.setText(userInfo.getUserName());
        userContact.setText(userInfo.getUserContact());

        if (userInfo.getAddress()  != null){
            userAddress.setText(userInfo.getAddress());
        }else {
            if (userAddressTXT.equals("emp")){
                userAddress.setText("click here to update your address..");
            }else {
                userAddress.setText(userAddressTXT);
            }
        }

        normalFrame.setVisibility(View.VISIBLE);
        businessFrame.setVisibility(View.INVISIBLE);



    }

    private void setUpShopFrame() {
        Glide.with(MainGraphicActivity.this).load(shopHolder.getShopLogo()).into(businessLogo);
        businessName.setText(shopHolder.getShopName());
        businessAddress.setText(shopHolder.getAddress());
        businessContact.setText(shopHolder.getContactNumber());

        businessFrame.setVisibility(View.VISIBLE);
        normalFrame.setVisibility(View.INVISIBLE );



    }

    private void loadProfilePic(String userName) {
        char first = userName.charAt(0);

        switch (first){
            case 'A' :
            case 'a' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_a).into(userPic);
                break;
            case 'B' :
            case 'b' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_b).into(userPic);
                break;
            case 'C' :
            case 'c' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_c).into(userPic);
                break;
            case 'D' :
            case 'd' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_d).into(userPic);
                break;
            case 'E' :
            case 'e' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_e).into(userPic);
                break;
            case 'F' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_f).into(userPic);
                break;
            case 'f' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_f).into(userPic);
                break;
            case 'G' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_g).into(userPic);
                break;
            case 'g' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_g).into(userPic);
                break;
            case 'H' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_h).into(userPic);
                break;
            case 'h' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_h).into(userPic);
                break;
            case 'I' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_i).into(userPic);
                break;
            case 'i' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_i).into(userPic);
                break;
            case 'J' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_j).into(userPic);
                break;
            case 'j' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_j).into(userPic);
                break;

            case 'K' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_k).into(userPic);
                break;
            case 'k' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_k).into(userPic);
                break;
            case 'L' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_l).into(userPic);
                break;
            case 'l' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_l).into(userPic);
                break;
            case 'M' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_m).into(userPic);
                break;
            case 'm' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_m).into(userPic);
                break;
            case 'N' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_n).into(userPic);
                break;
            case 'n' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_n).into(userPic);
                break;
            case 'O' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_o).into(userPic);
                break;
            case 'o' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_o).into(userPic);
                break;
            case 'P' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_p).into(userPic);
                break;
            case 'p' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_p).into(userPic);
                break;
            case 'Q' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_q).into(userPic);
                break;
            case 'q' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_q).into(userPic);
                break;
            case 'R' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_r).into(userPic);
                break;
            case 'r' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_r).into(userPic);
                break;
            case 'S' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_s).into(userPic);
                break;
            case 's' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_s).into(userPic);
                break;
            case 'T' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_t).into(userPic);
                break;
            case 't' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_t).into(userPic);
                break;
            case 'U' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_u).into(userPic);
                break;
            case 'u' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_u).into(userPic);
                break;
            case 'V' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_v).into(userPic);
                break;
            case 'v' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_v).into(userPic);
                break;
            case 'W' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_w).into(userPic);
                break;
            case 'w' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_w).into(userPic);
                break;
            case 'X' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_x).into(userPic);
                break;
            case 'x' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_x).into(userPic);
                break;
            case 'Y' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_y).into(userPic);
                break;
            case 'y' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_y).into(userPic);
                break;
            case 'Z' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_z).into(userPic);
                break;
            case 'z' :
                Glide.with(MainGraphicActivity.this).load(R.drawable.ic_z).into(userPic);
                break;
            default:

                Glide.with(MainGraphicActivity.this).load(R.drawable.profile_1).into(userPic);
                break;
        }

    }

    @Override
    public void onImageClicked(String imageUrl) {
        Glide.with(this).load(imageUrl).into(graphicImage);
    }
}