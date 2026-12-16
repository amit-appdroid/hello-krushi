package com.appdroid.hellokrushi.Activities;

import static android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.appdroid.hellokrushi.Adapter.KidAdapter;
import com.appdroid.hellokrushi.Holder.CropHolder;
import com.appdroid.hellokrushi.Holder.KidHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.reactivex.annotations.NonNull;

public class CropDetails extends AppCompatActivity {

    TextView cropName, hawaman, jamin, perniVel,jaminichiTayari, jaati, perniAntar, beejPrakriya, aantarPik, khatVyavasthapan,
            khatFavarni, aantardravya, tanNiyantran, jalSandharan, paniVyavasthapan, vechni, buyProduct;
    LinearLayout pestLayout, hawamanLayout, jaminLayout, perniLayout, tayariLayout, jaatiLayout, antarLayout, beejLayout, aantarPikLayout, khatLayout, favarniLayout,
            annadravyaLayout, tanLayout, jalLayout, paniLayout, vechniLayout;
    LinearLayout pestExpanded, hawamanExpanded, jaminExpanded, perniExpanded, tayariExpanded, jaatiExpanded, antarExpanded, beejExpanded, intercropExpanded, khatExpanded,
            favarniExpanded, annadravyaExpanded, tanExpanded, jalExpanded, paniExpanded, vechniExpanded;
    private boolean isPestVisible = true, isWeatherVisible = true, isJaminVisible = true, isPerniVisible = true, isTayariVisible = true, isJaatiVisible = true,
            isAntarVisible = true, isBeejVisible = true, isAntarPikVisible = true, isKhatVisible = true, isFavarniVisible = true, isMicroVisible = true, isTanVisible = true,
            isJalVisible = true, isPaniVisible = true, isVechaniVisible = true;
    ImageView cropImage, back;
    CropHolder cropHolder;
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    List<KidHolder> list;
    KidAdapter adapter;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_crop_details);

        cropHolder = (CropHolder) getIntent().getSerializableExtra("Crop");

        findIds();
        toggleVisibility(pestLayout, pestExpanded, new boolean[]{isPestVisible});
        toggleVisibility(hawamanLayout, hawamanExpanded, new boolean[]{isWeatherVisible});
        toggleVisibility(jaminLayout, jaminExpanded, new boolean[]{isJaminVisible});
        toggleVisibility(perniLayout, perniExpanded, new boolean[]{isPerniVisible});
        toggleVisibility(tayariLayout, tayariExpanded, new boolean[]{isTayariVisible});
        toggleVisibility(jaatiLayout, jaatiExpanded, new boolean[]{isJaatiVisible});
        toggleVisibility(antarLayout, antarExpanded, new boolean[]{isAntarVisible});
        toggleVisibility(beejLayout, beejExpanded, new boolean[]{isBeejVisible});
        toggleVisibility(aantarPikLayout, intercropExpanded, new boolean[]{isAntarPikVisible});
        toggleVisibility(khatLayout, khatExpanded, new boolean[]{isKhatVisible});
        toggleVisibility(favarniLayout, favarniExpanded, new boolean[]{isFavarniVisible});
        toggleVisibility(annadravyaLayout, annadravyaExpanded, new boolean[]{isMicroVisible});
        toggleVisibility(tanLayout, tanExpanded, new boolean[]{isTanVisible});
        toggleVisibility(jalLayout, jalExpanded, new boolean[]{isJalVisible});
        toggleVisibility(paniLayout, paniExpanded, new boolean[]{isPaniVisible});
        toggleVisibility(vechniLayout, vechniExpanded, new boolean[]{isVechaniVisible});

        buyProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(CropDetails.this, MainActivity.class);
                i.setAction("fromGraphics");
                startActivity(i);
            }
        });
        /*pestLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPestVisible) {
                    pestExpanded.setVisibility(View.GONE);
                } else {
                    pestExpanded.setVisibility(View.VISIBLE);
                }
                isPestVisible = !isPestVisible;
            }
        });
        hawamanLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isWeatherVisible) {
                    hawamanExpanded.setVisibility(View.GONE);
                } else {
                    hawamanExpanded.setVisibility(View.VISIBLE);
                }
                isWeatherVisible = !isWeatherVisible;
            }
        });
        jaminLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isJaminVisible) {
                    jaminExpanded.setVisibility(View.GONE);
                } else {
                    jaminExpanded.setVisibility(View.VISIBLE);
                }
                isJaminVisible = !isJaminVisible;
            }
        });
        perniLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPerniVisible) {
                    perniExpanded.setVisibility(View.GONE);
                } else {
                    perniExpanded.setVisibility(View.VISIBLE);
                }
                isPerniVisible = !isPerniVisible;
            }
        });
        tayariLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isTayariVisible) {
                    tayariExpanded.setVisibility(View.GONE);
                } else {
                    tayariExpanded.setVisibility(View.VISIBLE);
                }
                isTayariVisible = !isTayariVisible;
            }
        });
        jaatiLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isJaatiVisible) {
                    jaatiExpanded.setVisibility(View.GONE);
                } else {
                    jaatiExpanded.setVisibility(View.VISIBLE);
                }
                isJaatiVisible = !isJaatiVisible;
            }
        });
        antarLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAntarVisible) {
                    antarExpanded.setVisibility(View.GONE);
                } else {
                    antarExpanded.setVisibility(View.VISIBLE);
                }
                isAntarVisible = !isAntarVisible;
            }
        });
        beejLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isBeejVisible) {
                    beejExpanded.setVisibility(View.GONE);
                } else {
                    beejExpanded.setVisibility(View.VISIBLE);
                }
                isBeejVisible = !isBeejVisible;
            }
        });
        aantarPikLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAntarPikVisible) {
                    intercropExpanded.setVisibility(View.GONE);
                } else {
                    intercropExpanded.setVisibility(View.VISIBLE);
                }
                isAntarPikVisible = !isAntarPikVisible;
            }
        });
        khatLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isKhatVisible) {
                    khatExpanded.setVisibility(View.GONE);
                } else {
                    khatExpanded.setVisibility(View.VISIBLE);
                }
                isKhatVisible = !isKhatVisible;
            }
        });
        favarniLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFavarniVisible) {
                    favarniExpanded.setVisibility(View.GONE);
                } else {
                    favarniExpanded.setVisibility(View.VISIBLE);
                }
                isFavarniVisible = !isFavarniVisible;
            }
        });
        annadravyaLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isMicroVisible) {
                    annadravyaExpanded.setVisibility(View.GONE);
                } else {
                    annadravyaExpanded.setVisibility(View.VISIBLE);
                }
                isMicroVisible = !isMicroVisible;
            }
        });
        tanLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isTanVisible) {
                    tanExpanded.setVisibility(View.GONE);
                } else {
                    tanExpanded.setVisibility(View.VISIBLE);
                }
                isTanVisible = !isTanVisible;
            }
        });
        jalLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isJalVisible) {
                    jalExpanded.setVisibility(View.GONE);
                } else {
                    jalExpanded.setVisibility(View.VISIBLE);
                }
                isJalVisible = !isJalVisible;
            }
        });
        paniLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPaniVisible) {
                    paniExpanded.setVisibility(View.GONE);
                } else {
                    paniExpanded.setVisibility(View.VISIBLE);
                }
                isPaniVisible = !isPaniVisible;
            }
        });
        vechniLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isVechaniVisible) {
                    vechniExpanded.setVisibility(View.GONE);
                } else {
                    vechniExpanded.setVisibility(View.VISIBLE);
                }
                isVechaniVisible = !isVechaniVisible;
            }
        });
*/
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void toggleVisibility(View layout, final View expandedView, final boolean[] isVisible) {
        layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isVisible[0]) {
                    expandedView.setVisibility(View.GONE);
                } else {
                    expandedView.setVisibility(View.VISIBLE);
                }
                isVisible[0] = !isVisible[0];
            }
        });
    }

    private void findIds() {
        back = findViewById(R.id.back);
        cropName = findViewById(R.id.cropName);
        cropImage = findViewById(R.id.cropImage);
        hawaman = findViewById(R.id.hawaman);
        jamin = findViewById(R.id.jamin);
        perniVel = findViewById(R.id.perniVel);
        jaminichiTayari = findViewById(R.id.jaminichiTayari);
        jaati = findViewById(R.id.jaati);
        perniAntar = findViewById(R.id.perniAntar);
        beejPrakriya = findViewById(R.id.beejPrakriya);
        aantarPik = findViewById(R.id.aantarPik);
        khatVyavasthapan = findViewById(R.id.kharVyavasthapan);
        khatFavarni = findViewById(R.id.khatachiFavarni);
        aantardravya = findViewById(R.id.annadravya);
        tanNiyantran = findViewById(R.id.tanNiyantran);
        jalSandharan = findViewById(R.id.jalSandharan);
        paniVyavasthapan = findViewById(R.id.paniVyavasthpan);
        vechni = findViewById(R.id.vechni);
        buyProduct = findViewById(R.id.buyProduct);

        pestLayout = findViewById(R.id.pestLayout);
        hawamanLayout = findViewById(R.id.hawamanLayout);
        jaminLayout = findViewById(R.id.jaminLayout);
        perniLayout = findViewById(R.id.perniLayout);
        tayariLayout = findViewById(R.id.tayariLayout);
        jaatiLayout = findViewById(R.id.jaatiLayout);
        antarLayout = findViewById(R.id.antarLayout);
        beejLayout = findViewById(R.id.beejLayout);
        aantarPikLayout = findViewById(R.id.aantarPikLayout);
        khatLayout = findViewById(R.id.khatLayout);
        favarniLayout = findViewById(R.id.favarniLayout);
        annadravyaLayout = findViewById(R.id.annadravyaLayout);
        tanLayout = findViewById(R.id.tanLayout);
        jalLayout = findViewById(R.id.jalLayout);
        paniLayout = findViewById(R.id.paniLayout);
        vechniLayout = findViewById(R.id.vechniLayout);

        pestExpanded = findViewById(R.id.pestExpanded);
        hawamanExpanded = findViewById(R.id.weatherExpanded);
        jaminExpanded = findViewById(R.id.jaminExpanded);
        perniExpanded = findViewById(R.id.perniExpanded);
        tayariExpanded = findViewById(R.id.tayariExpanded);
        jaatiExpanded = findViewById(R.id.jaatiExpanded);
        antarExpanded = findViewById(R.id.antarExpanded);
        beejExpanded = findViewById(R.id.beejExpanded);
        intercropExpanded = findViewById(R.id.intercropExpanded);
        khatExpanded = findViewById(R.id.khatExpanded);
        favarniExpanded = findViewById(R.id.favarniExpanded);
        annadravyaExpanded = findViewById(R.id.annadravyaExpanded);
        tanExpanded = findViewById(R.id.tanExpanded);
        jalExpanded = findViewById(R.id.sandharanExpanded);
        paniExpanded = findViewById(R.id.waterExpanded);
        vechniExpanded = findViewById(R.id.vechaniExpanded);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        list = new ArrayList<>();
        manager = new LinearLayoutManager(CropDetails.this);
        manager.setOrientation(RecyclerView.HORIZONTAL);
        recyclerView.setLayoutManager(manager);

        setData();
    }

    private void setData() {
        cropName.setText(cropHolder.getCropName());
        Glide.with(CropDetails.this).load(cropHolder.getCropImage()).into(cropImage);

        hawaman.setText(cropHolder.getHavaman());
        jamin.setText(cropHolder.getJamin());
        perniVel.setText(cropHolder.getPerniVel());
        jaminichiTayari.setText(cropHolder.getJaminichiTayari());
        jaati.setText(cropHolder.getJaati());
        perniAntar.setText(cropHolder.getPerniAntar());
        beejPrakriya.setText(cropHolder.getBeejPrakriya());
        aantarPik.setText(cropHolder.getAantarPik());
        khatVyavasthapan.setText(cropHolder.getKhatVyavasthan());
        khatFavarni.setText(cropHolder.getKhatFavarani());
        aantardravya.setText(cropHolder.getAnnadravya());
        tanNiyantran.setText(cropHolder.getTanNiyantran());
        jalSandharan.setText(cropHolder.getJalSandharan());
        paniVyavasthapan.setText(cropHolder.getPaniVyavasthapan());
        vechni.setText(cropHolder.getVechni());

        getKid();
    }

    private void getKid() {
        Query query = FirebaseFirestore.getInstance().collection("CropManagement").document(cropHolder.getDocId()).collection("PestManagment");
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {

                    KidHolder kidHolder = snapshot.toObject(KidHolder.class);
                    Log.d("TAGggggggg", "Yojna ID: " + snapshot.getId());
//                    Log.d("TAGGGGGGGGGGGGGGGG", "title: " + pikHolder.getTitle());
//                    Log.d("TAGGGGGGGGGGGGGGGG", "applyLink: "+  snapshot.getString("applyLink"));
                    list.add(kidHolder);
                }

                Log.d("cvhsadhfjsahdf", "onSuccess: "+list.size());
                adapter = new KidAdapter(CropDetails.this, list);
                recyclerView.setAdapter(adapter);
                adapter.notifyDataSetChanged();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: " + e);
            }
        });
    }
}