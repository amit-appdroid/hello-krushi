package com.appdroid.hellokrushi.Activities;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Adapter.HotSearchListAdepter;
import com.appdroid.hellokrushi.Adapter.HotSearchListForOutsideAdepter;
import com.appdroid.hellokrushi.Adapter.SearchListAdepter;
import com.appdroid.hellokrushi.Adapter.YojnaAdapter;
import com.appdroid.hellokrushi.Holder.HotSearchHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.YojnaHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.SearchQueryRoomHolder;
import com.appdroid.hellokrushi.room.UserPostsRoomDatabase;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import uk.co.mgbramwell.geofire.android.GeoFire;
import uk.co.mgbramwell.geofire.android.model.BoundingBox;
import uk.co.mgbramwell.geofire.android.model.Distance;
import uk.co.mgbramwell.geofire.android.model.DistanceUnit;
import uk.co.mgbramwell.geofire.android.model.QueryLocation;
import uk.co.mgbramwell.geofire.android.query.GeoFireQuery;
import uk.co.mgbramwell.geofire.android.utils.BoundingBoxUtils;

public class YojnaActivity extends AppCompatActivity {

    private static final String TAG = "YojnaActivity";
    RecyclerView recyclerView;
    LinearLayoutManager manager;
    ImageView back;

    static List<YojnaHolder> list;
    static YojnaAdapter adapter;

    static RelativeLayout progress_layout;
    TextView searchBar;
    AlertDialog.Builder builder;
    RelativeLayout searchLayout;
    public static AlertDialog alertDialog;

    RecyclerView recyclerViewForSearch;
    List<SearchQueryRoomHolder> searchQueryRoomHolders;
    SearchListAdepter searchListAdepter;
    public static int previoustotal= 0;
    RelativeLayout noSearchHistory;

    RecyclerView hotSearchRecyclerView;
    TextView tetxt;

    public static Boolean isScrollingForNew = true;
    int page =1;
    int currentItems, totalItems,scrollOutItems;
    boolean nowFistTimeScrolling = true;
    LottieAnimationView progressBar;
    private static boolean executedFromSearch = false;
    static DocumentSnapshot lastVisible;
    private boolean isLastItemReached = false;
    static String searchQuery;

    static Chip searchChip;
    ImageView search_voice_btn;

    ActivityResultLauncher<Intent> someActivityResultLauncher ;

    static RecyclerView recyclerViewForHotSearchOutside;
    HotSearchListForOutsideAdepter hotSearchListForOutsideAdepter;
    List<HotSearchHolder> hotSearchHolderListForOutSide;



    List<HotSearchHolder> hotSearchHolderList;
    HotSearchListAdepter hotSearchListAdepter;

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

        setContentView(R.layout.activity_yojna);


        recyclerViewForHotSearchOutside = findViewById(R.id.hotSearchRecyclerView);
        recyclerViewForHotSearchOutside.hasFixedSize();
        recyclerViewForHotSearchOutside.setLayoutManager(new LinearLayoutManager(YojnaActivity.this,LinearLayoutManager.HORIZONTAL,false));
        hotSearchHolderListForOutSide = new ArrayList<>();

        hotSearchListForOutsideAdepter = new HotSearchListForOutsideAdepter(YojnaActivity.this,hotSearchHolderListForOutSide);


        Rect displayRectangle = new Rect();
        Window window = YojnaActivity.this.getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        builder = new AlertDialog.Builder(YojnaActivity.this,R.style.CustomAlertDialog);

        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(YojnaActivity.this).inflate(R.layout.full_screen_search_dialog, viewGroup, false);
        dialogView.setMinimumWidth((int)(displayRectangle.width() * 1f));
        dialogView.setMinimumHeight((int)(displayRectangle.height() * 1f));
        builder.setView(dialogView);
        noSearchHistory = dialogView.findViewById(R.id.noSearchHistory);
        alertDialog = builder.create();
        tetxt = dialogView.findViewById(R.id.tetxt);


        hotSearchRecyclerView = dialogView.findViewById(R.id.hotSearchRecyclerView);
        hotSearchRecyclerView.hasFixedSize();
        hotSearchRecyclerView.setLayoutManager(new LinearLayoutManager(YojnaActivity.this,LinearLayoutManager.HORIZONTAL,false));
        hotSearchHolderList  = new ArrayList<>();
        hotSearchListAdepter = new HotSearchListAdepter(YojnaActivity.this,hotSearchHolderList);




        searchLayout = findViewById(R.id.searchLayout);
        searchQueryRoomHolders = new ArrayList<>();

        recyclerViewForSearch = dialogView.findViewById(R.id.recentSearchRecyclerView);
        recyclerViewForSearch.hasFixedSize();
        recyclerViewForSearch.setLayoutManager(new LinearLayoutManager(YojnaActivity.this));

        searchChip = findViewById(R.id.searchChip);

        recyclerView = findViewById(R.id.yojnaRecyclerView);
        recyclerView.hasFixedSize();
        list = new ArrayList<>();
        manager = new LinearLayoutManager(YojnaActivity.this);
        recyclerView.setLayoutManager(manager);
        searchBar = findViewById(R.id.searchBar);

        progress_layout = findViewById(R.id.progress_layout);
        back = findViewById(R.id.back);
        progressBar = findViewById(R.id.progressBar);

        searchListAdepter = new SearchListAdepter(YojnaActivity.this,searchQueryRoomHolders,"fromYojna");

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (searchChip.getVisibility() == View.VISIBLE){
                    recyclerViewForHotSearchOutside.setVisibility(View.VISIBLE);
                    searchChip.setVisibility(View.GONE);
                }else {
                    onBackPressed();
                }

            }
        });

        search_voice_btn = findViewById(R.id.search_voice_btn);
        getScheme();

        searchChip.setOnCloseIconClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                list.clear();
                executedFromSearch = false;
                previoustotal = 0;
                searchChip.setVisibility(View.GONE);
                recyclerViewForHotSearchOutside.setVisibility(View.VISIBLE);
                getScheme();
            }
        });


        searchLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ImageView back;

                TextView clearHistory;

                back = dialogView.findViewById(R.id.back);
                searchBar = dialogView.findViewById(R.id.searchQuery);

                clearHistory = dialogView.findViewById(R.id.clearHistory);

                getSearchHistory(recyclerViewForSearch);

                getHotSearchCall(hotSearchRecyclerView);

                searchBar.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        searchListAdepter.getFilter().filter(charSequence.toString());

                    }

                    @Override
                    public void afterTextChanged(Editable editable) {

                    }
                });

                searchBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                    @Override
                    public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                            //    Toast.makeText(MainActivity.this, ""+searchBar.getText().toString(), Toast.LENGTH_SHORT).show();

                            performActionForSearch(searchBar.getText().toString());
                            searchBar.setText("");
                            return true;
                        }
                        return false;
                    }
                });

                back.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                    }
                });

                clearHistory.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                UserPostsRoomDatabase.getInstance(YojnaActivity.this).postsDao().clearAllHistory();
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        searchListAdepter.notifyItemRangeRemoved(0,searchQueryRoomHolders.size());
                                        searchQueryRoomHolders.clear();

                                        try {
                                            SearchListAdepter.searchListAll.clear();
                                        }catch (Exception e) {

                                        }

                                         noSearchHistory.setVisibility(View.VISIBLE);
                                    }
                                });

                            }
                        }).start();
                    }
                });

                alertDialog.show();

            }
        });


        search_voice_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getSpeechInput();
            }
        });


        someActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            // There are no request codes
                            Intent data = result.getData();
                            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                            // searchBar.setText(result.get(0));
                            //  uploadSearchQuery(result.get(0));

                            performActionForSearch(results.get(0));
                            //      searchBar.setText("");
                        }
                    }
                });



        recyclerView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL){
                    //   isScrolling = true;
                }

            }
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                currentItems = manager.getChildCount();
                totalItems = manager.getItemCount();
                scrollOutItems = manager.findFirstVisibleItemPosition();

                Log.d("appdroidssssssssss", isScrollingForNew+"current itek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems +" is scro "+isScrollingForNew +" previas totoal "+previoustotal);
                if (isScrollingForNew) {
                    if (totalItems > previoustotal) {

                        previoustotal = totalItems;
                        page++;

                        isScrollingForNew = false;

                    }

                }

                if (!isScrollingForNew && (currentItems+scrollOutItems) == totalItems){

                    Log.d("currentItem", "onScrolled: "+currentItems);
                    Log.d("scrollOutItems", "onScrolled: "+scrollOutItems);
                    Log.d("totalItems", "onScrolled: "+totalItems);

                    isScrollingForNew = true;
                    progressBar.setVisibility(View.VISIBLE);



                    Log.d("firstTimeAAAAAAAAAAAA", "firstTime "+nowFistTimeScrolling);

                    if (nowFistTimeScrolling){
                        Log.d("AAAFSCSF", "onScrolled:sagggg  scroll firstTime executedFromSearch : "+executedFromSearch);

                        Query nextQuery=null;

                        if (executedFromSearch){
                            nextQuery = FirebaseFirestore.getInstance().collection("Yojna").orderBy("date", Query.Direction.DESCENDING).whereArrayContains("keywords",searchQuery.toLowerCase(Locale.ROOT)).startAfter(lastVisible).limit(7);
                        }else{
                            nextQuery = FirebaseFirestore.getInstance().collection("Yojna").orderBy("date", Query.Direction.DESCENDING).startAfter(lastVisible).limit(7);
                        }

                        getNextData(nextQuery);
                    }

                }

                }


        });

        getHotSearchForOutside();

    }


    private void getHotSearchCall(RecyclerView recyclerViewForSearch) {

        hotSearchHolderList.clear();

        Query query = FirebaseFirestore.getInstance().collection("HotSearch")
                .whereEqualTo("category","Yojna")
                .whereEqualTo("whereToShow","inside");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {

                    HotSearchHolder hotSearchHolder = documentSnapshot.toObject(HotSearchHolder.class);
                    hotSearchHolderList.add(hotSearchHolder);

                }
                recyclerViewForSearch.setAdapter(hotSearchListAdepter);
                hotSearchListAdepter.notifyDataSetChanged();

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
            }
        });

    }


    private void getHotSearchForOutside() {


        hotSearchHolderListForOutSide.clear();

        Query query = FirebaseFirestore.getInstance().collection("HotSearch").whereEqualTo("category","Yojna").whereEqualTo("whereToShow","outside");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {

                    HotSearchHolder hotSearchHolder = documentSnapshot.toObject(HotSearchHolder.class);
                    hotSearchHolderListForOutSide.add(hotSearchHolder);

                }
                recyclerViewForHotSearchOutside.setAdapter(hotSearchListForOutsideAdepter);
                hotSearchListForOutsideAdepter.notifyDataSetChanged();

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
            }
        });

    }


    public void getSpeechInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN");
        if (intent.resolveActivity(YojnaActivity.this.getPackageManager()) != null) {
            someActivityResultLauncher.launch(intent);
        } else {
            Toast.makeText(YojnaActivity.this, "Your Device Don't Support Speech Input", Toast.LENGTH_SHORT).show();
        }
    }

    private void getNextData(Query nextQuery) {

        if (nextQuery != null){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    nextQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot value) {
                            if (value.getDocuments() != null){



                                for (DocumentSnapshot document : value.getDocuments()) {

                                    YojnaHolder postHolder = document.toObject(YojnaHolder.class);
                                    postHolder.setDocID(document.getId());
                                    list.add(postHolder);
                                }

                                if (value.getDocuments().size() != 0){

                                    lastVisible = value.getDocuments().get(value.getDocuments().size() - 1);
                                    if (value.getDocuments().size() < 7) {
                                        isLastItemReached = true;
                                    }
                                }else {
                                    Log.d("lastvisible", "onComplete: post samplya "+value.getDocuments().size());
                                }

                                adapter.notifyDataSetChanged();
                                progressBar.setVisibility(View.GONE);
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {

                        }
                    });


                }
            },1000);
        }
    }

    private void getSearchHistory(RecyclerView recyclerView) {

        Thread  thread  = new Thread(new Runnable() {
            @Override
            public void run() {
                List<SearchQueryRoomHolder> RoomHolders = UserPostsRoomDatabase.getInstance(YojnaActivity.this)
                        .postsDao()
                        .getAllSearchHistory();
                Collections.reverse(RoomHolders);

                searchQueryRoomHolders.clear();

                searchQueryRoomHolders.addAll(RoomHolders);

                runOnUiThread(new Runnable() {

                    @Override
                    public void run() {
                        recyclerView.setAdapter(searchListAdepter);

                        if (searchQueryRoomHolders.size()==0){
                            noSearchHistory.setVisibility(View.VISIBLE);
                        }else {
                              noSearchHistory.setVisibility(View.GONE);
                        }
                    }
                });

                searchListAdepter.notifyDataSetChanged();
            }
        });
        thread.start();
    }

    private void performActionForSearch(String query) {

        SearchQueryRoomHolder searchHolder = new SearchQueryRoomHolder();
        searchHolder.setQuery(query);

        InsertTask insertTask = new InsertTask();
        insertTask.execute(searchHolder);
        alertDialog.dismiss();

        gettingDataFromSearch(query);

    }

    public static void gettingDataFromSearch(String key) {

        recyclerViewForHotSearchOutside.setVisibility(View.GONE);


        searchChip.setVisibility(View.VISIBLE);
        searchChip.setText("शोध :"+key);

        executedFromSearch = true;
        list.clear();
        searchQuery = key;

        Query query = FirebaseFirestore.getInstance().collection("Yojna").orderBy("date", Query.Direction.DESCENDING)
                .whereArrayContains("keywords",key.toLowerCase(Locale.ROOT)).limit(7);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {

                    YojnaHolder postHolder = snapshot.toObject(YojnaHolder.class);
                    postHolder.setDocID(snapshot.getId());
                    list.add(postHolder);
                }

                Log.d("cvhsadhfjsahdf", "onSuccess: "+list.size());
                progress_layout.setVisibility(View.GONE);
                adapter.notifyDataSetChanged();

                if (queryDocumentSnapshots.getDocuments().size()>0){
                    lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                }
            }
        });
    }

    public class InsertTask extends AsyncTask<SearchQueryRoomHolder,Void,Void> {
        @Override
        protected Void doInBackground(SearchQueryRoomHolder... search) {
            UserPostsRoomDatabase.getInstance(YojnaActivity.this)
                    .postsDao()
                    .insertSearch(search[0]);

            return null;
        }
    }

    private void getScheme() {
        progress_layout.setVisibility(View.VISIBLE);
        Query query = FirebaseFirestore.getInstance().collection("Yojna").orderBy("date", Query.Direction.DESCENDING).limit(7);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {

                    YojnaHolder postHolder = snapshot.toObject(YojnaHolder.class);
                    postHolder.setDocID(snapshot.getId());
                    list.add(postHolder);
                }

                Log.d("cvhsadhfjsahdf", "onSuccess: "+list.size());
                progress_layout.setVisibility(View.GONE);
                adapter = new YojnaAdapter(YojnaActivity.this, list);
                recyclerView.setAdapter(adapter);
                adapter.notifyDataSetChanged();

                if (queryDocumentSnapshots.getDocuments().size()>0){
                    lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: " + e);
            }
        });

    }

    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(YojnaActivity.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            super.onBackPressed();
        }

    }
}