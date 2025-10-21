package com.iksm.medipresent;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.iksm.medipresent.adapters.DoctorImagesAdapter;
import com.iksm.medipresent.adapters.SearchAdapter;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.DoctorWithImages;

import java.util.ArrayList;

public class DoctorDetail extends AppCompatActivity {
    TextView Dname;
    RecyclerView recyclerView;
    DoctorImagesAdapter adapter;
    AppDatabase db;
    int doctorId;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor_detail);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        Dname=findViewById(R.id.dname);

        Intent intent = getIntent();
        int doctorId = intent.getIntExtra("doctor_id", -1);   // ✅ int fetch
        String doctorName = intent.getStringExtra("doctor_name"); // ✅ string fetch

        //Toast.makeText(this, ""+doctorId, Toast.LENGTH_SHORT).show();
        if (doctorId == -1) {
            Log.e("DoctorDetail", "Doctor ID not passed properly!");
        }

        if (doctorName != null) {
            Dname.setText(doctorName);
        }

        db = AppDatabase.getInstance(this);

        recyclerView = findViewById(R.id.recyclerViewxx);

        adapter = new DoctorImagesAdapter(new ArrayList<>(), doctorId, db);

        int numberOfColumns = 3; // number of columns in the grid
        recyclerView.setLayoutManager(new GridLayoutManager(this, numberOfColumns));
        recyclerView.setAdapter(adapter);

        loadData(doctorId);
    }

    private void loadData(int did) {
        new Thread(() -> {
            DoctorWithImages doctorWithImages = db.doctorDao().getDoctorWithImages(did);
            runOnUiThread(() -> {
                if (doctorWithImages != null) {
                    adapter.setData(doctorWithImages.images);
                }
            });
        }).start();
    }
}