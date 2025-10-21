// DoctorAdapter.java
package com.iksm.medipresent.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.iksm.medipresent.DoctorDetail;
import com.iksm.medipresent.R;
import com.iksm.medipresent.db.DoctorEntity;
import java.util.ArrayList;
import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    Context context;
    private List<DoctorEntity> doctors = new ArrayList<>();

    public DoctorAdapter(Context context) {
        this.context = context;
    }

    public void setDoctors(List<DoctorEntity> doctorList) {
        this.doctors = doctorList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor, parent, false);
        return new DoctorViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        DoctorEntity doctor = doctors.get(position);
        holder.txtDoctorName.setText(doctor.doctorName);

        holder.clickd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, DoctorDetail.class);
                intent.putExtra("doctor_id", doctor.id);
                intent.putExtra("doctor_name", doctor.doctorName);
                context.startActivity(intent);

            }
        });

        // later: add click to open DoctorDetailActivity
    }

    @Override
    public int getItemCount() {
        return doctors.size();
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView txtDoctorName;
        CardView clickd;
        DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDoctorName = itemView.findViewById(R.id.txtDoctorName);
            clickd = itemView.findViewById(R.id.clcik);

        }
    }
}
