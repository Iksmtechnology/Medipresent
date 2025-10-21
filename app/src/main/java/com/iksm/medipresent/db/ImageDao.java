package com.iksm.medipresent.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ImageDao {
    @Insert
    long insertImage(ImageEntity image);

    @Query("SELECT images.* FROM images " +
            "JOIN images_fts ON images.id = images_fts.rowid " +
            "WHERE images_fts MATCH :query")
    List<ImageEntity> search(String query);

    // 🔹 Load all images
    @Query("SELECT * FROM images")
    List<ImageEntity> getAllImages();

    // 🔹 Delete image by id
    @Query("DELETE FROM images WHERE id = :id")
    void deleteById(long id);

    // 🔹 Optional: delete all images
    @Query("DELETE FROM images")
    void deleteAll();



}



