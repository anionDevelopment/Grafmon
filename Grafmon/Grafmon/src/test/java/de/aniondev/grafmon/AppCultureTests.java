package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.res.Configuration;

import java.util.Locale;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class AppCultureTests {

    @After
    public void followTheOperatingSystemAgain() {
        AppCulture.select(AppCulture.SYSTEM);
    }

    @Test
    public void aLanguageIsNamedInThatLanguageWithACapitalFirstLetter() {
        assertEquals("Deutsch", AppCulture.getDisplayName("de"));
        assertEquals("Français", AppCulture.getDisplayName("fr"));
    }

    @Test
    public void everyAvailableLanguageHasANameOfItsOwn() {
        String[] availableCultures = RuntimeEnvironment.getApplication().getResources().getStringArray(R.array.available_cultures);

        for (String languageTag : availableCultures) {
            assertNotEquals(languageTag, AppCulture.getDisplayName(languageTag));
        }
    }

    @Test
    public void everyAvailableLanguageCanBeAppliedToTheTexts() {
        String[] availableCultures = RuntimeEnvironment.getApplication().getResources().getStringArray(R.array.available_cultures);

        for (String languageTag : availableCultures) {
            Configuration configuration = new Configuration(RuntimeEnvironment.getApplication().getResources().getConfiguration());
            configuration.setLocale(Locale.forLanguageTag(languageTag));

            String title = RuntimeEnvironment.getApplication().createConfigurationContext(configuration).getString(R.string.choose_dashboard);

            assertNotEquals(languageTag, "", title);
        }
    }
}
