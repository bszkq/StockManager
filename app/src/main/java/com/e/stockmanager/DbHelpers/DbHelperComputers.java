package com.e.stockmanager.DbHelpers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.e.stockmanager.Utils.ListComputers;

import java.util.ArrayList;

public class DbHelperComputers extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "computers.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_COMPUTER = "computer";
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_MODEL = "model";
    private static final String KEY_SERIAL_NUMBER = "serial_number";
    private static final String KEY_DESCRIPTION = "description";
    private static final String KEY_QTY = "qty";

    public DbHelperComputers(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + TABLE_COMPUTER + "("
                + KEY_ID + " INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT UNIQUE, "
                + KEY_NAME + " TEXT NOT NULL, "
                + KEY_MODEL + " TEXT, "
                + KEY_SERIAL_NUMBER + " TEXT, "
                + KEY_DESCRIPTION + " TEXT, "
                + KEY_QTY + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
    }

    public long insertComputer(String name, String model, String serialNumber,
                               String description, int quantity) {
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, name);
        values.put(KEY_MODEL, model);
        values.put(KEY_SERIAL_NUMBER, serialNumber);
        values.put(KEY_DESCRIPTION, description);
        values.put(KEY_QTY, quantity);
        return getWritableDatabase().insert(TABLE_COMPUTER, null, values);
    }

    public int updateComputer(long id, String name, String model,
                              String serialNumber, String description, int quantity) {
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, name);
        values.put(KEY_MODEL, model);
        values.put(KEY_SERIAL_NUMBER, serialNumber);
        values.put(KEY_DESCRIPTION, description);
        values.put(KEY_QTY, quantity);
        return getWritableDatabase().update(
                TABLE_COMPUTER, values, KEY_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteComputer(long id) {
        return getWritableDatabase().delete(
                TABLE_COMPUTER, KEY_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public ArrayList<ListComputers> getAllComputers() {
        ArrayList<ListComputers> computers = new ArrayList<>();
        String[] columns = {KEY_ID, KEY_NAME, KEY_MODEL,
                KEY_SERIAL_NUMBER, KEY_DESCRIPTION, KEY_QTY};
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPUTER, columns, null, null, null, null,
                KEY_NAME + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                computers.add(new ListComputers(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.isNull(5) ? 0 : cursor.getInt(5)));
            }
        }
        return computers;
    }

    public boolean computerExists(String name, Long excludedId) {
        String selection = KEY_NAME + " COLLATE NOCASE = ?";
        String[] arguments = {name};
        if (excludedId != null) {
            selection += " AND " + KEY_ID + " <> ?";
            arguments = new String[]{name, String.valueOf(excludedId)};
        }
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPUTER, new String[]{KEY_ID},
                selection, arguments, null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }
}
