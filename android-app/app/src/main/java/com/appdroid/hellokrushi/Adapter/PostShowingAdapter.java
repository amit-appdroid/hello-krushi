package com.appdroid.hellokrushi.Adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.StrictMode;
import android.text.Html;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.EditPost;
import com.appdroid.hellokrushi.Activities.SoloPostActivity;
import com.appdroid.hellokrushi.Activities.UserProfile;
import com.appdroid.hellokrushi.Fragment.SocialFragment;
import com.appdroid.hellokrushi.Holder.PostHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.Notification.APIService;
import com.appdroid.hellokrushi.Notification.Client;
import com.appdroid.hellokrushi.Notification.Data;
import com.appdroid.hellokrushi.Notification.Responce;
import com.appdroid.hellokrushi.Notification.Sender;
import com.appdroid.hellokrushi.Notification.Token;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.makeramen.roundedimageview.RoundedImageView;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Response;

public class PostShowingAdapter extends RecyclerView.Adapter<PostShowingAdapter.ViewHolder> {
    Context context;
    List<PostHolder> option;
    String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    Date today;
    String name, profileUri;
    String user;
    String callingFlag;

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    FragmentActivity timelineActivity;
    APIService apiService;
    public PostShowingAdapter(List<PostHolder> option, Context context, FragmentActivity timelineActivity, String callingFlag) {
        this.context = context;
        this.option = option;
        this.timelineActivity = timelineActivity;
        this.callingFlag = callingFlag;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.timeline_item,parent,false);

        SharedPreferences preferences = context.getSharedPreferences("userData",Context.MODE_PRIVATE);
        this.name = preferences.getString("userName","emp");
        this.profileUri = preferences.getString("userProfilePic","emp");
        apiService = Client.getRetrofit("https://fcm.googleapis.com/").create(APIService.class);
        today = new Date();

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());

        return new ViewHolder(view,context);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        Log.d("TAG", "AAAAonBindViewHolder: "+uid);
        PostHolder postHolder = option.get(position);
        user = postHolder.getUid();
        holder.loadUserInfo(user, postHolder);
        if (postHolder.getCaption().length() > 100){
            holder.moreCaption.setVisibility(View.VISIBLE);
        }

        if (postHolder.getImgUri().equals("")){
            holder.text_post.setText(postHolder.getCaption());
            holder.textPostLay.setVisibility(View.VISIBLE);
            holder.postPic.setVisibility(View.GONE);
            holder.caption.setVisibility(View.GONE);
            holder.moreCaption.setVisibility(View.GONE);
        }else {
            holder.postPic.setVisibility(View.VISIBLE);
            holder.text_post.setVisibility(View.GONE);
            holder.textPostLay.setVisibility(View.GONE);
        }

        holder.moreTextPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, SoloPostActivity.class);
                i.putExtra("postId",postHolder.getPostId());
                i.putExtra("postUserId",postHolder.getUid());
                i.putExtra("key", "fromPost");
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

        /*RequestOptions reqOpt = RequestOptions
                .fitCenterTransform()
                .transform(new RoundedCorners(5))
                .diskCacheStrategy(DiskCacheStrategy.ALL) // It will cache your image after loaded for first time
                .override(holder.postPic.getWidth(),holder.postPic.getHeight());// Overrides size of downloaded image and converts it's bitmaps to your desired image size;*/

        //.thumbnail(0.25f).apply(reqOpt).placeholder(R.drawable.ic_asset_47) // place this line between load() and into().

        Glide.with(context).load(postHolder.getImgUri()).into(holder.postPic);
        Date date = postHolder.getDate();


        String mainDate = DateFormat.getDateInstance().format(date);

        Log.d("TAGPostAdepter", "onBindViewHolder: "+mainDate);


        final long holderTime = postHolder.getDate().getTime();
        long todayTime = today.getTime();
        long difference = todayTime - holderTime;

        int numOfDay = (int) (difference/(1000*60*60*24));
        int min = (int) (difference/(1000*60));
        int hours = (int) (difference/(1000*60*60));

        if (postHolder.getCaption().equals("")){
            holder.caption.setVisibility(View.GONE);
        }

        if (min>=60){
            if (hours >= 24){
                if (numOfDay>=2){
                    holder.dateTxt.setText(mainDate);
                }else {
                    holder.dateTxt.setText(numOfDay+context.getResources().getString(R.string.day_ago));
                }
            }else {
                holder.dateTxt.setText(hours+context.getResources().getString(R.string.hour_ago));
            }
        }else if (min == 0){
            holder.dateTxt.setText(context.getResources().getString(R.string.a_seconds_ago));
        }else if (min<60){
            holder.dateTxt.setText(min+context.getResources().getString(R.string.minutes_ago));
        }

        Log.d("TAGPostAdepter", "onBindViewHolder: "+holder.dateTxt.getText().toString());

        holder.share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                holder.dialog.show();
                holder.ganerateShareLinkForWhatsApp(postHolder);

            }
        });

        holder.countLikes(holder.likeCount,postHolder.getPostId());

        holder.isLike(uid,postHolder.getPostId(),holder.likeButton);

        holder.likeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Likes").child(postHolder.getPostId());
                reference.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.child(String.valueOf(uid)).exists())
                        {
                            postLiked(postHolder.getPostId(), uid,postHolder);
                            holder.likeButton.setImageResource(R.drawable.ic_heart);

                        }else {
                            postDisliked(postHolder.getPostId(), uid,postHolder);
                            holder.likeButton.setImageResource(R.drawable.icon_like);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

            }
        });

        getComments(postHolder.getPostId(), holder.viewComment);

        holder.comment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, SoloPostActivity.class);
                i.putExtra("postId",postHolder.getPostId());
                i.putExtra("postUserId",postHolder.getUid());
                i.putExtra("key", "fromPost");
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

        holder.viewComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, SoloPostActivity.class);
                i.putExtra("postId",postHolder.getPostId());
                i.putExtra("postUserId",postHolder.getUid());
                i.putExtra("key", "fromPost");
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

        holder.more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = postHolder.getPostId();
                showDialog(id, postHolder,position,holder.more);
            }
        });

        holder.moreCaption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, SoloPostActivity.class);
                i.putExtra("postId",postHolder.getPostId());
                i.putExtra("postUserId",postHolder.getUid());
                i.putExtra("key", "fromPost");
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

        holder.profilePic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String postUser = postHolder.getUid();
                String currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();

                if (postUser.equals(currentId)){
                    Intent i = new Intent(context, UserProfile.class);
                    i.putExtra("UserId",currentId);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                }else{
                    Intent i = new Intent(context, UserProfile.class);
                    i.putExtra("UserId",postUser);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                }
            }
        });

        holder.userName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String postUser = postHolder.getUid();
                String currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();

                if (postUser.equals(currentId)){
                    Intent i = new Intent(context, UserProfile.class);
                    i.putExtra("UserId",currentId);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                }else{
                    Intent i = new Intent(context, UserProfile.class);
                    i.putExtra("UserId",postUser);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                }

            }
        });

    }

    private void getComments(String postID, final TextView viewComment) {
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Comments").child(postID);
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.getChildrenCount() == 0) {
                    viewComment.setVisibility(View.GONE);
                }else{
                    viewComment.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void showDialog(final String id, final PostHolder postHolder, int position, ImageView more) {


        final LinearLayout report, edit, delete;

        Dialog myDialog;

        myDialog = new Dialog(context);

        myDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        myDialog.setContentView(R.layout.post_more_dialog);
        report = myDialog.findViewById(R.id.report);
        edit = myDialog.findViewById(R.id.edit);
        delete =myDialog.findViewById(R.id.delete);

        String currentUser = FirebaseAuth.getInstance().getUid();

        if (currentUser.equalsIgnoreCase(postHolder.getUid())){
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

                        removePost(position);
                        myDialog.dismiss();
                    }
                });

            }
        });

        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, EditPost.class);
                i.putExtra("postHolder",postHolder);
                i.putExtra("key", "editPost");
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
                myDialog.dismiss();
            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteDialog(id,postHolder,position);
                myDialog.dismiss();
            }
        });

        ((Activity)context).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                myDialog.show();
                myDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                myDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                myDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
                myDialog.getWindow().setGravity(Gravity.BOTTOM);
            }
        });

    }

    private void removePost(int position) {
        option.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position,option.size());
    }

    private void deleteDialog(final String id, final PostHolder postHolder, int position) {
        final Dialog dialog = new Dialog(context);
        TextView txt;
        Button yes,cancel;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.quit_dialog);

        txt = dialog.findViewById(R.id.txt);
        cancel = dialog.findViewById(R.id.no);
        yes = dialog.findViewById(R.id.yes);

        txt.setText(context.getResources().getString(R.string.do_you_really_want_to_delete_post));
        yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.collection("postFeedData").document(id).delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(context, "Deleted...", Toast.LENGTH_SHORT).show();
                        //deleteNotification(postHolder);
                        deleteLikes(postHolder);
                        deleteComments(postHolder);

                        if (!postHolder.getImgUri().equals("")){
                            deleteFileFromStoarage(postHolder,position);
                        }else {
                            option.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position,option.size());
                        }


                        dialog.dismiss();

                        if (!callingFlag.equalsIgnoreCase("emp")){
                            if (callingFlag.equalsIgnoreCase("fromFragmentTimeline")){
                                SocialFragment.refreshPage(timelineActivity);
                            }else if (callingFlag.equalsIgnoreCase("fromProfile")){
                               // SocialFragment.refreshPage(timelineActivity);
                            }
                        }
                        //   list.remove(position);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(context, "This post can not be deleted. ", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                });
            }
        });

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void deleteFileFromStoarage(PostHolder postHolder, int position) {

        FirebaseStorage firebaseStorage = FirebaseStorage.getInstance();

        StorageReference photoRef = firebaseStorage.getReferenceFromUrl(postHolder.getImgUri());

        photoRef.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                option.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position,option.size());
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception exception) {
            }
        });

    }

    private void deleteComments(PostHolder postHolder) {
        FirebaseDatabase.getInstance().getReference().child("Comments").child(postHolder.getPostId()).removeValue();
    }

    private void deleteLikes(PostHolder postHolder) {
        FirebaseDatabase.getInstance().getReference().child("Likes").child(postHolder.getPostId()).removeValue();
    }

    private void postDisliked(String postId, String uid, PostHolder postHolder) {
        FirebaseDatabase.getInstance().getReference().child("Likes").child(postId).child(String.valueOf(uid)).removeValue();
    }

    private void postLiked(String postId, String currentUserId, PostHolder postHolder) {
        String uid  = String.valueOf(currentUserId);
        FirebaseDatabase.getInstance().getReference().child("Likes").child(postId)
                .child(uid).setValue("true");
        if (!uid.equals(postHolder.getUid())){
            sentNotification(postHolder);
            saveNotificationDataToDB("like on your post ",postHolder);
        }

    }

    private void saveNotificationDataToDB(String massage, PostHolder postHolder) {

        CollectionReference firestore = FirebaseFirestore.getInstance().collection("Notifications");

        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("postId",postHolder.getPostId());
        hashMap.put("postHolderUserId",postHolder.getUid());
        hashMap.put("commenterUserId",FirebaseAuth.getInstance().getCurrentUser().getUid());
        hashMap.put("massage",massage);
        hashMap.put("date",new Timestamp(new Date()));

        firestore.add(hashMap).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                if (task.isSuccessful()){

                }
            }
        });

    }

    private void sentNotification(PostHolder postHolder) {

        String uid = postHolder.getUid();
        final String likeFlag  = "com";

        DatabaseReference allToken = FirebaseDatabase.getInstance().getReference("Tokens");
        com.google.firebase.database.Query query = allToken.orderByKey().equalTo(uid);
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot ds: dataSnapshot.getChildren()){
                    Token token = ds.getValue(Token.class);

                    // sendNotificationWithNewStyle(token.getToken());
                    Data data = new Data();
                    data.setBody(String.valueOf(context.getResources().getString(R.string.liked_your_post)));
                    data.setTitle(""+FirebaseAuth.getInstance().getCurrentUser().getDisplayName());
                    data.setIcon(R.drawable.icon_like);
                    data.setBigImage(postHolder.getImgUri());
                    data.setSenderProfile(uid);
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
    @Override
    public int getItemViewType(int position) {
       return position;
    }


    @Override
    public long getItemId(int position) {
      return  position;
    }

    @Override
    public int getItemCount() {
        return option.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView userName, likeCount, dateTxt, user_name, moreCaption, viewComment;
        TextView caption;
        RoundedImageView postPic;
        static ProgressDialog progressDialog;
        ImageView comment, share, more;
        static Context cxt;
        ImageView likeButton;
        CircleImageView profilePic;

        Dialog dialog;
        TextView text_post,moreTextPost;
        RelativeLayout textPostLay;

        public ViewHolder(@NonNull @NotNull View itemView, Context context) {
            super(itemView);
            cxt =context;
            progressDialog = new ProgressDialog(context);

            userName = itemView.findViewById(R.id.name);
            caption = itemView.findViewById(R.id.caption);
            likeCount = itemView.findViewById(R.id.likesCount);
            dateTxt = itemView.findViewById(R.id.time);
            user_name = itemView.findViewById(R.id.user_name);
            moreCaption = itemView.findViewById(R.id.moreCaption);
            viewComment = itemView.findViewById(R.id.viewComments);
            postPic = itemView.findViewById(R.id.post_img);
            likeButton = itemView.findViewById(R.id.like);
            comment = itemView.findViewById(R.id.comment);
            share = itemView.findViewById(R.id.share);
            more = itemView.findViewById(R.id.more);
            profilePic = itemView.findViewById(R.id.imgProfilePic);

            dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setContentView(R.layout.progress_dialog);
            text_post = itemView.findViewById(R.id.text_post);

            textPostLay = itemView.findViewById(R.id.textPostLay);
            moreTextPost = itemView.findViewById(R.id.moreTextPost);
        }

        public void loadUserInfo(final String userID, final PostHolder postHolder){
            Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID",userID);
            query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                @Override
                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                    if (task.isSuccessful()){
                        UserInfo userInfo = new UserInfo();
                        for (DocumentSnapshot documentSnapshot : task.getResult()){
                            userInfo = documentSnapshot.toObject(UserInfo.class);
                        }
                        userName.setText(userInfo.getUserName());
                        caption.setText(Html.fromHtml("<b>" + userInfo.getUserName() + "</b> " + postHolder.getCaption()));

                        try {
                            if (userInfo.getUserProfilePic().equals("")) {
                                loadProfilePic(userInfo.getUserName());
                            } else{
                                Glide.with(profilePic.getContext()).load(userInfo.getUserProfilePic()).into(profilePic);
                            }
                        }catch (Exception e){
                            Log.d("Exception", "onComplete: "+e.getLocalizedMessage());
                        }

                    }
                }
            });
        }

            public void countLikes(final TextView likeCount, String postId) {
                DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Likes").child(postId);
                reference.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.getChildrenCount() == 1){
                            likeCount.setText(dataSnapshot.getChildrenCount()+" Like");
                        }else{
                            likeCount.setText(dataSnapshot.getChildrenCount()+" Like");
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });
            }

        private void loadProfilePic(String userName) {
            char first = userName.charAt(0);
            Log.d("ASFAAAAAFAF", "loadProfilePic: "+first);
            switch (first){
                case 'A' :
                case 'a' :
                    Glide.with(cxt).load(R.drawable.ic_a).into(profilePic);
                    break;
                case 'B' :
                case 'b' :
                    Glide.with(cxt).load(R.drawable.ic_b).into(profilePic);
                    break;
                case 'C' :
                case 'c' :
                    Glide.with(cxt).load(R.drawable.ic_c).into(profilePic);
                    break;
                case 'D' :
                case 'd' :
                    Glide.with(cxt).load(R.drawable.ic_d).into(profilePic);
                    break;
                case 'E' :
                case 'e' :
                    Glide.with(cxt).load(R.drawable.ic_e).into(profilePic);
                    break;
                case 'F' :
                    Glide.with(cxt).load(R.drawable.ic_f).into(profilePic);
                    break;
                case 'f' :
                    Glide.with(cxt).load(R.drawable.ic_f).into(profilePic);
                    break;
                case 'G' :
                    Glide.with(cxt).load(R.drawable.ic_g).into(profilePic);
                    break;
                case 'g' :
                    Glide.with(cxt).load(R.drawable.ic_g).into(profilePic);
                    break;
                case 'H' :
                    Glide.with(cxt).load(R.drawable.ic_h).into(profilePic);
                    break;
                case 'h' :
                    Glide.with(cxt).load(R.drawable.ic_h).into(profilePic);
                    break;
                case 'I' :
                    Glide.with(cxt).load(R.drawable.ic_i).into(profilePic);
                    break;
                case 'i' :
                    Glide.with(cxt).load(R.drawable.ic_i).into(profilePic);
                    break;
                case 'J' :
                    Glide.with(cxt).load(R.drawable.ic_j).into(profilePic);
                    break;
                case 'j' :
                    Glide.with(cxt).load(R.drawable.ic_j).into(profilePic);
                    break;

                case 'K' :
                    Glide.with(cxt).load(R.drawable.ic_k).into(profilePic);
                    break;
                case 'k' :
                    Glide.with(cxt).load(R.drawable.ic_k).into(profilePic);
                    break;
                case 'L' :
                    Glide.with(cxt).load(R.drawable.ic_l).into(profilePic);
                    break;
                case 'l' :
                    Glide.with(cxt).load(R.drawable.ic_l).into(profilePic);
                    break;
                case 'M' :
                    Glide.with(cxt).load(R.drawable.ic_m).into(profilePic);
                    break;
                case 'm' :
                    Glide.with(cxt).load(R.drawable.ic_m).into(profilePic);
                    break;
                case 'N' :
                    Glide.with(cxt).load(R.drawable.ic_n).into(profilePic);
                    break;
                case 'n' :
                    Glide.with(cxt).load(R.drawable.ic_n).into(profilePic);
                    break;
                case 'O' :
                    Glide.with(cxt).load(R.drawable.ic_o).into(profilePic);
                    break;
                case 'o' :
                    Glide.with(cxt).load(R.drawable.ic_o).into(profilePic);
                    break;
                case 'P' :
                    Glide.with(cxt).load(R.drawable.ic_p).into(profilePic);
                    break;
                case 'p' :
                    Glide.with(cxt).load(R.drawable.ic_p).into(profilePic);
                    break;
                case 'Q' :
                    Glide.with(cxt).load(R.drawable.ic_q).into(profilePic);
                    break;
                case 'q' :
                    Glide.with(cxt).load(R.drawable.ic_q).into(profilePic);
                    break;
                case 'R' :
                    Glide.with(cxt).load(R.drawable.ic_r).into(profilePic);
                    break;
                case 'r' :
                    Glide.with(cxt).load(R.drawable.ic_r).into(profilePic);
                    break;
                case 'S' :
                    Glide.with(cxt).load(R.drawable.ic_s).into(profilePic);
                    break;
                case 's' :
                    Glide.with(cxt).load(R.drawable.ic_s).into(profilePic);
                    break;
                case 'T' :
                    Glide.with(cxt).load(R.drawable.ic_t).into(profilePic);
                    break;
                case 't' :
                    Glide.with(cxt).load(R.drawable.ic_t).into(profilePic);
                    break;
                case 'U' :
                    Glide.with(cxt).load(R.drawable.ic_u).into(profilePic);
                    break;
                case 'u' :
                    Glide.with(cxt).load(R.drawable.ic_u).into(profilePic);
                    break;
                case 'V' :
                    Glide.with(cxt).load(R.drawable.ic_v).into(profilePic);
                    break;
                case 'v' :
                    Glide.with(cxt).load(R.drawable.ic_v).into(profilePic);
                    break;
                case 'W' :
                    Glide.with(cxt).load(R.drawable.ic_w).into(profilePic);
                    break;
                case 'w' :
                    Glide.with(cxt).load(R.drawable.ic_w).into(profilePic);
                    break;
                case 'X' :
                    Glide.with(cxt).load(R.drawable.ic_x).into(profilePic);
                    break;
                case 'x' :
                    Glide.with(cxt).load(R.drawable.ic_x).into(profilePic);
                    break;
                case 'Y' :
                    Glide.with(cxt).load(R.drawable.ic_y).into(profilePic);
                    break;
                case 'y' :
                    Glide.with(cxt).load(R.drawable.ic_y).into(profilePic);
                    break;
                case 'Z' :
                    Glide.with(cxt).load(R.drawable.ic_z).into(profilePic);
                    break;
                case 'z' :
                    Glide.with(cxt).load(R.drawable.ic_z).into(profilePic);
                    break;
                default:
                    //Glide.with(cxt).load(R.drawable.farmer_profile).into(profilePic);
                    Glide.with(cxt).load(R.drawable.profile_1).into(profilePic);
                    break;
            }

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

        public void sharePost(String imgUri, String caption) {

            progressDialog.setMessage("Loading..");
            progressDialog.show();

            Glide.with(cxt)
                    .asBitmap()
                    .load(imgUri)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            Intent intent=new Intent(Intent.ACTION_SEND);
                            intent.setType("image/jpeg");
                            intent.putExtra(Intent.EXTRA_STREAM,getLoacalBitmapUri(resource,cxt));
                            intent.putExtra(Intent.EXTRA_SUBJECT,"Feed Post");
                            intent.putExtra(Intent.EXTRA_TEXT,caption);

                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            cxt.startActivity(Intent.createChooser(intent,"Share Images"));
                            progressDialog.dismiss();    }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        }

        private Uri getLoacalBitmapUri(Bitmap resource, Context cxt) {
            Uri bitmapUri = null;
            try {
                File file = new File(cxt.getExternalCacheDir(),"share_images_" + System.currentTimeMillis()+".png");
                FileOutputStream out=new FileOutputStream(file);

                resource.compress(Bitmap.CompressFormat.PNG,90,out);

                out.close();
                bitmapUri = Uri.fromFile(file);

            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }

            return bitmapUri;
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
                                "*पोस्ट बघा* :\n "+shareBody+"\n" +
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
    }
}
