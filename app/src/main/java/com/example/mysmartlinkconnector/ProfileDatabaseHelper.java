package com.example.mysmartlinkconnector;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import android.util.Log;

public class ProfileDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "profiles.db";
    private static final int DATABASE_VERSION = 1;

    public ProfileDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE profiles (email TEXT PRIMARY KEY, name TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS profiles");
        onCreate(db);
    }

    public boolean insertProfile(String email, String name) {
        SQLiteDatabase db = null;
        boolean result = false;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("email", email);
            values.put("name", name);
            long insertResult = db.insert("profiles", null, values);
            result = insertResult != -1;
            if (result) {
                Log.d("DB_INSERT", "Profile inserted successfully, Email: " + email);
            } else {
                Log.e("DB_ERROR", "Error inserting profile: Result is -1");
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Insertion error: " + e.getMessage());
        } finally {
            if (db != null) {
                db.close(); // Закрытие базы данных
            }
        }
        return result;
    }

    public boolean updateProfile(String email, String newName) {
        SQLiteDatabase db = null;
        boolean result = false;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("name", newName);
            int rows = db.update("profiles", values, "email=?", new String[]{email});
            result = rows > 0;
            if (result) {
                Log.d("DB_UPDATE", "Profile updated, Email: " + email);
            } else {
                Log.e("DB_ERROR", "No profile found to update: " + email);
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Update error: " + e.getMessage());
        } finally {
            if (db != null) {
                db.close(); // Закрытие базы данных
            }
        }
        return result;
    }

    public boolean deleteProfile(String email) {
        SQLiteDatabase db = null;
        boolean result = false;
        try {
            db = this.getWritableDatabase();
            int rows = db.delete("profiles", "email=?", new String[]{email});
            result = rows > 0;
            if (result) {
                Log.d("DB_DELETE", "Profile deleted, Email: " + email);
            } else {
                Log.e("DB_ERROR", "No profile found to delete: " + email);
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Uninstall error: " + e.getMessage());
        } finally {
            if (db != null) {
                db.close(); // Закрытие базы данных
            }
        }
        return result;
    }

    public String getProfileName(String email) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        String name = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT name FROM profiles WHERE email=?", new String[]{email});
            if (cursor.moveToFirst()) {
                name = cursor.getString(0);
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Read profile error: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close(); // Закрытие базы данных
            }
        }
        return name;
    }
}
