package de.aniondev.grafmon;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.util.Locale;

/**
 * The language of the user-interface, which the user chooses on the settings-page. Which languages are offered is
 * defined by "Other/CommonTasks.py" of the codeunit, which writes them into the resource "available_cultures".
 * AppCompat stores the choice (on android 13 and newer the operating-system does) and applies it to every page.
 */
public final class AppCulture {

    /**
     * The language-tag which stands for the language of the operating-system.
     */
    public static final String SYSTEM = "";

    private AppCulture() {
    }

    /**
     * @return The language-tag of the chosen language, for example "de" or "zh-CN", or {@link #SYSTEM}.
     */
    public static String getSelected() {
        Locale locale = AppCompatDelegate.getApplicationLocales().get(0);
        return locale == null ? SYSTEM : locale.toLanguageTag();
    }

    /**
     * Applies the given language to the app. The open pages are created again, so they show their texts in it.
     *
     * @param languageTag The language-tag of one of the available languages, or {@link #SYSTEM}.
     */
    public static void select(String languageTag) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
    }

    /**
     * @return The name of the language written in that language itself, so a user who does not understand the language
     *         which is currently shown can still find their own one.
     */
    public static String getDisplayName(String languageTag) {
        Locale locale = Locale.forLanguageTag(languageTag);
        String name = locale.getDisplayName(locale);
        return name.substring(0, 1).toUpperCase(locale) + name.substring(1);
    }
}
