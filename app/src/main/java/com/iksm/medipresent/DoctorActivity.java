package com.iksm.medipresent;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.iksm.medipresent.adapters.DoctorAdapter;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.DoctorDao;
import com.iksm.medipresent.db.DoctorEntity;

import java.util.List;
import java.util.concurrent.Executors;

public class DoctorActivity extends AppCompatActivity {

    private DoctorAdapter adapter;
    private DoctorDao doctorDao;
    CardView add;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        add=findViewById(R.id.adddoc);
        RecyclerView recyclerView = findViewById(R.id.recyclerDoctors);
        EditText edtDoctorName = findViewById(R.id.edtDoctorName);



        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DoctorAdapter(this);
        recyclerView.setAdapter(adapter);

        doctorDao = AppDatabase.getInstance(this).doctorDao();

        loadDoctors();

        add.setOnClickListener(v -> {
            String name = edtDoctorName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Enter doctor name", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                doctorDao.insertDoctor(new DoctorEntity(){{
                    doctorName = name;
                }});
                runOnUiThread(() -> {
                    edtDoctorName.setText("");
                    loadDoctors();
                });
            });
        });
    }

    private void loadDoctors() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<DoctorEntity> doctors = doctorDao.getAllDoctors();
            runOnUiThread(() -> adapter.setDoctors(doctors));
        });
    }
}