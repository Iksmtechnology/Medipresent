package com.iksm.medipresent.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iksm.medipresent.db.DoctorEntity;

import java.util.ArrayList;
import java.util.List;

public class DoctorCheckboxAdapter extends RecyclerView.Adapter<DoctorCheckboxAdapter.DoctorViewHolder> {

    private List<DoctorEntity> doctorList;
    private List<Integer> selectedIds = new ArrayList<>();

    public DoctorCheckboxAdapter(List<DoctorEntity> doctorList) {
        this.doctorList = doctorList;
    }

    public List<Integer> getSelectedDoctorIds() {
        return selectedIds;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_multiple_choice, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        DoctorEntity doctor = doctorList.get(position);
        holder.checkBox.setText(doctor.getDoctorName());

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedIds.contains(doctor.getId())) {
                    selectedIds.add(doctor.getId());
                }
            } else {
                selectedIds.remove(Integer.valueOf(doctor.getId()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;

        DoctorViewHolder(View itemView) {
            super(itemView);
            checkBox = (CheckBox) itemView;
        }
    }
}
