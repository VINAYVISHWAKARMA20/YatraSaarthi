package com.sih.touristsafety.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.sih.touristsafety.model.TimelineEvent;

import java.util.ArrayList;
import java.util.List;

public class SafetyDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "yatrasaarthi_safety.db";
    private static final int DATABASE_VERSION = 2;

    // Table 1: Safety Records
    public static final String TABLE_RECORDS = "safety_records";
    public static final String COL_REC_ID = "id";
    public static final String COL_REC_TIME = "timestamp";
    public static final String COL_REC_ACTION = "action";
    public static final String COL_REC_STATE = "state";
    public static final String COL_REC_JRI = "risk_score";
    public static final String COL_REC_NOTES = "notes";

    // Table 2: Active Routes
    public static final String TABLE_ROUTES = "routes";
    public static final String COL_ROUTE_ID = "id";
    public static final String COL_ROUTE_ORIGIN = "origin";
    public static final String COL_ROUTE_DESTINATION = "destination";
    public static final String COL_ROUTE_START_TIME = "start_time";
    public static final String COL_ROUTE_ETA = "eta";
    public static final String COL_ROUTE_CHECKPOINT = "next_checkpoint";

    // Table 3: Emergency Profile
    public static final String TABLE_PROFILE = "emergency_profile";
    public static final String COL_PROF_NAME = "tourist_name";
    public static final String COL_PROF_ID = "tourist_id";
    public static final String COL_PROF_BLOOD = "blood_group";
    public static final String COL_PROF_ALLERGIES = "allergies";
    public static final String COL_PROF_CONDITIONS = "medical_conditions";
    public static final String COL_PROF_CONTACT = "emergency_contact";

    private static SafetyDbHelper instance;

    public static synchronized SafetyDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new SafetyDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private SafetyDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createRecords = "CREATE TABLE " + TABLE_RECORDS + " (" +
                COL_REC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_REC_TIME + " TEXT, " +
                COL_REC_ACTION + " TEXT, " +
                COL_REC_STATE + " TEXT, " +
                COL_REC_JRI + " INTEGER, " +
                COL_REC_NOTES + " TEXT);";

        String createRoutes = "CREATE TABLE " + TABLE_ROUTES + " (" +
                COL_ROUTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ROUTE_ORIGIN + " TEXT, " +
                COL_ROUTE_DESTINATION + " TEXT, " +
                COL_ROUTE_START_TIME + " TEXT, " +
                COL_ROUTE_ETA + " TEXT, " +
                COL_ROUTE_CHECKPOINT + " TEXT);";

        String createProfile = "CREATE TABLE " + TABLE_PROFILE + " (" +
                COL_PROF_NAME + " TEXT PRIMARY KEY, " +
                COL_PROF_ID + " TEXT, " +
                COL_PROF_BLOOD + " TEXT, " +
                COL_PROF_ALLERGIES + " TEXT, " +
                COL_PROF_CONDITIONS + " TEXT, " +
                COL_PROF_CONTACT + " TEXT);";

        db.execSQL(createRecords);
        db.execSQL(createRoutes);
        db.execSQL(createProfile);

        // Seed initial route & medical profile with "Code Catalysts"
        db.execSQL("INSERT INTO " + TABLE_ROUTES + " (origin, destination, start_time, eta, next_checkpoint) VALUES ('Shillong', 'Nongriat', '09:00 AM', '05:30 PM', 'Checkpoint B');");
        db.execSQL("INSERT INTO " + TABLE_PROFILE + " (tourist_name, tourist_id, blood_group, allergies, medical_conditions, emergency_contact) VALUES ('Code Catalysts', 'TCRED-8893', 'O+ Positive', 'None Known', 'Healthy / Non-Diabetic', '+91 98765 43210');");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROUTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFILE);
        onCreate(db);
    }

    // Insert Safety Log
    public void insertRecord(String timestamp, String action, String state, int jri, String notes) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_REC_TIME, timestamp);
            cv.put(COL_REC_ACTION, action);
            cv.put(COL_REC_STATE, state);
            cv.put(COL_REC_JRI, jri);
            cv.put(COL_REC_NOTES, notes);
            db.insert(TABLE_RECORDS, null, cv);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Fetch All Records
    public List<TimelineEvent> getAllRecords() {
        List<TimelineEvent> list = new ArrayList<>();
        try {
            SQLiteDatabase db = getReadableDatabase();
            Cursor c = db.rawQuery("SELECT * FROM " + TABLE_RECORDS + " ORDER BY " + COL_REC_ID + " DESC", null);
            if (c.moveToFirst()) {
                do {
                    String time = c.getString(c.getColumnIndexOrThrow(COL_REC_TIME));
                    String action = c.getString(c.getColumnIndexOrThrow(COL_REC_ACTION));
                    String state = c.getString(c.getColumnIndexOrThrow(COL_REC_STATE));
                    list.add(new TimelineEvent(time, action, state));
                } while (c.moveToNext());
            }
            c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Update Active Route
    public void updateActiveRoute(String origin, String destination, String startTime, String eta, String nextCheckpoint) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_ROUTE_ORIGIN, origin);
            cv.put(COL_ROUTE_DESTINATION, destination);
            cv.put(COL_ROUTE_START_TIME, startTime);
            cv.put(COL_ROUTE_ETA, eta);
            cv.put(COL_ROUTE_CHECKPOINT, nextCheckpoint);

            int rows = db.update(TABLE_ROUTES, cv, "id = 1", null);
            if (rows == 0) {
                cv.put(COL_ROUTE_ID, 1);
                db.insert(TABLE_ROUTES, null, cv);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
