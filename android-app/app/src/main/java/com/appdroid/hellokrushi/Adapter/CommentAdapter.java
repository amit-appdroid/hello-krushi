package com.appdroid.hellokrushi.Adapter;

import static com.appdroid.hellokrushi.Adapter.PostShowingAdapter.ViewHolder.cxt;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.UserProfile;
import com.appdroid.hellokrushi.Holder.CommentHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {

    List<CommentHolder> list;
    Context ctx;
    String postOwnerUserID,postID;

    String currentUserID;
    public CommentAdapter(List<CommentHolder> list, Context context, String postID, String postUserID) {
        this.list = list;
        this.ctx = context;
        this.postOwnerUserID = postUserID;
        this.postID = postID;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(ctx).inflate(R.layout.comment_item,parent,false);
        currentUserID = FirebaseAuth.getInstance().getUid();
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
        final CommentHolder commentHolder = list.get(position);
        holder.comment.setText(commentHolder.getComment());
        holder.placeUserData(commentHolder.getPublished());
        holder.setTime(commentHolder.getTime());


        if (!commentHolder.getPublished().equals(currentUserID)){
            holder.optionMenu.setVisibility(View.GONE);
        }

        if (postOwnerUserID.equals(currentUserID)){
            holder.optionMenu.setVisibility(View.VISIBLE);
        }

        holder.optionMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("KKKKKKKKAAAAA", "onMenuItemClick: ");

                PopupMenu popupMenu = new PopupMenu(ctx,holder.optionMenu);
                popupMenu.inflate(R.menu.comment_more_options);

                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()) {
                            case R.id.deleteComment:
                                Log.d("KKKKKKKKAAAAA", "in comment delete");
                                deleteComment(commentHolder.getComment());
                                return true;
                            default:
                                return false;
                        }
                    }
                });
                popupMenu.show();
            }
        });

        holder.profilePic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String postUser = commentHolder.getPublished();

                Intent i = new Intent(ctx, UserProfile.class);
                i.putExtra("UserId",postUser);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);

            }
        });
        holder.username.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String postUser = commentHolder.getPublished();

                Intent i = new Intent(ctx, UserProfile.class);
                i.putExtra("UserId",postUser);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);

            }
        });

    }

    private void deleteComment(String comment) {
        Log.d("KKKKKKKKAAAAA", "in delete coment");
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference();
        com.google.firebase.database.Query query = databaseReference.child("Comments").child(postID).orderByChild("comment").equalTo(comment);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot appleSnapshot: snapshot.getChildren()) {
                    CommentHolder commentHolder = appleSnapshot.getValue(CommentHolder.class);
                    if (commentHolder.getPublished().equals(currentUserID)){
                        appleSnapshot.getRef().removeValue();
                    }else if (postOwnerUserID.equals(currentUserID)){
                        appleSnapshot.getRef().removeValue();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("KKKKKKKKAAAAA", "in delete coment"+error.getDetails());
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public CircleImageView profilePic;
        public TextView username, comment, time;
        public ImageView optionMenu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            profilePic = (CircleImageView)itemView.findViewById(R.id.img_profile);
            username = (TextView)itemView.findViewById(R.id.name);
            comment = (TextView)itemView.findViewById(R.id.commentText);
            time = (TextView)itemView.findViewById(R.id.commentTime);
            optionMenu = itemView.findViewById(R.id.more);
        }

        private void loadProfilePic(String userName) {
            char first = userName.charAt(0);

            switch (first){
                case 'A' :
                case 'a' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_a).into(profilePic);
                    break;
                case 'B' :
                case 'b' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_b).into(profilePic);
                    break;
                case 'C' :
                case 'c' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_c).into(profilePic);
                    break;
                case 'D' :
                case 'd' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_d).into(profilePic);
                    break;
                case 'E' :
                case 'e' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_e).into(profilePic);
                    break;
                case 'F' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_f).into(profilePic);
                    break;
                case 'f' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_f).into(profilePic);
                    break;
                case 'G' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_g).into(profilePic);
                    break;
                case 'g' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_g).into(profilePic);
                    break;
                case 'H' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_h).into(profilePic);
                    break;
                case 'h' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_h).into(profilePic);
                    break;
                case 'I' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_i).into(profilePic);
                    break;
                case 'i' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_i).into(profilePic);
                    break;
                case 'J' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_j).into(profilePic);
                    break;
                case 'j' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_j).into(profilePic);
                    break;

                case 'K' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_k).into(profilePic);
                    break;
                case 'k' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_k).into(profilePic);
                    break;
                case 'L' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_l).into(profilePic);
                    break;
                case 'l' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_l).into(profilePic);
                    break;
                case 'M' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_m).into(profilePic);
                    break;
                case 'm' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_m).into(profilePic);
                    break;
                case 'N' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_n).into(profilePic);
                    break;
                case 'n' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_n).into(profilePic);
                    break;
                case 'O' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_o).into(profilePic);
                    break;
                case 'o' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_o).into(profilePic);
                    break;
                case 'P' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_p).into(profilePic);
                    break;
                case 'p' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_p).into(profilePic);
                    break;
                case 'Q' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_q).into(profilePic);
                    break;
                case 'q' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_q).into(profilePic);
                    break;
                case 'R' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_r).into(profilePic);
                    break;
                case 'r' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_r).into(profilePic);
                    break;
                case 'S' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_s).into(profilePic);
                    break;
                case 's' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_s).into(profilePic);
                    break;
                case 'T' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_t).into(profilePic);
                    break;
                case 't' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_t).into(profilePic);
                    break;
                case 'U' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_u).into(profilePic);
                    break;
                case 'u' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_u).into(profilePic);
                    break;
                case 'V' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_v).into(profilePic);
                    break;
                case 'v' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_v).into(profilePic);
                    break;
                case 'W' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_w).into(profilePic);
                    break;
                case 'w' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_w).into(profilePic);
                    break;
                case 'X' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_x).into(profilePic);
                    break;
                case 'x' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_x).into(profilePic);
                    break;
                case 'Y' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_y).into(profilePic);
                    break;
                case 'y' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_y).into(profilePic);
                    break;
                case 'Z' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_z).into(profilePic);
                    break;
                case 'z' :
                    Glide.with(profilePic.getContext()).load(R.drawable.ic_z).into(profilePic);
                    break;
                default:

                    break;
            }

        }


        public void placeUserData(String uid) {
            Query query = FirebaseFirestore.getInstance().collection("Userinfo")
                    .whereEqualTo("userID",uid);
            query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                @Override
                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                    if (task.isSuccessful()){
                        UserInfo userInfo = new UserInfo();
                        for (DocumentSnapshot documentSnapshot :task.getResult()){
                            userInfo = documentSnapshot.toObject(UserInfo.class);
                        }
                        username.setText(userInfo.getUserName());

                        try {
                            if (!userInfo.getUserProfilePic().equals("")) {
                                Glide.with(profilePic.getContext()).load(userInfo.getUserProfilePic()).into(profilePic);
                            }else {
                                loadProfilePic(userInfo.getUserName());
                            }
                        }catch (Exception e){
                            Log.d("PSALPPPPPALSP", "onComplete: "+e.getLocalizedMessage());
                        }

                    }
                }
            });
        }

        public void setTime(long CommentTime) {
            Date today = new Date();
            Date date = (new Date(CommentTime));
            //Log.d("TAG", "onComplete: "+date);
            String mainDate = DateFormat.getDateInstance().format(date);

            final long holderTime = date.getTime();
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
                        time.setText(numOfDay+R.string.day_ago);
                    }
                }else {
                    time.setText(hours+R.string.hour_ago);
                }

            }else if (min == 0){
                time.setText(R.string.a_seconds_ago);
            }else if (min<10){
                time.setText(min+R.string.minutes_ago);
            }
        }
    }
}
