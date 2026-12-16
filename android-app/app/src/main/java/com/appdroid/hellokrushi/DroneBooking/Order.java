package com.appdroid.hellokrushi.DroneBooking;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.CropAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropHolderSat;
import com.appdroid.hellokrushi.satelliteFunctions.SelectFarmDetails;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Order extends AppCompatActivity implements CropAdapter.OnCropClickListener {

    private Toolbar toolbar;
    private RelativeLayout backLayout;
    private ImageView back;
    private TextView title;
    private LinearLayout progressLayout;
    private TextView orderText;
    private TextView confirmationText;
    private TextView paymentText;
    private NestedScrollView nestedScrollView;
    private EditText inputFarmArea, orderName;
    private TextView cropName;
    private Button btnNext;

    AlertDialog.Builder builder;
    public static AlertDialog alertDialog;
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

    String localeName;
    private CropHolderSat selectedCrop;
    DroneInfoHolder droneInfoHolder;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang", MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang", "mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_order);

        droneInfoHolder = (DroneInfoHolder) getIntent().getSerializableExtra("all");


        back = findViewById(R.id.back);
        title = findViewById(R.id.title);

        inputFarmArea = findViewById(R.id.inputFarmArea);
        orderName = findViewById(R.id.orderName);
        cropName = findViewById(R.id.cropName);
        btnNext = findViewById(R.id.btnNext);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validateFields();
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        cropName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCropSelectionDialog();
            }
        });
    }

    RecyclerView recyclerViewMainCategory;

    private void showCropSelectionDialog() {
        Rect displayRectangle = new Rect();
        Window window = Order.this.getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(Order.this).inflate(R.layout.activity_select_crop, viewGroup, false);
        dialogView.setMinimumWidth((int)(displayRectangle.width() * 1f));
        dialogView.setMinimumHeight((int)(displayRectangle.height() * 1f));

        recyclerViewMainCategory = dialogView.findViewById(R.id.recyclerViewMainCategory);
        Button nextButton = dialogView.findViewById(R.id.next);
        ImageView back = dialogView.findViewById(R.id.back);



        recyclerViewMainCategory.setLayoutManager(new GridLayoutManager(this, 3));
        List<CropHolderSat> cropList = new ArrayList<>();
        CropAdapter cropAdapter = new CropAdapter(cropList, this);
        recyclerViewMainCategory.setAdapter(cropAdapter);
        recyclerViewMainCategory.setHasFixedSize(true);
        loadCropsFromFirestore(cropList, cropAdapter);



        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });
        dialogBuilder.setView(dialogView);

        alertDialog = dialogBuilder.create();

        nextButton.setOnClickListener(v -> {
            if (selectedCrop != null) {
                cropName.setText(selectedCrop.getEnglish());
                alertDialog.dismiss();
            } else {
                Toast.makeText(Order.this, "Please select a crop", Toast.LENGTH_SHORT).show();
            }
        });

        alertDialog.show();
    }

    @Override
    public void onCropClick(CropHolderSat crop, int position) {
        selectedCrop = crop;
        ((CropAdapter) recyclerViewMainCategory.getAdapter()).setCurrentPosition(position);
    }

    private void loadCropsFromFirestore(List<CropHolderSat> cropList, CropAdapter cropAdapter) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Crops").orderBy("sr", Query.Direction.ASCENDING).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    CropHolderSat crop = document.toObject(CropHolderSat.class);
                    cropList.add(crop);
                }
                cropAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Failed to load crops", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isValidArea(String area) {
        // Implement your validation logic here
        // For example, check if the area is a number and greater than a minimum size
        try {
            double farmArea = Double.parseDouble(area);
            return farmArea >= 1; // assuming 1 acre is the minimum required
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void validateFields() {
        String farmArea = inputFarmArea.getText().toString().trim();
        String name = orderName.getText().toString().trim();
        String crop = cropName.getText().toString().trim();

        if (farmArea.isEmpty()) {
            inputFarmArea.setError(getString(R.string.please_enter_farm_area));
            inputFarmArea.requestFocus();
            return;
        }

        if (!isValidArea(farmArea)) {
            inputFarmArea.setError(getString(R.string.please_enter_a_valid_farm_area));
            inputFarmArea.requestFocus();
            return;
        }

        if (name.isEmpty()) {
            orderName.setError(getString(R.string.please_enter_name));
            orderName.requestFocus();
            return;
        }

        if (crop.isEmpty()) {
            cropName.setError(getString(R.string.please_select_crop));
            cropName.requestFocus();
            return;
        }

        // If all fields are valid, proceed with the next steps
        proceedWithBooking(farmArea, name, crop);
    }

    private void proceedWithBooking(String farmArea, String name, String crop) {

        Intent intent = new Intent(Order.this, ConfirmationActivity.class);
        intent.putExtra("area",farmArea);
        intent.putExtra("name",name);
        intent.putExtra("crop",crop);
        intent.putExtra("all",droneInfoHolder);
        startActivity(intent);
    }
}
