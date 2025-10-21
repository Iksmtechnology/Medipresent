package com.iksm.medipresent.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ImageDoctorDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertCrossRef(ImageDoctorCrossRef crossRef);

    @Query("SELECT d.* FROM doctors d " +
            "INNER JOIN image_doctor_cross_ref cr ON d.id = cr.doctorId " +
            "WHERE cr.imageId = :imageId")
    List<DoctorEntity> getDoctorsForImage(int imageId);

    @Query("SELECT i.* FROM images i " +
            "INNER JOIN image_doctor_cross_ref cr ON i.id = cr.imageId " +
            "WHERE cr.doctorId = :doctorId")
    List<ImageEntity> getImagesForDoctor(int doctorId);


    @Query("DELETE FROM image_doctor_cross_ref WHERE doctorId = :doctorId AND imageId = :imageId")
    void deleteCrossRef(int doctorId, int imageId);
}
