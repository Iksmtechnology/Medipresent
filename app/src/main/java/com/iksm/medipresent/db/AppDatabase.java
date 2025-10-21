package com.iksm.medipresent.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities =
                {
                        ImageEntity.class,
                        ImageFtsEntity.class,
                        DoctorEntity.class,       // added
                        ImageDoctorCrossRef.class // will use later for linking
                },
        version = 1,
        exportSchema = false)

public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract ImageDao imageDao();
    public abstract DoctorDao doctorDao();

    public abstract ImageDoctorDao imageDoctorDao(); // ✅ added

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "ocr_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
