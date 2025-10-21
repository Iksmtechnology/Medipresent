package com.iksm.medipresent;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.iksm.medipresent.adapters.ImgImportAdapter;
import com.iksm.medipresent.db.AppDatabase;
import com.iksm.medipresent.db.ImageEntity;
import com.iksm.medipresent.models.ImgData1;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ImportData extends AppCompatActivity {
    private AppDatabase db;
    CardView save,select;
    RecyclerView rdata;

    RelativeLayout rv;
    TextView cnt;

    private List<ImgData1> imgList = new ArrayList<>();
    private List<ImgData1> imgListNew = new ArrayList<>();
    private ImgImportAdapter adapter;

    private final ActivityResultLauncher<String[]> pickImages =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                if (uris != null && !uris.isEmpty()) {
                    imgListNew.clear();
                    List<ImgData1> newImages = new ArrayList<>();
                    for (Uri uri : uris) {
                        newImages.add(new ImgData1(uri));
                        imgListNew.add(new ImgData1(uri));
                    }
                    Log.d("fdfdsfdsfdfsad",""+newImages.size());
                    adapter.addImages(newImages); // update adapter
                }
            });

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_import_data);

        db = AppDatabase.getInstance(this);

        save=findViewById(R.id.save);
        select=findViewById(R.id.select);
        //rv=findViewById(R.id.rv);
        rdata=findViewById(R.id.rdata);
        cnt=findViewById(R.id.count);

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
        }

        select.setOnClickListener(v -> pickImages.launch(new String[]{"image/*"}));

        adapter = new ImgImportAdapter(this, imgList, updatedList -> {
            // Callback if needed
            cnt.setText("Selected Images Total Count : "+String.valueOf(updatedList.size()));
        });

        int numberOfColumns = 4; // number of columns in the grid
        rdata.setLayoutManager(new GridLayoutManager(this, numberOfColumns));
        rdata.setAdapter(adapter);

        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!imgListNew.isEmpty()){
                    int x=0;
                    for (ImgData1 imgData1:imgListNew){
                        Uri uri=imgData1.getUri();
                        processImage(uri);
                        if(x++==imgListNew.size()-1){
                            Toast.makeText(ImportData.this, "Data Imported Successfully", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        });

    }

    private void processImage(Uri uri) {
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    .process(image)
                    .addOnSuccessListener(result -> saveToDb(copyToLocal(uri), result.getText()))
                    .addOnFailureListener(Throwable::printStackTrace);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String copyToLocal(Uri uri) {
        try {
            String fileName = getFileName(uri);
            File file = new File(this.getFilesDir(), fileName);
            try (InputStream in = this.getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(file)) {
                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
            }
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getFileName(Uri uri) {
        String result = "image_" + System.currentTimeMillis() + ".jpg";
        try (android.database.Cursor cursor = this.getContentResolver()
                .query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) result = cursor.getString(nameIndex);
            }
        }
        return result;
    }

    private void saveToDb(String path, String text) {
        new Thread(() -> {
            ImageEntity entity = new ImageEntity();
            entity.imagePath = path;
            entity.ocrText = text;
            db.imageDao().insertImage(entity);
            //Toast.makeText(this, "Image Saved", Toast.LENGTH_SHORT).show();
            Log.d("dsadsadd","p : "+path+",  t: "+text);
        }).start();
    }
}