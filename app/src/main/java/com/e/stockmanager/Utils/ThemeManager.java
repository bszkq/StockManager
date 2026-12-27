package com.e.stockmanager.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeManager {
    public static final int MODE_LIGHT = 1;
    public static final int MODE_DARK = 2;
    public static final int MODE_SYSTEM = 0;

    private static final String PREF_NAME = "stock_manager_preferences";
    private static final String KEY_THEME_MODE = "theme_mode";

    private ThemeManager() {
    }

    public static int getThemeMode(Context context) {
        return preferences(context).getInt(KEY_THEME_MODE, MODE_SYSTEM);
    }

    public static void setThemeMode(Context context, int themeMode) {
        if (themeMode != MODE_LIGHT
                && themeMode != MODE_DARK
                && themeMode != MODE_SYSTEM) {
            themeMode = MODE_SYSTEM;
        }
        preferences(context).edit()
                .putInt(KEY_THEME_MODE, themeMode)
                .apply();
        AppCompatDelegate.setDefaultNightMode(toAppCompatMode(themeMode));
    }

    public static void applyTheme(Context context) {
        AppCompatDelegate.setDefaultNightMode(
                toAppCompatMode(getThemeMode(context)));
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);
    }

    private static int toAppCompatMode(int themeMode) {
        switch (themeMode) {
            case MODE_LIGHT:
                return AppCompatDelegate.MODE_NIGHT_NO;
            case MODE_DARK:
                return AppCompatDelegate.MODE_NIGHT_YES;
            default:
                return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }
}
