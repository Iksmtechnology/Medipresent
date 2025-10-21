package com.iksm.medipresent;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.iksm.medipresent.adapters.SearchAdapter;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.DoctorEntity;
import com.iksm.medipresent.db.ImageDoctorCrossRef;
import com.iksm.medipresent.db.ImageEntity;

import java.util.List;

public class ViewData extends AppCompatActivity {

    private EditText searchBox;
    private RecyclerView recyclerView;
    private SearchAdapter adapter;
    private AppDatabase db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_view_data);

        searchBox = findViewById(R.id.searchBox);
        recyclerView = findViewById(R.id.recyclerView);

        db = AppDatabase.getInstance(this);

        adapter = new SearchAdapter(db);

        adapter.setOnAddClickListener(imageEntity -> {
            showLinkDialog(imageEntity);
        });

        int numberOfColumns = 3; // number of columns in the grid
        recyclerView.setLayoutManager(new GridLayoutManager(this, numberOfColumns));
        recyclerView.setAdapter(adapter);

        loadAllImages();

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().isEmpty()) {
                    loadAllImages(); // if search empty, reload all
                } else {
                    performSearch(s.toString());
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch(String query) {
        new Thread(() -> {
            List<ImageEntity> results = db.imageDao().search(query + "*"); // partial match
            runOnUiThread(() -> adapter.setData(results));
        }).start();
    }

    private void loadAllImages() {
        new Thread(() -> {
            List<ImageEntity> allImages = db.imageDao().getAllImages(); // make sure DAO has this
            runOnUiThread(() -> adapter.setData(allImages));
        }).start();
    }

    private void showLinkDialog(ImageEntity imageEntity) {
        new Thread(() -> {
            // Get all doctors
            List<DoctorEntity> allDoctors = db.doctorDao().getAllDoctors();

            // Get already linked doctors for this image
            List<DoctorEntity> linkedDoctors = db.imageDoctorDao().getDoctorsForImage(imageEntity.id);

            // Remove already linked doctors
            allDoctors.removeAll(linkedDoctors);

            runOnUiThread(() -> {
                if (allDoctors.isEmpty()) {
                    new AlertDialog.Builder(this)
                            .setMessage("This medicine is already linked to all doctors.")
                            .setPositiveButton("OK", null)
                            .show();
                    return;
                }

                String[] doctorNames = new String[allDoctors.size()];
                boolean[] checkedItems = new boolean[allDoctors.size()];

                for (int i = 0; i < allDoctors.size(); i++) {
                    doctorNames[i] = allDoctors.get(i).getDoctorName();
                }

                new AlertDialog.Builder(this)
                        .setTitle("Assign Medicine to Doctor(s)")
                        .setMultiChoiceItems(doctorNames, checkedItems, (dialog, which, isChecked) -> {
                            checkedItems[which] = isChecked;
                        })
                        .setPositiveButton("Save", (dialog, which) -> {
                            new Thread(() -> {
                                for (int i = 0; i < checkedItems.length; i++) {
                                    if (checkedItems[i]) {
                                        DoctorEntity selectedDoctor = allDoctors.get(i);
                                        db.imageDoctorDao().insertCrossRef(
                                                new ImageDoctorCrossRef(imageEntity.id, selectedDoctor.id)
                                        );
                                    }
                                }
                            }).start();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }).start();
    }

}

