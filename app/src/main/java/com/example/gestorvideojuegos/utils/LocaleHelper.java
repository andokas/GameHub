package com.example.gestorvideojuegos.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

public class LocaleHelper {

    public static final String PREF_LANGUAGE = "pref_language";
    public static final String LANG_ES = "es";
    public static final String LANG_EN = "en";
    public static final String LANG_EU = "eu";

    /**
     * Wraps the context to apply the selected language.
     * Call this in attachBaseContext() of all activities.
     */
    public static Context wrap(Context context) {
        String language = getLanguage(context);
        return updateResources(context, language);
    }

    /**
     * Gets the currently selected language. Defaults to Spanish.
     */
    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("gamevault_prefs", Context.MODE_PRIVATE);
        return prefs.getString(PREF_LANGUAGE, LANG_ES);
    }

    /**
     * Sets the app language and saves it in preferences.
     */
    public static void setLanguage(Context context, String language) {
        SharedPreferences prefs = context.getSharedPreferences("gamevault_prefs", Context.MODE_PRIVATE);
        prefs.edit().putString(PREF_LANGUAGE, language).apply();
        updateResources(context, language);
    }

    private static Context updateResources(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        
        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        
        context = context.createConfigurationContext(config);
        return context;
    }
}
