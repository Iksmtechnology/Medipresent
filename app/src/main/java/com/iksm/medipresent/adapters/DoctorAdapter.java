// DoctorAdapter.java
package com.iksm.medipresent.adapters;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.iksm.medipresent.DoctorDetail;
import com.iksm.medipresent.R;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.DoctorEntity;
import java.util.ArrayList;
import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    Context context;
    private List<DoctorEntity> doctors = new ArrayList<>();

    private AppDatabase db;

    public DoctorAdapter(Context context) {
        this.context = context;
        db = AppDatabase.getInstance(context);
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
        

        holder.editx.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEditDialog(doctor, position);
            }
        });

        holder.netx.setOnClickListener(new View.OnClickListener() {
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
        ImageView editx, netx;
        DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDoctorName = itemView.findViewById(R.id.txtDoctorName);
            clickd = itemView.findViewById(R.id.clcik);
            editx = itemView.findViewById(R.id.editbxx);
            netx = itemView.findViewById(R.id.netx);

        }
    }

    private void showEditDialog(DoctorEntity doctor, int position) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.doctorupdate);

        EditText etDoctorName = dialog.findViewById(R.id.edtDoctorName);
        Button btnUpdate = dialog.findViewById(R.id.btnUpdate);
        Button btnDelete = dialog.findViewById(R.id.btnDelete);
        Button btncancel = dialog.findViewById(R.id.btnCancel);

        etDoctorName.setText(doctor.doctorName);

        btnUpdate.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Update Doctor Details")
                    .setMessage("Do you really want to update this doctor details?")
                    .setPositiveButton("Update", (dialogx, which) -> {
                        String updatedName = etDoctorName.getText().toString().trim();
                        if (!updatedName.isEmpty()) {
                            new Thread(() -> {
                                db.doctorDao().updateDoctorById(doctor.id, updatedName);
                            }).start();
                            doctor.doctorName = updatedName;
                            doctors.set(position, doctor);
                            notifyItemChanged(position);
                            dialog.dismiss();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Doctor From Main Data")
                    .setMessage("Do you really want to delete this doctor data?")
                    .setPositiveButton("Delete", (dialogx, which) -> {
                        new Thread(() -> {
                            db.doctorDao().deleteDoctorById(doctor.id);
                        }).start();
                        doctors.remove(position);
                        notifyItemRemoved(position);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btncancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }


}
