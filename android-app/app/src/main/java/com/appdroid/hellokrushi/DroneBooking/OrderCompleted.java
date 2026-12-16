package com.appdroid.hellokrushi.DroneBooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;

public class OrderCompleted extends AppCompatActivity {

    Button myOrders;
    TextView home;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_completed);
        home = findViewById(R.id.home);
        myOrders = findViewById(R.id.myOrders);

        myOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OrderCompleted.this,DroneOrders.class));
                finish();
            }
        });

        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent refresh = new Intent(OrderCompleted.this, MainActivity.class);
                refresh.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                refresh.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(refresh);
                finishAffinity();
            }
        });
    }
}