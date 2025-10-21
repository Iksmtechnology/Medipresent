package com.iksm.medipresent.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.iksm.medipresent.R;
import com.iksm.medipresent.models.ImgData1;

import java.util.List;

public class ImgImportAdapter extends RecyclerView.Adapter<ImgImportAdapter.ViewHolder> {
    private Context context;
    private List<ImgData1> imgList;
    private OnImagesUpdatedListener listener;

    public ImgImportAdapter(Context context, List<ImgData1> imgList, OnImagesUpdatedListener listener) {
        this.context = context;
        this.imgList = imgList;
        this.listener = listener;
    }

    public void addImages(List<ImgData1> newImages) {
        imgList.addAll(newImages);
        notifyDataSetChanged();
        if (listener != null) {
            listener.onImagesUpdated(imgList);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.imgshow, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ImgData1 data = imgList.get(position);

        // load image with Glide
        Glide.with(context)
                .load(data.getUri())
                .centerCrop()
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return imgList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.img);
        }
    }

    public interface OnImagesUpdatedListener {
        void onImagesUpdated(List<ImgData1> updatedList);
    }
}
