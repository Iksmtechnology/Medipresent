package com.iksm.medipresent.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.iksm.medipresent.ImageViewxx;
import com.iksm.medipresent.R;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.DoctorEntity;
import com.iksm.medipresent.db.ImageDoctorCrossRef;
import com.iksm.medipresent.db.ImageEntity;
import com.stfalcon.imageviewer.StfalconImageViewer;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<ImageEntity> data = new ArrayList<>();
    private AppDatabase db;  // we need DB access

    private OnAddClickListener addClickListener;

    public interface OnAddClickListener {
        void onAddClick(ImageEntity imageEntity);
    }

    public void setOnAddClickListener(OnAddClickListener listener) {
        this.addClickListener = listener;
    }

    public void setData(List<ImageEntity> newData) {
        data = newData;
        notifyDataSetChanged();
    }

    public SearchAdapter(AppDatabase db) {
        this.db = db;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ImageEntity item = data.get(position);
        //holder.textView.setText(item.ocrText);

        Glide.with(holder.imageView.getContext())
                .load(new File(item.imagePath))
                .placeholder(R.drawable.logo)
                .into(holder.imageView);

        holder.viewimg.setOnClickListener(v -> {
//            Intent intent = new Intent(v.getContext(), ImageViewxx.class);
//            intent.putExtra("image_path", item.imagePath); // imagePath from DB
//            v.getContext().startActivity(intent);

//            new StfalconImageViewer.Builder<>(v.getContext(), data, (imageView, imageUrl) ->
//                    Glide.with(v.getContext()).load(new File(item.imagePath)).into(imageView))
//                    .withStartPosition(position) // start from clicked image
//                    .show();

            new StfalconImageViewer.Builder<>(v.getContext(), data, (imageView, imageUrl) ->
                    Glide.with(v.getContext())
                            .load(new File(imageUrl.imagePath)) // use imageUrl from list
                            .into(imageView))
                    .withStartPosition(position) // start from clicked image
                    .show();
        });


        // 🔹 Delete image
        holder.delete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Medicine From Main Data")
                    .setMessage("Do you really want to delete this medicine?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        new Thread(() -> {
                            // delete from DB
                            db.imageDao().deleteById(item.id);

                            // update UI
                            ((Activity) v.getContext()).runOnUiThread(() -> {
                                data.remove(position);
                                notifyItemRemoved(position);
                            });
                        }).start();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (addClickListener != null) {
                    addClickListener.onAddClick(item);
                }
            }
        });


    }

    @Override
    public int getItemCount() {
        return data.size();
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
