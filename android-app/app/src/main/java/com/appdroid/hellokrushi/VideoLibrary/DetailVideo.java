package com.appdroid.hellokrushi.VideoLibrary;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.PictureInPictureParams;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.Rational;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

import at.blogc.android.views.ExpandableTextView;

public class DetailVideo extends AppCompatActivity {

    private static final String TAG = "CourseDetailAAA";

    VideoHolder videoHolder;
    public static TextView courseTitle;
    ExpandableTextView courseDescription;
    TextView readMore, courseName;
    List<VideoHolder> list;
    RecyclerView recyclerView;
    VideoAdepter videoAdepter;

    public static Boolean isScrolling = true;
    public  int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    LinearLayoutManager manager;
    DocumentSnapshot lastVisible;
    static NestedScrollView nestedScrollView;

    static YouTubePlayer mYouTubePlayer;

    public static YouTubePlayerView youTubePlayerView;
    ImageView fullScreenBTNOut,pip_modeOut, back;
    RelativeLayout toolbar;
    boolean fullscreen = false;
    boolean inPipMode = false;


    PictureInPictureParams.Builder builder;
    LottieAnimationView loadingAnim;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_video);

        back = findViewById(R.id.back);
        courseName = findViewById(R.id.courseName);

        loadingAnim = findViewById(R.id.loadingAnim);
        courseTitle = findViewById(R.id.courseTitle);
        courseDescription = findViewById(R.id.courseDescription);
        readMore = findViewById(R.id.readMore);
        youTubePlayerView = findViewById(R.id.youtube_player_view);
        isScrolling = true;
        previoustotal = 0;

        list = new ArrayList<>();
        toolbar = findViewById(R.id.toolbar);
        nestedScrollView = findViewById(R.id.nestedScrollView);
        videoHolder  = (VideoHolder) getIntent().getSerializableExtra("all");


        courseTitle.setText(videoHolder.getTitle());
        courseDescription.setText(videoHolder.getDescription());

        recyclerView = findViewById(R.id.chaptersRecyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setNestedScrollingEnabled(false);
        manager = new LinearLayoutManager(this);

        recyclerView.setLayoutManager(manager);

        videoAdepter = new VideoAdepter(DetailVideo.this,list);
        recyclerView.setAdapter(videoAdepter);
        fullScreenBTNOut = findViewById(R.id.fullScreenBTNOut);
        pip_modeOut = findViewById(R.id.pip_modeOut);

        courseDescription.setInterpolator(new OvershootInterpolator());

        readMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {
                readMore.setText(courseDescription.isExpanded() ? R.string.expand : R.string.collapse);
                courseDescription.toggle();
            }
        });

        courseDescription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                readMore.setText(courseDescription.isExpanded() ? R.string.expand : R.string.collapse);
                courseDescription.toggle();
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        getCourseContent();

        nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                View view = (View) nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                int diff = (view.getBottom() - (nestedScrollView.getHeight() + nestedScrollView.getScrollY()));
                if (diff == 0) {
                    //code to fetch more data for endless scrolling
                    currentItems = manager.getChildCount();
                    totalItems = manager.getItemCount();
                    scrollOutItems = manager.findFirstVisibleItemPosition();

                    Log.d(TAG, "currentitek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems+" previase "+previoustotal);
                    if (isScrolling) {
                        if (totalItems > previoustotal) {

                            previoustotal = totalItems;
                            page++;

                            isScrolling = false;

                        }

                    }

                    if (!isScrolling && (currentItems+scrollOutItems) == totalItems){

                        Log.d("currentItem", "onScrolled: "+currentItems);

                        Log.d("scrollOutItems", "onScrolled: "+scrollOutItems);
                        Log.d("totalItems", "onScrolled: "+totalItems);

                        isScrolling = true;
        /*                progress_layout.setVisibility(View.VISIBLE);
                        fetchData(totalItems);

*/

                        loadingAnim.setVisibility(View.VISIBLE);
                        nextCall();

                    }
                }
            }
        });
        nestedScrollView.setNestedScrollingEnabled(true);
        fullScreenBTNOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                makeFullScreen();
            }
        });

        pip_modeOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pictureInPictureMode();
            }
        });

        if (Build.VERSION.SDK_INT >=Build.VERSION_CODES.O){
            builder = new PictureInPictureParams.Builder();
        }

    }


    public void pictureInPictureMode() {
        if (Build.VERSION.SDK_INT >=Build.VERSION_CODES.O){

            toolbar.setVisibility(View.GONE);
            Rational aspectRation;

            aspectRation = new Rational(youTubePlayerView.getWidth(),youTubePlayerView.getHeight());

            builder.setAspectRatio(aspectRation)
                    .build();
            enterPictureInPictureMode(builder.build());

        }else {
            Toast.makeText(this, "Not Support", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (Build.VERSION.SDK_INT >=Build.VERSION_CODES.N){
            if (!isInPictureInPictureMode()){
                Log.d(TAG, "was not in PIP ");
                pictureInPictureMode();
            }else {
                Log.d(TAG, "was All ready in pip");
            }
        }
    }

    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode);

        if (isInPictureInPictureMode){
            Log.d(TAG, "onPictureInPictureModeChanged: enter in PIP");
            //     actionBar.hide();
            toolbar.setVisibility(View.GONE);
            inPipMode = true;

        }else {
            Log.d(TAG, "onPictureInPictureModeChanged: Exit from PIP");
            toolbar.setVisibility(View.GONE);
            inPipMode = false;
        }


    }



    private void exitFromFullScreen() {

        //    fullscreenButton.setImageDrawable(ContextCompat.getDrawable(VideoDetail.this, R.drawable.ic_adjust_view));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        if(getSupportActionBar() != null){
            getSupportActionBar().show();
        }
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        toolbar.setVisibility(View.GONE);
        fullscreen = false;

        youTubePlayerView.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
        youTubePlayerView.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
        youTubePlayerView.requestLayout();



    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) {
            if (fullscreen) {
                Log.d(TAG, "onKeyDown: " + fullscreen);
                exitFromFullScreen();
            } else {
                onBackPressed();
                Log.d(TAG, "onKeyDown: in pip");
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void makeFullScreen() {

        //    fullscreenButton.setImageDrawable(ContextCompat.getDrawable(VideoDetail.this, R.drawable.ic_baseline_fullscreen_exit_24));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                |View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                |View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        toolbar.setVisibility(View.GONE);
        if(getSupportActionBar() != null){
            getSupportActionBar().hide();
        }
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);


        {
            youTubePlayerView.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
            youTubePlayerView.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
            youTubePlayerView.requestLayout();
        }


        fullscreen = true;

    }


    private void nextCall() {
        Query query = FirebaseFirestore.getInstance().collection("VideoLibrary")
                .orderBy("date", Query.Direction.ASCENDING).startAfter(lastVisible).limit(10);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  :queryDocumentSnapshots.getDocuments()){
                    VideoHolder courseContentHolder = documentSnapshot.toObject(VideoHolder.class);
                    list.add(courseContentHolder);
                }

                try {
                    lastVisible = queryDocumentSnapshots.getDocuments()
                            .get(queryDocumentSnapshots.size() -1);

                }catch (Exception e){

                }

                videoAdepter.notifyDataSetChanged();
                loadingAnim.setVisibility(View.GONE);
            }
        });

    }

    private void getCourseContent() {
        Query query = FirebaseFirestore.getInstance().collection("VideoLibrary")
                .orderBy("date", Query.Direction.ASCENDING).limit(10);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  :queryDocumentSnapshots.getDocuments()){
                    VideoHolder videoHolder = documentSnapshot.toObject(VideoHolder.class);
                    videoHolder.setDocID(documentSnapshot.getId());
                    list.add(videoHolder);
                }


                try {
                    lastVisible = queryDocumentSnapshots.getDocuments()
                            .get(queryDocumentSnapshots.size() -1);
                    loadVideo(list.get(0),"m");
                }catch (Exception e){

                }

                videoAdepter.notifyDataSetChanged();
            }
        });


    }

    public static void loadVideo(VideoHolder courseContentHolder,String action) {

        String finalVideoID = StringUtils.substringAfter(courseContentHolder.getLink(),"watch?v=");

        if (action.equals("l")){
            try{
                mYouTubePlayer.loadVideo(finalVideoID,0);
                nestedScrollView.smoothScrollTo(0,0);
            }catch (Exception e){

            }

        }

        youTubePlayerView.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {

            @Override
            public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                youTubePlayer.play();
                youTubePlayer.loadVideo(finalVideoID, 0);
                mYouTubePlayer = youTubePlayer;
            }

            @Override
            public void onError(@NonNull YouTubePlayer youTubePlayer, @NonNull PlayerConstants.PlayerError error) {
                super.onError(youTubePlayer, error);
                youTubePlayer.loadVideo(finalVideoID,0);
            }
        });

    }

    @Override
    protected void onStart() {
        super.onStart();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        youTubePlayerView.release();
    }

}