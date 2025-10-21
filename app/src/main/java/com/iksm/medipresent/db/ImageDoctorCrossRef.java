// ImageDoctorCrossRef.java
package com.iksm.medipresent.db;

import androidx.room.Entity;

@Entity(
        tableName = "image_doctor_cross_ref",
        primaryKeys = {"imageId", "doctorId"}
)


public class ImageDoctorCrossRef {
    public int imageId;
    public int doctorId;

    public ImageDoctorCrossRef(int imageId, int doctorId) {
        this.imageId = imageId;
        this.doctorId = doctorId;
    }
}

