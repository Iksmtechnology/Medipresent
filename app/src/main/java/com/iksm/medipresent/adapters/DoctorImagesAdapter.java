package com.iksm.medipresent.adapters;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.iksm.medipresent.ImageViewxx;
import com.iksm.medipresent.R;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.ImageEntity;
import com.stfalcon.imageviewer.StfalconImageViewer;

import java.io.File;
import java.util.List;

public class DoctorImagesAdapter extends RecyclerView.Adapter<DoctorImagesAdapter.ViewHolder> {

    private List<ImageEntity> images;
    private int doctorId;
    private AppDatabase db;

    private OnAddClickListener addClickListener;

    public interface OnAddClickListener {
        void onAddClick(ImageEntity imageEntity);
    }

    public void setOnAddClickListener(OnAddClickListener listener) {
        this.addClickListener = listener;
    }

    public DoctorImagesAdapter(List<ImageEntity> images, int doctorId, AppDatabase db) {
        this.images = images;
        this.doctorId = doctorId;
        this.db = db;
    }

    public void setData(List<ImageEntity> newImages) {
        this.images = newImages;
        notifyDataSetChanged();
    }



    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ImageEntity image = images.get(position);

        Glide.with(holder.imageView.getContext())
                .load(new File(image.imagePath))
                .into(holder.imageView);

        holder.viewimg.setOnClickListener(v -> {

//            new StfalconImageViewer.Builder<>(v.getContext(), images, (imageView, imageUrl) ->
//                    Glide.with(v.getContext()).load(new File(image.imagePath)).into(imageView))
//                    .withStartPosition(position) // start from clicked image
//                    .show();

            new StfalconImageViewer.Builder<>(v.getContext(), images, (imageView, imageUrl) ->
                    Glide.with(v.getContext())
                            .load(new File(imageUrl.imagePath)) // use imageUrl from list
                            .into(imageView))
                    .withStartPosition(position) // start from clicked image
                    .show();


        });

        holder.add.setText("Remove");

        holder.add.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Remove Medicine")
                    .setMessage("Do you really want to remove this medicine from this doctor?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        new Thread(() -> {
                            db.imageDoctorDao().deleteCrossRef(doctorId, image.id);

                            ((Activity) v.getContext()).runOnUiThread(() -> {
                                images.remove(position);
                                notifyItemRemoved(position);
                            });
                        }).start();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        //  TextView textView;
        Button viewimg,add;

        CardView delete;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            viewimg = itemView.findViewById(R.id.viewImg);
            add = itemView.findViewById(R.id.addImg);
            delete = itemView.findViewById(R.id.clkcard);
        }
    }
}
