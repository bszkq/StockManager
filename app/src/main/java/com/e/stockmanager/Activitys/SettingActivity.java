package com.e.stockmanager.Activitys;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.e.stockmanager.DbHelpers.DbHelperComponents;
import com.e.stockmanager.R;
import com.e.stockmanager.Utils.ThemeManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class SettingActivity extends AppCompatActivity {
    private ActivityResultLauncher<Intent> backupLauncher;
    private ActivityResultLauncher<Intent> restoreLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        Button backupButton = findViewById(R.id.setting_backup);
        Button restoreButton = findViewById(R.id.setting_restore);
        RadioGroup themeOptions = findViewById(R.id.theme_mode_options);
        int themeMode = ThemeManager.getThemeMode(this);
        if (themeMode == ThemeManager.MODE_LIGHT) {
            themeOptions.check(R.id.theme_mode_light);
        } else if (themeMode == ThemeManager.MODE_DARK) {
            themeOptions.check(R.id.theme_mode_dark);
        } else {
            themeOptions.check(R.id.theme_mode_system);
        }
        themeOptions.setOnCheckedChangeListener((group, checkedId) -> {
            int selectedMode;
            if (checkedId == R.id.theme_mode_light) {
                selectedMode = ThemeManager.MODE_LIGHT;
            } else if (checkedId == R.id.theme_mode_dark) {
                selectedMode = ThemeManager.MODE_DARK;
            } else {
                selectedMode = ThemeManager.MODE_SYSTEM;
            }
            if (selectedMode != ThemeManager.getThemeMode(this)) {
                ThemeManager.setThemeMode(this, selectedMode);
                recreate();
            }
        });
        backupLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Intent data = result.getData();
                    if (result.getResultCode() == RESULT_OK && data != null
                            && data.getData() != null) {
                        backupDatabase(data.getData());
                    }
                });
        restoreLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Intent data = result.getData();
                    if (result.getResultCode() == RESULT_OK && data != null
                            && data.getData() != null) {
                        restoreDatabase(data.getData());
                    }
                });
        backupButton.setOnClickListener(view -> startBackup());
        restoreButton.setOnClickListener(view -> startRestore());
    }

    private void startBackup() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/vnd.sqlite3");
        intent.putExtra(Intent.EXTRA_TITLE, "stockmanager-components.db");
        backupLauncher.launch(intent);
    }

    private void startRestore() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[]{"application/vnd.sqlite3", "application/octet-stream"});
        restoreLauncher.launch(intent);
    }

    private void backupDatabase(Uri uri) {
        File databaseFile = getDatabasePath(DbHelperComponents.DATABASE_NAME);
        if (!databaseFile.exists()) {
            DbHelperComponents helper = new DbHelperComponents(this);
            helper.getWritableDatabase().close();
            helper.close();
        }

        try {
            SQLiteDatabase database = SQLiteDatabase.openDatabase(
                    databaseFile.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READWRITE);
            try {
                database.execSQL("PRAGMA wal_checkpoint(FULL)");
            } finally {
                database.close();
            }

            try (InputStream input = new FileInputStream(databaseFile);
                 OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) {
                    throw new IllegalStateException("Unable to open backup destination");
                }
                copy(input, output);
            }
            Toast.makeText(this, "Database backup created",
                    Toast.LENGTH_SHORT).show();
        } catch (Exception exception) {
            Toast.makeText(this, "Backup failed: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        } finally {
        }
    }

    private void restoreDatabase(Uri uri) {
        File databaseFile = getDatabasePath(DbHelperComponents.DATABASE_NAME);
        File restoreFile = new File(databaseFile.getParentFile(),
                "components.restore.tmp");

        try (InputStream input = getContentResolver().openInputStream(uri);
             OutputStream output = new FileOutputStream(restoreFile)) {
            if (input == null) {
                throw new IllegalStateException("Unable to open selected backup");
            }
            copy(input, output);
        } catch (Exception exception) {
            restoreFile.delete();
            Toast.makeText(this, "Restore failed: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {
            SQLiteDatabase restored = SQLiteDatabase.openDatabase(
                    restoreFile.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY);
            try {
                try (Cursor cursor = restored.rawQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name='component'",
                        null)) {
                    if (!cursor.moveToFirst()) {
                        throw new IllegalStateException("Component table not found");
                    }
                }
            } finally {
                restored.close();
            }

            deleteDatabaseFiles(databaseFile);
            if (!restoreFile.renameTo(databaseFile)) {
                throw new IllegalStateException("Unable to replace component database");
            }
            Toast.makeText(this, "Database restored",
                    Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } catch (Exception exception) {
            restoreFile.delete();
            Toast.makeText(this, "Invalid backup: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void deleteDatabaseFiles(File databaseFile) {
        databaseFile.delete();
        new File(databaseFile.getAbsolutePath() + "-wal").delete();
        new File(databaseFile.getAbsolutePath() + "-shm").delete();
    }

    private void copy(InputStream input, OutputStream output) throws java.io.IOException {
        byte[] buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
        }
        output.flush();
    }

}
