package com.iksm.medipresent.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Fts4;

@Entity(tableName = "images_fts")
@Fts4(contentEntity = ImageEntity.class)
public class ImageFtsEntity {
    @ColumnInfo(name = "imagePath")
    public String imagePath;

    @ColumnInfo(name = "ocrText")
    public String ocrText;
}

