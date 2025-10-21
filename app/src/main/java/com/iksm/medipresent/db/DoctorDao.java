// DoctorDao.java
package com.iksm.medipresent.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface DoctorDao {

    @Insert
    long insertDoctor(DoctorEntity doctor);

    @Query("SELECT * FROM doctors ORDER BY doctorName ASC")
    List<DoctorEntity> getAllDoctors();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertImageDoctorCrossRef(ImageDoctorCrossRef ref);

    @Transaction
    @Query("SELECT * FROM doctors WHERE id = :doctorId")
    DoctorWithImages getDoctorWithImages(int doctorId);

    // ✅ Unlink image from doctor
    @Query("DELETE FROM image_doctor_cross_ref WHERE doctorId = :doctorId AND imageId = :imageId")
    void deleteImageDoctorCrossRef(int doctorId, int imageId);

}
