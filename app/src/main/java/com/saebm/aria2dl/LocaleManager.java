package com.saebm.aria2dl;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

public final class LocaleManager {
    private static final String PREFS="locale", KEY="language";
    private LocaleManager() {}
    static String normalize(String value) { return "fa".equals(value) ? "fa" : "en"; }
    public static String get(Context context) { return normalize(context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(KEY,"en")); }
    public static void set(Context context,String language) { context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(KEY,normalize(language)).apply(); }
    public static Context wrap(Context context) {
        Locale locale=new Locale(get(context)); Locale.setDefault(locale);
        Configuration config=new Configuration(context.getResources().getConfiguration()); config.setLocale(locale);
        config.setLayoutDirection(locale); return context.createConfigurationContext(config);
    }
}
