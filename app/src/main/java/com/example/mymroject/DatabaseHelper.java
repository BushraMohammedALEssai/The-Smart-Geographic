package com.example.mymroject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TourismApp.db";
    private static final int DATABASE_VERSION = 1;

    // جدول المستخدمين
    private static final String TABLE_USERS = "Users";
    private static final String CREATE_USERS = "CREATE TABLE " + TABLE_USERS +
            "(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT, email TEXT UNIQUE, password TEXT)";

    // جدول الأماكن
    private static final String TABLE_PLACES = "Places";
    private static final String CREATE_PLACES = "CREATE TABLE " + TABLE_PLACES +
            "(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT, type TEXT, description TEXT, " +
            "latitude REAL, longitude REAL, " +
            "small_icon TEXT, large_image TEXT, governorate TEXT)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_PLACES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLACES);
        onCreate(db);
    }

    // ====================== USER OPERATIONS ======================

    /** إضافة مستخدم جديد (Registration) */
    public long addUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);

        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    /** التحقق من تسجيل الدخول */
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{"id"},
                "email = ? AND password = ?",
                new String[]{email, password},
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    /** جلب كل المستخدمين (للتجربة) */
    public List<String> getAllUsers() {
        List<String> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                String userInfo = "ID: " + cursor.getInt(0) +
                        " | Name: " + cursor.getString(1) +
                        " | Email: " + cursor.getString(2);
                users.add(userInfo);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return users;
    }

    // ====================== PLACE OPERATIONS (موجودة سابقاً) ======================

    public long addPlace(TouristPlace place) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", place.getName());
        values.put("type", place.getType());
        values.put("description", place.getDescription());
        values.put("latitude", place.getLat());
        values.put("longitude", place.getLng());
        values.put("small_icon", place.getSmallIconUri());
        values.put("large_image", place.getLargeImageUri());
        values.put("governorate", place.getGovernorate());

        long id = db.insert(TABLE_PLACES, null, values);
        db.close();
        return id;
    }

    public List<TouristPlace> getAllPlaces() {
        List<TouristPlace> placesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_PLACES, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                TouristPlace place = new TouristPlace(
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("type")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("small_icon")),
                        cursor.getString(cursor.getColumnIndexOrThrow("large_image")),
                        cursor.getString(cursor.getColumnIndexOrThrow("governorate"))
                );
                place.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                placesList.add(place);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return placesList;
    }

    public int updatePlace(TouristPlace place) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", place.getName());
        values.put("type", place.getType());
        values.put("description", place.getDescription());
        values.put("latitude", place.getLat());
        values.put("longitude", place.getLng());
        values.put("small_icon", place.getSmallIconUri());
        values.put("large_image", place.getLargeImageUri());
        values.put("governorate", place.getGovernorate());

        int rows = db.update(TABLE_PLACES, values, "id = ?",
                new String[]{String.valueOf(place.getId())});
        db.close();
        return rows;
    }

    public void deletePlace(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PLACES, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}