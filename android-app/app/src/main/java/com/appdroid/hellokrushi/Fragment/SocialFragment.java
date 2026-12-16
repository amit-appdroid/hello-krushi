package com.appdroid.hellokrushi.Fragment;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Activities.CropActivity;
import com.appdroid.hellokrushi.Activities.UploadPost;
import com.appdroid.hellokrushi.Adapter.PostShowingAdapter;
import com.appdroid.hellokrushi.Holder.PostHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SocialFragment extends Fragment {

    private static final String TAG = "SocialFragment";
    ImageView addPostLayout;
    //EditText addPost;
    Uri filePathUri = null;
    public static RecyclerView recyclerView;
    LinearLayoutManager manager;
    List<PostHolder> postOptions;
    PostShowingAdapter adapter;

    SwipeRefreshLayout swipeRefreshLayout;

    ActivityResultLauncher<String> launcher;

//----------------------pagination ------------->

    public static Boolean isScrollingForNew = true;
    public static int previoustotal= 0;
    int page =1;
    int currentItems, totalItems,scrollOutItems;
    boolean nowFistTimeScrolling = true;

    LottieAnimationView progressBarBottom,progressBar;

    Query nextQuery,searchNextQuery;
    private boolean isLastItemReached = false;
    DocumentSnapshot lastVisible;
    int limit = 5;
    //----------------------------end------------------->

    SharedPreferences sharedPreferences;
    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        View view = inflater.inflate(R.layout.fragment_social, container, false);

        addPostLayout = view.findViewById(R.id.addPhoto);
        //addPost = view.findViewById(R.id.addPost);
        progressBar = view.findViewById(R.id.progressBar);
        recyclerView = view.findViewById(R.id.postShowingRecyclerView);
        swipeRefreshLayout = view.findViewById(R.id.refreshPostLayout);
        postOptions = new ArrayList<>();
        manager = new LinearLayoutManager(getContext());
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(manager);
        adapter = new PostShowingAdapter(postOptions, getContext(),getActivity(),"fromSocialFragment");
        recyclerView.setAdapter(adapter);

        previoustotal = 0;

        progressBarBottom = view.findViewById(R.id.progressBarBottom);

        //((SimpleItemAnimator) recyclerView.getItemAnimator()).setSupportsChangeAnimations(false);

        launcher = registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
            @Override
            public void onActivityResult(Uri result) {
                startCrop(result);
            }
        });

        addPostLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(getContext(),UploadPost.class);
                startActivity(intent);

            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                Fragment selectedFragment = null;
                selectedFragment = new SocialFragment();
                getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.container, selectedFragment).commit();
            }
        });

//--------------------------------------------------------- pagination------------------------------>>>>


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
                    progressBarBottom.setVisibility(View.VISIBLE);

                    Log.d(TAG, "onScrolled:sagggg  scroll firstTime "+nowFistTimeScrolling);

                    if (nowFistTimeScrolling){
                        Log.d("AAAFSCSF", "onScrolled:sagggg  scroll firstTime");


                            nextQuery = FirebaseFirestore.getInstance().collection("postFeedData")
                                    .orderBy("date", Query.Direction.DESCENDING)
                                    .startAfter(lastVisible).limit(limit);
                             featchData(nextQuery);

                    }

                }

            }
        });


        loadPost();

        return  view;
    }

    public void featchData(Query nextQuery){

        Log.d(TAG, "featchData: call");

        if (nextQuery != null){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    nextQuery.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> t) {
                            if (t.isSuccessful()) {
                                for (DocumentSnapshot d : t.getResult()) {
                                    PostHolder postHolder = d.toObject(PostHolder.class);
                                    postHolder.setPostId(d.getId());
                                    postOptions.add(postHolder);
                                }

                                progressBarBottom.setVisibility(View.GONE);
                                if (t.getResult().size() != 0){
                                    Log.d("lastvisible", "onComplete: post samplya "+t.getResult().size());
                                    lastVisible = t.getResult().getDocuments().get(t.getResult().size() - 1);
                                    if (t.getResult().size() < limit) {
                                        isLastItemReached = true;
                                    }
                                }else {
                                    Log.d("lastvisible", "onComplete: post samplya "+t.getResult().size());
                                }
                                adapter.notifyDataSetChanged();
                                progressBarBottom.setVisibility(View.GONE);


                            }else {

                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d("DDDDDDDDDDDDDDDDAAAAAAA", "onFailure: "+e.getLocalizedMessage());
                        }
                    });

                }
            },1000);
        }

    }

    private void loadPost() {
        progressBar.setVisibility(View.VISIBLE);
        Query query = FirebaseFirestore.getInstance().collection("postFeedData")
                .orderBy("date", Query.Direction.DESCENDING).limit(limit);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot  : queryDocumentSnapshots.getDocuments()){
                    PostHolder postHolder = snapshot.toObject(PostHolder.class);
                    postHolder.setPostId(snapshot.getId());
                    postOptions.add(postHolder);
                }
                progressBar.setVisibility(View.GONE);
                adapter.notifyDataSetChanged();
                if (queryDocumentSnapshots.getDocuments().size()>0){
                    lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: "+e);
            }
        });

    }

    private void startCrop(Uri imageUri) {
        String desctinationFileNAme = imageUri.getLastPathSegment()+".jpg";
        UCrop uCrop = UCrop.of(imageUri, Uri.fromFile(new File(getContext().getCacheDir(), desctinationFileNAme)));
        uCrop.withAspectRatio(1,1);
        uCrop.withMaxResultSize(450,450);

        filePathUri = UCrop.getOutput(uCrop.getIntent(getContext()));
        if (filePathUri != null){
            Intent intent = new Intent(getContext(), UploadPost.class);
            intent.putExtra("filePath", filePathUri.toString());
            startActivity(intent);
        }

        uCrop.start(getActivity());
    }

    public static void refreshPage(FragmentActivity context){
        Fragment selectedFragment = null;
        selectedFragment = new SocialFragment();

        context.getSupportFragmentManager().beginTransaction().replace(R.id.container, selectedFragment).commit();

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1){
            if (resultCode == RESULT_OK)
            {
                filePathUri = data.getData();
                //Log.d("TAG", "onCreateView: filePath "+filePathUri);
                if (filePathUri != null) {
                    // Log.d("TAG", "onCreateView: insideIf");
                    Intent intent = new Intent(getContext(), UploadPost.class);
                    intent.putExtra("filePath", filePathUri.toString());
                    startActivity(intent);
                }

            }else if (resultCode == 1) {

            }
        }
    }
}