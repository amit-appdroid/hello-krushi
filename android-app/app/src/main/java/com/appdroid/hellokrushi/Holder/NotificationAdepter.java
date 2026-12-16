package com.appdroid.hellokrushi.Holder;

import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.NotificationsList;
import com.appdroid.hellokrushi.Activities.SoloPostActivity;
import com.appdroid.hellokrushi.Activities.UserProfile;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class NotificationAdepter extends RecyclerView.Adapter<NotificationAdepter.ViewHolder> {

    private static final String TAG = "NotificationAdepter";
    Context context;
    List<NotificationHolder> list;
    Date today;

    public NotificationAdepter(Context context, List<NotificationHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
      View view = LayoutInflater.from(context).inflate(R.layout.notification_item,parent,false);
      today = new Date();
      return new NotificationAdepter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationHolder notificationHolder = list.get(position);
        holder.getUserInfo(notificationHolder);
        holder.getPostInfo(notificationHolder);


        holder.image_profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, UserProfile.class);
                intent.putExtra("UserId", notificationHolder.getCommenterUserId());
                context.startActivity(intent);
            }
        });

        holder.post_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, SoloPostActivity.class);
                intent.putExtra("postId",notificationHolder.getPostId());
                intent.putExtra("postUserId",FirebaseAuth.getInstance().getCurrentUser().getUid());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override

    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        CircleImageView image_profile;
        TextView userWithMassage, dateNTime;
        ImageView post_image;
        public ViewHolder(@NonNull View view) {
            super(view);
            image_profile = view.findViewById(R.id.image_profile);
            userWithMassage = view.findViewById(R.id.user);
            post_image = view.findViewById(R.id.post_image);
            dateNTime = view.findViewById(R.id.dateAndTime);
        }

        private void loadPicForPostHolder(String userName) {
            char first = userName.charAt(0);

            switch (first){
                case 'A' :
                case 'a' :
                    Glide.with(context).load(R.drawable.ic_a).into(image_profile);
                    break;
                case 'B' :
                case 'b' :
                    Glide.with(context).load(R.drawable.ic_b).into(image_profile);
                    break;
                case 'C' :
                case 'c' :
                    Glide.with(context).load(R.drawable.ic_c).into(image_profile);
                    break;
                case 'D' :
                case 'd' :
                    Glide.with(context).load(R.drawable.ic_d).into(image_profile);
                    break;
                case 'E' :
                case 'e' :
                    Glide.with(context).load(R.drawable.ic_e).into(image_profile);
                    break;
                case 'F' :
                    Glide.with(context).load(R.drawable.ic_f).into(image_profile);
                    break;
                case 'f' :
                    Glide.with(context).load(R.drawable.ic_f).into(image_profile);
                    break;
                case 'G' :
                    Glide.with(context).load(R.drawable.ic_g).into(image_profile);
                    break;
                case 'g' :
                    Glide.with(context).load(R.drawable.ic_g).into(image_profile);
                    break;
                case 'H' :
                    Glide.with(context).load(R.drawable.ic_h).into(image_profile);
                    break;
                case 'h' :
                    Glide.with(context).load(R.drawable.ic_h).into(image_profile);
                    break;
                case 'I' :
                    Glide.with(context).load(R.drawable.ic_i).into(image_profile);
                    break;
                case 'i' :
                    Glide.with(context).load(R.drawable.ic_i).into(image_profile);
                    break;
                case 'J' :
                    Glide.with(context).load(R.drawable.ic_j).into(image_profile);
                    break;
                case 'j' :
                    Glide.with(context).load(R.drawable.ic_j).into(image_profile);
                    break;

                case 'K' :
                    Glide.with(context).load(R.drawable.ic_k).into(image_profile);
                    break;
                case 'k' :
                    Glide.with(context).load(R.drawable.ic_k).into(image_profile);
                    break;
                case 'L' :
                    Glide.with(context).load(R.drawable.ic_l).into(image_profile);
                    break;
                case 'l' :
                    Glide.with(context).load(R.drawable.ic_l).into(image_profile);
                    break;
                case 'M' :
                    Glide.with(context).load(R.drawable.ic_m).into(image_profile);
                    break;
                case 'm' :
                    Glide.with(context).load(R.drawable.ic_m).into(image_profile);
                    break;
                case 'N' :
                    Glide.with(context).load(R.drawable.ic_n).into(image_profile);
                    break;
                case 'n' :
                    Glide.with(context).load(R.drawable.ic_n).into(image_profile);
                    break;
                case 'O' :
                    Glide.with(context).load(R.drawable.ic_o).into(image_profile);
                    break;
                case 'o' :
                    Glide.with(context).load(R.drawable.ic_o).into(image_profile);
                    break;
                case 'P' :
                    Glide.with(context).load(R.drawable.ic_p).into(image_profile);
                    break;
                case 'p' :
                    Glide.with(context).load(R.drawable.ic_p).into(image_profile);
                    break;
                case 'Q' :
                    Glide.with(context).load(R.drawable.ic_q).into(image_profile);
                    break;
                case 'q' :
                    Glide.with(context).load(R.drawable.ic_q).into(image_profile);
                    break;
                case 'R' :
                    Glide.with(context).load(R.drawable.ic_r).into(image_profile);
                    break;
                case 'r' :
                    Glide.with(context).load(R.drawable.ic_r).into(image_profile);
                    break;
                case 'S' :
                    Glide.with(context).load(R.drawable.ic_s).into(image_profile);
                    break;
                case 's' :
                    Glide.with(context).load(R.drawable.ic_s).into(image_profile);
                    break;
                case 'T' :
                    Glide.with(context).load(R.drawable.ic_t).into(image_profile);
                    break;
                case 't' :
                    Glide.with(context).load(R.drawable.ic_t).into(image_profile);
                    break;
                case 'U' :
                    Glide.with(context).load(R.drawable.ic_u).into(image_profile);
                    break;
                case 'u' :
                    Glide.with(context).load(R.drawable.ic_u).into(image_profile);
                    break;
                case 'V' :
                    Glide.with(context).load(R.drawable.ic_v).into(image_profile);
                    break;
                case 'v' :
                    Glide.with(context).load(R.drawable.ic_v).into(image_profile);
                    break;
                case 'W' :
                    Glide.with(context).load(R.drawable.ic_w).into(image_profile);
                    break;
                case 'w' :
                    Glide.with(context).load(R.drawable.ic_w).into(image_profile);
                    break;
                case 'X' :
                    Glide.with(context).load(R.drawable.ic_x).into(image_profile);
                    break;
                case 'x' :
                    Glide.with(context).load(R.drawable.ic_x).into(image_profile);
                    break;
                case 'Y' :
                    Glide.with(context).load(R.drawable.ic_y).into(image_profile);
                    break;
                case 'y' :
                    Glide.with(context).load(R.drawable.ic_y).into(image_profile);
                    break;
                case 'Z' :
                    Glide.with(context).load(R.drawable.ic_z).into(image_profile);
                    break;
                case 'z' :
                    Glide.with(context).load(R.drawable.ic_z).into(image_profile);
                    break;
                default:

                    break;
            }

        }
        

        public void getUserInfo(NotificationHolder notificationHolder) {
            Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID",notificationHolder.getCommenterUserId()).limit(1);
            query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                @Override
                public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                    for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()) {
                       UserInfo userInfo = documentSnapshot.toObject(UserInfo.class);
                       
                       if (!userInfo.getUserProfilePic().equals("")){
                           Glide.with(context).load(userInfo.getUserProfilePic()).into(image_profile);
                       }else {
                           loadPicForPostHolder(userInfo.getUserName());
                       }
                       
                        
                        Log.d(TAG, "onSuccess:"+userInfo.getUserProfilePic());
                        userWithMassage.setText(Html.fromHtml("<b>"+userInfo.getUserName()+"</b>")+" "+notificationHolder.getMassage());

                        Date date = notificationHolder.getDate();
                        //String dateTxt = DateFormat.getDateTimeInstance().format(date);
                        String mainDate = DateFormat.getDateInstance().format(date);

                        final long holderTime = notificationHolder.getDate().getTime();
                        long todayTime = today.getTime();
                        long difference = todayTime - holderTime;

                        int numOfDay = (int) (difference/(1000*60*60*24));
                        int min = (int) (difference/(1000*60));
                        int hours = (int) (difference/(1000*60*60));

                        if (min>=60){
                            if (hours >= 24){
                                if (numOfDay>=2){
                                    dateNTime.setText(mainDate);
                                }else {
                                    dateNTime.setText(numOfDay+" दिवसांपूर्वी");
                                }
                            }else {
                                dateNTime.setText(hours+" तासांपूर्वी");
                            }
                        }else if (min == 0){
                            dateNTime.setText("काही क्षणांपूर्वी");
                        }else {
                            dateNTime.setText(min+" मिनिटांपूर्वी");
                        }

                    }
                }
            });

        }

        public void getPostInfo(NotificationHolder notificationHolder) {
            DocumentReference firestore = FirebaseFirestore.getInstance().collection("postFeedData").document(notificationHolder.getPostId());
            firestore.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                @Override
                public void onSuccess(DocumentSnapshot documentSnapshot) {
                        PostHolder postHolder  = documentSnapshot.toObject(PostHolder.class);

                        if (postHolder != null){
                            Glide.with(context).load(postHolder.getImgUri()).into(post_image);
                        }


                }
            });
        }
    }
}
