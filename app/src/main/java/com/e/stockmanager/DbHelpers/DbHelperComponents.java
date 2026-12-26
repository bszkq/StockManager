package com.e.stockmanager.DbHelpers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.e.stockmanager.Utils.ListComponents;

import java.util.ArrayList;

public class DbHelperComponents extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "components.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_COMPONENT = "component";
    private static final String KEY_ID = "id";
    private static final String KEY_PARTNUMBER = "partnumber";
    private static final String KEY_TYPE = "type";
    private static final String KEY_PACKAGE = "package";
    private static final String KEY_PACKAGE_BESIDE = "package_beside";
    private static final String KEY_DESCRIPTION = "description";
    private static final String KEY_IMAGEPATH = "imagePath";
    private static final String KEY_DATASHEETPATH = "datasheetPath";
    private static final String KEY_QTY = "qty";

    public DbHelperComponents(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + TABLE_COMPONENT + "("
                + KEY_ID + " INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT UNIQUE, "
                + KEY_PARTNUMBER + " TEXT NOT NULL, "
                + KEY_TYPE + " TEXT NOT NULL, "
                + KEY_PACKAGE + " TEXT, "
                + KEY_PACKAGE_BESIDE + " TEXT, "
                + KEY_DESCRIPTION + " TEXT, "
                + KEY_IMAGEPATH + " TEXT, "
                + KEY_DATASHEETPATH + " TEXT, "
                + KEY_QTY + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        // Version 1 is the current schema. Future upgrades should alter this schema
        // incrementally instead of recreating user data.
    }

    public long insertComponent(String partNumber,
                                String type, String packageName, String packageBeside, String description,
                                String imagePath, String dataSheetPath, int qty) {
        ContentValues values = new ContentValues();
        values.put(KEY_PARTNUMBER, partNumber);
        values.put(KEY_TYPE, type);
        values.put(KEY_PACKAGE, packageName);
        values.put(KEY_PACKAGE_BESIDE, packageBeside);
        values.put(KEY_DESCRIPTION, description);
        values.put(KEY_IMAGEPATH, imagePath);
        values.put(KEY_DATASHEETPATH, dataSheetPath);
        values.put(KEY_QTY, qty);
        return getWritableDatabase().insert(TABLE_COMPONENT, null, values);
    }

    public String getPartNumber(long id) {
        String[] columns = {KEY_PARTNUMBER};
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPONENT, columns, KEY_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return null;
    }

    public String getTableComponent() {
        String[] columns = {KEY_ID, KEY_PARTNUMBER, KEY_TYPE, KEY_PACKAGE,
                KEY_PACKAGE_BESIDE, KEY_DESCRIPTION, KEY_QTY};
        StringBuilder result = new StringBuilder();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPONENT, columns, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    if (i > 0) {
                        result.append('|');
                    }
                    result.append(cursor.getString(i));
                }
                result.append('\n');
            }
        }
        return result.toString();
    }

    public long getTableRecordsLen() {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPONENT, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }
        return 0;
    }

    public ArrayList<ListComponents> getAllComponents() {
        ArrayList<ListComponents> components = new ArrayList<>();
        String[] columns = {KEY_ID, KEY_PARTNUMBER, KEY_TYPE, KEY_PACKAGE,
                KEY_PACKAGE_BESIDE, KEY_DESCRIPTION, KEY_IMAGEPATH,
                KEY_DATASHEETPATH, KEY_QTY};
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPONENT, columns, null, null, null, null,
                KEY_PARTNUMBER + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                components.add(new ListComponents(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7),
                        cursor.isNull(8) ? 0 : cursor.getInt(8)));
            }
        }
        return components;
    }

    public int updateComponent(long id, String partNumber, String type,
                               String packageName, String packageBeside,
                               String description, String imagePath,
                               String dataSheetPath, int qty) {
        ContentValues values = new ContentValues();
        values.put(KEY_PARTNUMBER, partNumber);
        values.put(KEY_TYPE, type);
        values.put(KEY_PACKAGE, packageName);
        values.put(KEY_PACKAGE_BESIDE, packageBeside);
        values.put(KEY_DESCRIPTION, description);
        values.put(KEY_IMAGEPATH, imagePath);
        values.put(KEY_DATASHEETPATH, dataSheetPath);
        values.put(KEY_QTY, qty);
        return getWritableDatabase().update(
                TABLE_COMPONENT, values, KEY_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteComponent(long id) {
        return getWritableDatabase().delete(
                TABLE_COMPONENT, KEY_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public boolean isImagePathInUse(String imagePath) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPONENT, new String[]{KEY_ID},
                KEY_IMAGEPATH + "=?", new String[]{imagePath},
                null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }

    public boolean componentExists(String partNumber) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPONENT, new String[]{KEY_ID},
                    KEY_PARTNUMBER + " COLLATE NOCASE = ?",
                new String[]{partNumber}, null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }

    public boolean componentExists(String partNumber, long excludedId) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_COMPONENT, new String[]{KEY_ID},
                KEY_PARTNUMBER + " COLLATE NOCASE = ? AND " + KEY_ID + " <> ?",
                new String[]{partNumber, String.valueOf(excludedId)},
                null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }
}
