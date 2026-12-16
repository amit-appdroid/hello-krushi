package com.appdroid.hellokrushi.Activities;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.Html;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Adapter.CommentAdapter;
import com.appdroid.hellokrushi.Holder.CommentHolder;
import com.appdroid.hellokrushi.Holder.PostHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.Notification.APIService;
import com.appdroid.hellokrushi.Notification.Client;
import com.appdroid.hellokrushi.Notification.Data;
import com.appdroid.hellokrushi.Notification.Responce;
import com.appdroid.hellokrushi.Notification.Sender;
import com.appdroid.hellokrushi.Notification.Token;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.rw.keyboardlistener.KeyboardUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Response;

public class SoloPostActivity extends AppCompatActivity {

    private static final String TAG = "tagForLogcat";
    String postID;
    CircleImageView profile, commentProfile;
    TextView user_name, userName, caption, time, likeCount,commentsTitle;
    ImageView likeBtn, post;
    EditText addComment;
    ImageView share, more, back;
    RelativeLayout noCommentLayout;
    RecyclerView recyclerView;
    CommentAdapter adapter;
    List<CommentHolder> commentList;
    ProgressBar centerBar;
    APIService apiService;
    Dialog myDialog;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private DocumentReference dbComment;
    String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

    static ProgressDialog progressDialog;
    static Context cxt;

    private ImageView post_img;
    private String postUserID;
    private String key;

    PostHolder postHolder;

    String currentUserName, currentUserProfileUri;
    //APIService apiService;
    NestedScrollView nestedScrollView;

    Activity mActivity;

    Dialog dialog;

    private String commentedText;
    TextView text_post;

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

        setContentView(R.layout.activity_solo_post);
        noCommentLayout = findViewById(R.id.noCommentsLayout);
        centerBar = findViewById(R.id.centerBar);
        text_post = findViewById(R.id.text_post);

        apiService = Client.getRetrofit("https://fcm.googleapis.com/").create(APIService.class);

        Intent i = getIntent();

        postID = i.getStringExtra("postId");
        postUserID = i.getStringExtra("postUserId");

        Log.d("ASSSSSSSDDDD", "onCreate: "+postUserID+" post ID "+postID);

        myDialog = new Dialog(SoloPostActivity.this);
        cxt = SoloPostActivity.this;
        progressDialog = new ProgressDialog(SoloPostActivity.this);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());

        SharedPreferences preferences = getSharedPreferences("userData",Context.MODE_PRIVATE);
        currentUserName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
        currentUserProfileUri = preferences.getString("userProfilePic","emp");

        userName = findViewById(R.id.name);
        user_name = findViewById(R.id.user_name);
        profile = findViewById(R.id.imgProfilePic);
        commentProfile = findViewById(R.id.img_profile);
        addComment = findViewById(R.id.addComment);
        post = findViewById(R.id.post);
        likeCount = findViewById(R.id.likesCount);
        commentsTitle = findViewById(R.id.commentsTitle);
        likeBtn = findViewById(R.id.like);
        share = findViewById(R.id.share);
        more = findViewById(R.id.more);
        back = findViewById(R.id.back);

        post_img = findViewById(R.id.post_img);
        caption = findViewById(R.id.caption);
        time = findViewById(R.id.time);
        commentList = new ArrayList<>();

        dialog = new Dialog(SoloPostActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.progress_dialog);

        nestedScrollView = findViewById(R.id.nestedScrollView);

        loadPost();

        recyclerView=findViewById(R.id.recyclerViewComments);
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager=new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        getComments(postID);
        recyclerView.setVisibility(View.GONE);
        commentsTitle.setVisibility(View.GONE);

        noCommentLayout.setVisibility(View.VISIBLE);

        KeyboardUtils.addKeyboardToggleListener(this, new KeyboardUtils.SoftKeyboardToggleListener() {
            @Override
            public void onToggleSoftKeyboard(boolean isVisible) {
                if (isVisible){

                    nestedScrollView.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            View lastChild = nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                            int bottom = lastChild.getBottom() + nestedScrollView.getPaddingBottom();
                            int sy = nestedScrollView.getScrollY();
                            int sh = nestedScrollView.getHeight();
                            int delta = bottom - (sy + sh);
                            nestedScrollView.smoothScrollBy(0, delta);
                        }
                    }, 200);

                }
            }
        });

        post.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (addComment.getText().toString().isEmpty()){
                    Toast.makeText(getApplicationContext(), "Please enter comment..", Toast.LENGTH_SHORT).show();
                }else {
                    postComment(addComment.getText().toString(),uid,postID);
                }
            }
        });

        nestedScrollView.fullScroll(View.FOCUS_DOWN);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String postUser = postUserID;
                String currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();

                if (postUser.equals(currentId)){
                    Intent i = new Intent(getApplicationContext(), UserProfile.class);
                    i.putExtra("UserId",currentId);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }else{
                    Intent i = new Intent(getApplicationContext(), UserProfile.class);
                    i.putExtra("UserId",postUser);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }
            }
        });

        userName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String postUser = postUserID;
                String currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();

                if (postUser.equals(currentId)){
                    Intent i = new Intent(getApplicationContext(), UserProfile.class);
                    i.putExtra("UserId",currentId);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }else{
                    Intent i = new Intent(getApplicationContext(), UserProfile.class);
                    i.putExtra("UserId",postUser);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }

            }
        });

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // sharePost(finalHolder.getImgUri(),finalHolder.getCaption());

                dialog.show();
                ganerateShareLinkForWhatsApp(postHolder);
            }
        });

        getCurrentUserInfo();

    }

    private void getCurrentUserInfo() {
        Query query  = FirebaseFirestore.getInstance().collection("Userinfo")
                .whereEqualTo("userID",FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);

        query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                for (DocumentSnapshot documentSnapshot : value.getDocuments()){
                    UserInfo userInfo = documentSnapshot.toObject(UserInfo.class);
                    userInfo.setDocID(documentSnapshot.getId());

                    try {

                        if (!userInfo.getUserProfilePic().equals("")){
                            Glide.with(SoloPostActivity.this).load(userInfo.getUserProfilePic()).into(commentProfile);
                        }else {
                            loadProfilePic(userInfo.getUserName());
                        }


                    }catch (Exception e){

                    }
                }
            }
        });
    }








    public void ganerateShareLinkForWhatsApp(PostHolder model) {

        DynamicLink dynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse("https://hellokrushipost.page.link"+"/post="+model.getPostId()+"/userId="+model.getUid()))
                .setDomainUriPrefix("https://hellokrushipost.page.link")

                // Open links with this app on Android
                .setAndroidParameters(new DynamicLink.AndroidParameters.Builder("com.appdroid.hellokrushi")
                        .setMinimumVersion(1)
                        .setFallbackUrl(Uri.parse("https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi"))
                        .build())

                .setIosParameters(new DynamicLink.IosParameters.Builder(cxt.getPackageName())
                        .setFallbackUrl(Uri.parse("https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi"))
                        .build())

                .setNavigationInfoParameters(new DynamicLink.NavigationInfoParameters.Builder()
                        .setForcedRedirectEnabled(true)
                        .build())

                .setSocialMetaTagParameters(
                        new DynamicLink.SocialMetaTagParameters.Builder()
                                .setTitle(model.getCaption())
                                .setImageUrl(Uri.parse(model.getImgUri()))
                                .setDescription("Hello Krushi")
                                .build())


                .buildDynamicLink();

        Uri dynamicLinkUri = dynamicLink.getUri();

        Task<ShortDynamicLink> shortLinkTask = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLongLink(dynamicLinkUri)
                .buildShortDynamicLink();

        shortLinkTask.addOnCompleteListener(new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                if (task.isSuccessful()){
                    Uri shortLink = task.getResult().getShortLink();

                    dialog.dismiss();

                    String shareBody = String.valueOf(shortLink);

                    String shareNews = "*"+model.getCaption().trim()+"*"+"\n" +
                            "\n" +
                            "*बघा संपूर्ण पोस्ट* :\n "+shareBody+"\n" +
                            "\n";

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                    intent.putExtra(Intent.EXTRA_TEXT, shareNews);
                    cxt.startActivity(Intent.createChooser(intent, "Share"));
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
                Log.d("JJJJJJJJJJJ", "error "+e.getLocalizedMessage());
            }
        });

    }

    private void getComments(final String postID) {
        DatabaseReference reference= FirebaseDatabase.getInstance().getReference("Comments").child(postID);
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                commentList.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                    CommentHolder comment =new CommentHolder();
                    comment.setComment(snapshot.child("comment").getValue().toString());
                    comment.setPublished(snapshot.child("published").getValue().toString());
                    comment.setTime((Long) snapshot.child("date").getValue());
                    commentList.add(comment);

                }

                adapter=new CommentAdapter(commentList, SoloPostActivity.this,postID,postUserID);
                recyclerView.setAdapter(adapter);

                if (commentList.size()==0){
                    noCommentLayout.setVisibility(View.VISIBLE);
                    centerBar.setVisibility(View.GONE);
                }else{
                    noCommentLayout.setVisibility(View.GONE);
                    commentsTitle.setVisibility(View.VISIBLE);
                }
                centerBar.setVisibility(View.GONE);

                recyclerView.setVisibility(View.VISIBLE);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void postComment(String comment, String uid, String postID) {
        progressDialog.show();


        commentedText = comment;
        DatabaseReference reference= FirebaseDatabase.getInstance().getReference("Comments").child(postID);
        HashMap<String,Object> hashMap=new HashMap<>();
        hashMap.put("comment",comment);
        hashMap.put("published", String.valueOf(uid));
        hashMap.put("date", ServerValue.TIMESTAMP);

        reference.push().setValue(hashMap).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                addComment.setText("");
                noCommentLayout.setVisibility(View.GONE);
                String flag = "comment";

                if (!uid.equals(postHolder.getUid())){
                    sentNotification(flag);
                    saveNotificationDataToDB(getString(R.string.commented_on_your_post)+commentedText);
                }

                Toast.makeText(SoloPostActivity.this, "Comment Posted.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGGGGGG", "onFailure: "+e.getLocalizedMessage());
            }
        });

        closeKeyboard();
        progressDialog.dismiss();
    }

    private void saveNotificationDataToDB(String massage) {

        CollectionReference firestore = FirebaseFirestore.getInstance().collection("Notifications");

        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("postId",postID);
        hashMap.put("postHolderUserId",postHolder.getUid());
        hashMap.put("commenterUserId",FirebaseAuth.getInstance().getCurrentUser().getUid());
        hashMap.put("massage",massage);
        hashMap.put("date",new Timestamp(new Date()));

        firestore.add(hashMap).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                    if (task.isSuccessful()){
                        Log.d(TAG, "onComplete: Notification Added");
                    }
             }
        });

    }

    private void sentNotification(String  flag) {
        final String sentKarnaryachaUid = String.valueOf(uid);
        final String jyachaPostAaheToStringMadhe = String.valueOf(postHolder.getUid());
        final String likeFlag  = "com";

        DatabaseReference allToken = FirebaseDatabase.getInstance().getReference("Tokens");
        com.google.firebase.database.Query query = allToken.orderByKey().equalTo(jyachaPostAaheToStringMadhe);
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot ds: dataSnapshot.getChildren()){
                    Token token = ds.getValue(Token.class);

                   // sendNotificationWithNewStyle(token.getToken());

                    Data data = new Data();

                    if (flag.equals("like")){
                        data.setBody("like your post");
                        data.setTitle(currentUserName);
                    }else {
                        data.setBody(""+commentedText);
                        data.setTitle(""+currentUserName+" "+R.string.commented_on_your_post);
                    }


                    data.setIcon(R.drawable.icon_like);
                    data.setBigImage(postHolder.getImgUri());
                    data.setSenderProfile(currentUserProfileUri);
                    data.setTo(token.getToken());
                    data.setPostId(postHolder.getPostId());

                    Sender sender =new Sender(data,token.getToken());

                    apiService.sendNotification(sender)
                            .enqueue(new retrofit2.Callback<Responce>() {
                                @Override
                                public void onResponse(Call<Responce> call, Response<Responce> response) {
                                }

                                @Override
                                public void onFailure(Call<Responce> call, Throwable t) {
                                }
                            });

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void closeKeyboard() {
        InputMethodManager imm = (InputMethodManager) SoloPostActivity.this.getSystemService(Activity.INPUT_METHOD_SERVICE);

        View view = SoloPostActivity.this.getCurrentFocus();
        if (view == null) {
            view = new View(SoloPostActivity.this);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

    }

    public void loadUserInfo(String userID, final PostHolder holder){
        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID", userID);
        query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()){
                    UserInfo userInfo = new UserInfo();
                    for (DocumentSnapshot documentSnapshot : task.getResult()){
                        userInfo = documentSnapshot.toObject(UserInfo.class);
                    }

                    userName.setText(userInfo.getUserName());
                    //user_name.setText(userInfo.getUserName());
                    if (holder.getImgUri().equals("")){
                        text_post.setText(postHolder.getCaption());
                        text_post.setVisibility(View.VISIBLE);
                        post_img.setVisibility(View.GONE);
                        caption.setVisibility(View.GONE);
                    }else{
                        text_post.setVisibility(View.GONE);
                    }

                    if(!holder.getCaption().equals("")) {
                        caption.setText(Html.fromHtml("<b>" + userInfo.getUserName() + "</b> " + holder.getCaption()));
                    }

                    if (!userInfo.getUserProfilePic().equals("")) {
                        Glide.with(profile.getContext()).load(userInfo.getUserProfilePic()).into(profile);
                    }else{
                        loadPicForPostHolder(userInfo.getUserName());
                    }
                }
            }
        });
    }

    private void loadPost() {

        DocumentReference query = FirebaseFirestore.getInstance().collection("postFeedData").document(postID);
        query.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()){

                    DocumentSnapshot snapshot = task.getResult();
                    postHolder = snapshot.toObject(PostHolder.class);

                    if (postHolder != null){
                        postHolder.setPostId(snapshot.getId());

                        Glide.with(SoloPostActivity.this).load(postHolder.getImgUri()).into(post_img);

                        String user = postHolder.getUid();
                        loadUserInfo(user, postHolder);

                        countLikes(likeCount,postID);

                        isLike(uid,postID,likeBtn);

                        final PostHolder finalHolder = postHolder;
                        likeBtn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Likes").child(postID);
                                reference.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (!snapshot.child(String.valueOf(uid)).exists())
                                        {
                                            postLiked(postHolder.getPostId(), uid);
                                            likeBtn.setImageResource(R.drawable.ic_heart);
                                            String flag = "like";

                                            if (!uid.equals(postHolder.getUid())){
                                                sentNotification(flag);
                                                saveNotificationDataToDB(getString(R.string.liked_your_post));
                                            }
                                        }else {
                                            postDisliked(postHolder.getPostId(), uid);
                                            likeBtn.setImageResource(R.drawable.icon_like);
                                        }
                                    }
                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                    }
                                });

                            }
                        });

                        more.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                showDialog(postID, finalHolder);
                            }
                        });

                        Date today = new Date();


                        //caption.setText(holder.getCaption());
                        Date date = postHolder.getDate();
                        //Log.d("TAG", "onComplete: "+date);
                        String mainDate = DateFormat.getDateInstance().format(date);

                        final long holderTime = postHolder.getDate().getTime();
                        long todayTime = today.getTime();
                        long difference = todayTime - holderTime;

                        int numOfDay = (int) (difference/(1000*60*60*24));
                        int min = (int) (difference/(1000*60));
                        int hours = (int) (difference/(1000*60*60));

                        if (min>=60){
                            if (hours >= 24){
                                if (numOfDay>=2){
                                    time.setText(mainDate);
                                }else {
                                    time.setText(numOfDay+getString(R.string.day_ago));
                                }
                            }else {
                                time.setText(hours+getString(R.string.hour_ago));
                            }

                        }else if (min == 0){
                            time.setText(R.string.a_seconds_ago);
                        }else if (min<60){
                            time.setText(min+getString(R.string.minutes_ago));
                        }
                    }else{
                        Log.d(TAG, "onComplete:post deleted.. ");
                    }

                }
            }
        });
    }

    private void postDisliked(String postId, String uid) {
        FirebaseDatabase.getInstance().getReference().child("Likes").child(postId).child(String.valueOf(uid)).removeValue();
    }

    private void postLiked(String postId, String currentUserId) {
        String uid  = String.valueOf(currentUserId);
        FirebaseDatabase.getInstance().getReference().child("Likes").child(postId).child(uid).setValue("true");
    }

    private void loadProfilePic(String userName) {
        char first = userName.charAt(0);

        switch (first){
            case 'A' :
            case 'a' :
                Glide.with(cxt).load(R.drawable.ic_a).into(commentProfile);
                break;
            case 'B' :
            case 'b' :
                Glide.with(cxt).load(R.drawable.ic_b).into(commentProfile);
                break;
            case 'C' :
            case 'c' :
                Glide.with(cxt).load(R.drawable.ic_c).into(commentProfile);
                break;
            case 'D' :
            case 'd' :
                Glide.with(cxt).load(R.drawable.ic_d).into(commentProfile);
                break;
            case 'E' :
            case 'e' :
                Glide.with(cxt).load(R.drawable.ic_e).into(commentProfile);
                break;
            case 'F' :
                Glide.with(cxt).load(R.drawable.ic_f).into(commentProfile);
                break;
            case 'f' :
                Glide.with(cxt).load(R.drawable.ic_f).into(commentProfile);
                break;
            case 'G' :
                Glide.with(cxt).load(R.drawable.ic_g).into(commentProfile);
                break;
            case 'g' :
                Glide.with(cxt).load(R.drawable.ic_g).into(commentProfile);
                break;
            case 'H' :
                Glide.with(cxt).load(R.drawable.ic_h).into(commentProfile);
                break;
            case 'h' :
                Glide.with(cxt).load(R.drawable.ic_h).into(commentProfile);
                break;
            case 'I' :
                Glide.with(cxt).load(R.drawable.ic_i).into(commentProfile);
                break;
            case 'i' :
                Glide.with(cxt).load(R.drawable.ic_i).into(commentProfile);
                break;
            case 'J' :
                Glide.with(cxt).load(R.drawable.ic_j).into(commentProfile);
                break;
            case 'j' :
                Glide.with(cxt).load(R.drawable.ic_j).into(commentProfile);
                break;

            case 'K' :
                Glide.with(cxt).load(R.drawable.ic_k).into(commentProfile);
                break;
            case 'k' :
                Glide.with(cxt).load(R.drawable.ic_k).into(commentProfile);
                break;
            case 'L' :
                Glide.with(cxt).load(R.drawable.ic_l).into(commentProfile);
                break;
            case 'l' :
                Glide.with(cxt).load(R.drawable.ic_l).into(commentProfile);
                break;
            case 'M' :
                Glide.with(cxt).load(R.drawable.ic_m).into(commentProfile);
                break;
            case 'm' :
                Glide.with(cxt).load(R.drawable.ic_m).into(commentProfile);
                break;
            case 'N' :
                Glide.with(cxt).load(R.drawable.ic_n).into(commentProfile);
                break;
            case 'n' :
                Glide.with(cxt).load(R.drawable.ic_n).into(commentProfile);
                break;
            case 'O' :
                Glide.with(cxt).load(R.drawable.ic_o).into(commentProfile);
                break;
            case 'o' :
                Glide.with(cxt).load(R.drawable.ic_o).into(commentProfile);
                break;
            case 'P' :
                Glide.with(cxt).load(R.drawable.ic_p).into(commentProfile);
                break;
            case 'p' :
                Glide.with(cxt).load(R.drawable.ic_p).into(commentProfile);
                break;
            case 'Q' :
                Glide.with(cxt).load(R.drawable.ic_q).into(commentProfile);
                break;
            case 'q' :
                Glide.with(cxt).load(R.drawable.ic_q).into(commentProfile);
                break;
            case 'R' :
                Glide.with(cxt).load(R.drawable.ic_r).into(commentProfile);
                break;
            case 'r' :
                Glide.with(cxt).load(R.drawable.ic_r).into(commentProfile);
                break;
            case 'S' :
                Glide.with(cxt).load(R.drawable.ic_s).into(commentProfile);
                break;
            case 's' :
                Glide.with(cxt).load(R.drawable.ic_s).into(commentProfile);
                break;
            case 'T' :
                Glide.with(cxt).load(R.drawable.ic_t).into(commentProfile);
                break;
            case 't' :
                Glide.with(cxt).load(R.drawable.ic_t).into(commentProfile);
                break;
            case 'U' :
                Glide.with(cxt).load(R.drawable.ic_u).into(commentProfile);
                break;
            case 'u' :
                Glide.with(cxt).load(R.drawable.ic_u).into(commentProfile);
                break;
            case 'V' :
                Glide.with(cxt).load(R.drawable.ic_v).into(commentProfile);
                break;
            case 'v' :
                Glide.with(cxt).load(R.drawable.ic_v).into(commentProfile);
                break;
            case 'W' :
                Glide.with(cxt).load(R.drawable.ic_w).into(commentProfile);
                break;
            case 'w' :
                Glide.with(cxt).load(R.drawable.ic_w).into(commentProfile);
                break;
            case 'X' :
                Glide.with(cxt).load(R.drawable.ic_x).into(commentProfile);
                break;
            case 'x' :
                Glide.with(cxt).load(R.drawable.ic_x).into(commentProfile);
                break;
            case 'Y' :
                Glide.with(cxt).load(R.drawable.ic_y).into(commentProfile);
                break;
            case 'y' :
                Glide.with(cxt).load(R.drawable.ic_y).into(commentProfile);
                break;
            case 'Z' :
                Glide.with(cxt).load(R.drawable.ic_z).into(commentProfile);
                break;
            case 'z' :
                Glide.with(cxt).load(R.drawable.ic_z).into(commentProfile);
                break;
            default:
                Glide.with(cxt).load(R.drawable.profile_1).into(commentProfile);
                break;
        }

    }

    private void loadPicForPostHolder(String userName) {
        char first = userName.charAt(0);

        switch (first){
            case 'A' :
            case 'a' :
                Glide.with(cxt).load(R.drawable.ic_a).into(profile);
                break;
            case 'B' :
            case 'b' :
                Glide.with(cxt).load(R.drawable.ic_b).into(profile);
                break;
            case 'C' :
            case 'c' :
                Glide.with(cxt).load(R.drawable.ic_c).into(profile);
                break;
            case 'D' :
            case 'd' :
                Glide.with(cxt).load(R.drawable.ic_d).into(profile);
                break;
            case 'E' :
            case 'e' :
                Glide.with(cxt).load(R.drawable.ic_e).into(profile);
                break;
            case 'F' :
                Glide.with(cxt).load(R.drawable.ic_f).into(profile);
                break;
            case 'f' :
                Glide.with(cxt).load(R.drawable.ic_f).into(profile);
                break;
            case 'G' :
                Glide.with(cxt).load(R.drawable.ic_g).into(profile);
                break;
            case 'g' :
                Glide.with(cxt).load(R.drawable.ic_g).into(profile);
                break;
            case 'H' :
                Glide.with(cxt).load(R.drawable.ic_h).into(profile);
                break;
            case 'h' :
                Glide.with(cxt).load(R.drawable.ic_h).into(profile);
                break;
            case 'I' :
                Glide.with(cxt).load(R.drawable.ic_i).into(profile);
                break;
            case 'i' :
                Glide.with(cxt).load(R.drawable.ic_i).into(profile);
                break;
            case 'J' :
                Glide.with(cxt).load(R.drawable.ic_j).into(profile);
                break;
            case 'j' :
                Glide.with(cxt).load(R.drawable.ic_j).into(profile);
                break;

            case 'K' :
                Glide.with(cxt).load(R.drawable.ic_k).into(profile);
                break;
            case 'k' :
                Glide.with(cxt).load(R.drawable.ic_k).into(profile);
                break;
            case 'L' :
                Glide.with(cxt).load(R.drawable.ic_l).into(profile);
                break;
            case 'l' :
                Glide.with(cxt).load(R.drawable.ic_l).into(profile);
                break;
            case 'M' :
                Glide.with(cxt).load(R.drawable.ic_m).into(profile);
                break;
            case 'm' :
                Glide.with(cxt).load(R.drawable.ic_m).into(profile);
                break;
            case 'N' :
                Glide.with(cxt).load(R.drawable.ic_n).into(profile);
                break;
            case 'n' :
                Glide.with(cxt).load(R.drawable.ic_n).into(profile);
                break;
            case 'O' :
                Glide.with(cxt).load(R.drawable.ic_o).into(profile);
                break;
            case 'o' :
                Glide.with(cxt).load(R.drawable.ic_o).into(profile);
                break;
            case 'P' :
                Glide.with(cxt).load(R.drawable.ic_p).into(profile);
                break;
            case 'p' :
                Glide.with(cxt).load(R.drawable.ic_p).into(profile);
                break;
            case 'Q' :
                Glide.with(cxt).load(R.drawable.ic_q).into(profile);
                break;
            case 'q' :
                Glide.with(cxt).load(R.drawable.ic_q).into(profile);
                break;
            case 'R' :
                Glide.with(cxt).load(R.drawable.ic_r).into(profile);
                break;
            case 'r' :
                Glide.with(cxt).load(R.drawable.ic_r).into(profile);
                break;
            case 'S' :
                Glide.with(cxt).load(R.drawable.ic_s).into(profile);
                break;
            case 's' :
                Glide.with(cxt).load(R.drawable.ic_s).into(profile);
                break;
            case 'T' :
                Glide.with(cxt).load(R.drawable.ic_t).into(profile);
                break;
            case 't' :
                Glide.with(cxt).load(R.drawable.ic_t).into(profile);
                break;
            case 'U' :
                Glide.with(cxt).load(R.drawable.ic_u).into(profile);
                break;
            case 'u' :
                Glide.with(cxt).load(R.drawable.ic_u).into(profile);
                break;
            case 'V' :
                Glide.with(cxt).load(R.drawable.ic_v).into(profile);
                break;
            case 'v' :
                Glide.with(cxt).load(R.drawable.ic_v).into(profile);
                break;
            case 'W' :
                Glide.with(cxt).load(R.drawable.ic_w).into(profile);
                break;
            case 'w' :
                Glide.with(cxt).load(R.drawable.ic_w).into(profile);
                break;
            case 'X' :
                Glide.with(cxt).load(R.drawable.ic_x).into(profile);
                break;
            case 'x' :
                Glide.with(cxt).load(R.drawable.ic_x).into(profile);
                break;
            case 'Y' :
                Glide.with(cxt).load(R.drawable.ic_y).into(profile);
                break;
            case 'y' :
                Glide.with(cxt).load(R.drawable.ic_y).into(profile);
                break;
            case 'Z' :
                Glide.with(cxt).load(R.drawable.ic_z).into(profile);
                break;
            case 'z' :
                Glide.with(cxt).load(R.drawable.ic_z).into(profile);
                break;
            default:

                break;
        }

    }


    private void showDialog(final String id, final PostHolder finalHolder) {
        final LinearLayout report, edit, delete;
        final TextView spam, inappropriate;

        myDialog.setContentView(R.layout.post_more_dialog);
        report = myDialog.findViewById(R.id.report);
        edit = myDialog.findViewById(R.id.edit);
        delete =myDialog.findViewById(R.id.delete);

        final View sheetView = (SoloPostActivity.this).getLayoutInflater().inflate(R.layout.report_bottom_sheet, null);
        final BottomSheetDialog sheetDialog = new BottomSheetDialog(SoloPostActivity.this);

        spam = sheetView.findViewById(R.id.reasonSpam);
        inappropriate = sheetView.findViewById(R.id.reasonInappropriate);

        if (finalHolder.getUid().matches(uid)){
            edit.setVisibility(View.VISIBLE);
            delete.setVisibility(View.VISIBLE);
        }

        String currentUser = FirebaseAuth.getInstance().getUid();

        if (currentUser.equalsIgnoreCase(finalHolder.getUid())){
            report.setVisibility(View.GONE);
        }else {
            edit.setVisibility(View.GONE);
            delete.setVisibility(View.GONE);
        }

        report.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                HashMap<String,Object> hashMap = new HashMap<>();
                hashMap.put("reported",true);

                DocumentReference documentReference = FirebaseFirestore.getInstance().collection("postFeedData").document(postHolder.getPostId());
                documentReference.update(hashMap).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {

                        Toast.makeText(getApplicationContext(), "Report registered..", Toast.LENGTH_SHORT).show();
                        myDialog.dismiss();
                    }
                });
            }
        });

        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SoloPostActivity.this, EditPost.class);
                i.putExtra("postHolder",finalHolder);
                i.putExtra("key", "editPost");
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);

                myDialog.dismiss();
            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.collection("postFeedData").document(id).delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(SoloPostActivity.this, "Deleted...", Toast.LENGTH_SHORT).show();
                        myDialog.dismiss();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(SoloPostActivity.this, "This post can not be deleted. ", Toast.LENGTH_SHORT).show();
                        myDialog.dismiss();
                    }
                });
            }
        });

        spam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final HashMap<String, Object> reason = new HashMap<>();
                reason.put("reportReason", spam.getText().toString());
                reason.put("reportedPostId", id);

                db.collection("Reports").add(reason).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        sheetDialog.dismiss();
                        myDialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Report registered..", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getApplicationContext(), "Report Registration Failed..", Toast.LENGTH_SHORT).show();
                        sheetDialog.dismiss();
                        myDialog.dismiss();
                    }
                });
            }
        });

        inappropriate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final HashMap<String, Object> reason = new HashMap<>();
                reason.put("reportReason", inappropriate.getText().toString());
                reason.put("reportedPostId", id);

                db.collection("Reports").add(reason).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        sheetDialog.dismiss();
                        myDialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Report registered..", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getApplicationContext(), "Report Registration Failed..", Toast.LENGTH_SHORT).show();
                        sheetDialog.dismiss();
                        myDialog.dismiss();
                    }
                });
            }
        });

        myDialog.show();
        myDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        myDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        myDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        myDialog.getWindow().setGravity(Gravity.BOTTOM);
    }

    public static void sharePost(String imgUri, final String caption) {

        progressDialog.setMessage("Loading..");
        progressDialog.show();
        Glide.with(cxt)
                .asBitmap()
                .load(imgUri)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Intent intent=new Intent(Intent.ACTION_SEND);
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_STREAM,getLoacalBitmapUri(resource,cxt));
                        intent.putExtra(android.content.Intent.EXTRA_SUBJECT,"Feed Post");
                        intent.putExtra(android.content.Intent.EXTRA_TEXT,caption);

                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        cxt.startActivity(Intent.createChooser(intent,"Share Images"));
                        progressDialog.dismiss();    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                    }
                });
    }

    private static Uri getLoacalBitmapUri(Bitmap bitmap, Context cxt) {
        Uri bitmapUri = null;
        try {
            File file = new File(cxt.getExternalCacheDir(),"share_images_" + System.currentTimeMillis()+".png");
            FileOutputStream out=new FileOutputStream(file);

            bitmap.compress(Bitmap.CompressFormat.PNG,90,out);

            out.close();
            bitmapUri = Uri.fromFile(file);


        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return bitmapUri;
    }

    public void countLikes(final TextView likeCount, String postId) {
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Likes").child(postId);
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.getChildrenCount() == 1){
                    likeCount.setText(dataSnapshot.getChildrenCount()+" Like");
                }else{
                    likeCount.setText(dataSnapshot.getChildrenCount()+" Likes");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    public void isLike(final String uid, String postId, final ImageView likeButton) {
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Likes").child(postId);

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.child(String.valueOf(uid)).exists())
                {
                    likeButton.setImageResource(R.drawable.ic_heart);
                }else {
                    likeButton.setImageResource(R.drawable.icon_like);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

}