package com.example.mysmartlinkconnector;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DialogLinkAdapter extends SQLiteOpenHelper {

    private static final String TAG = "DialogLinkAdapter";
    private static final String DATABASE_NAME = "links.db";
    private static final int DATABASE_VERSION = 3;
    public static final String TABLE_LINKS = "links";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_URL = "url";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CATEGORY = "category";
    public static final String COL_FAVORITE = "favorite";

    private static final String CREATE_TABLE_LINKS = "CREATE TABLE " + TABLE_LINKS + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_TITLE + " TEXT, " +
            COL_URL + " TEXT, " +
            COL_DESCRIPTION + " TEXT, " +
            COL_CATEGORY + " TEXT, " +
            COL_FAVORITE + " INTEGER)";

    public DialogLinkAdapter(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database table");
        db.execSQL(CREATE_TABLE_LINKS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LINKS);
        onCreate(db);
    }

    public boolean addLink(String title, String url, String description, String category, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_URL, url);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_FAVORITE, isFavorite ? 1 : 0);

        long result = db.insert(TABLE_LINKS, null, values);
        Log.d(TAG, "Link added: " + title + " (Category: " + category + ", Favorite: " + isFavorite + ")");
        db.close();
        return result != -1;
    }

    public Cursor getFavoriteLinks() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_LINKS + " WHERE " + COL_FAVORITE + " = 1";
        Log.d(TAG, "Querying favorite links");
        return db.rawQuery(query, null);
    }
    public Cursor getLinksByCategory(String category) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_LINKS + " WHERE " + COL_CATEGORY + " = ?";
        try {
            return db.rawQuery(query, new String[]{category});
        } catch (Exception e) {
            Log.e(TAG, "Error fetching links for category " + category + ": " + e.getMessage(), e);
            return null;
        }
    }
    public boolean updateFavoriteStatus(int id, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FAVORITE, isFavorite ? 1 : 0);

        try {
            int rows = db.update(TABLE_LINKS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
            db.close();
            if (rows > 0) {
                Log.d(TAG, "Updated favorite status for link ID " + id + " to " + isFavorite);
                return true;
            }
            Log.w(TAG, "No link found with ID " + id);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error updating favorite status: " + e.getMessage(), e);
            return false;
        }
    }

}