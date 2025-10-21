// DoctorWithImages.java
package com.iksm.medipresent.db;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;
import java.util.List;

public class DoctorWithImages {
    @Embedded
    public DoctorEntity doctor;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = ImageDoctorCrossRef.class,
                    parentColumn = "doctorId",
                    entityColumn = "imageId"
            )
    )
    public List<ImageEntity> images;
}
