package com.iksm.medipresent.db;

// DoctorEntity.java
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "doctors")
public class DoctorEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String doctorName;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DoctorEntity)) return false;
        DoctorEntity other = (DoctorEntity) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
