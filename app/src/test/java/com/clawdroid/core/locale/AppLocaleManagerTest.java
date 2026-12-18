package com.clawdroid.core.locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppLocaleManagerTest {

    @Test
    void normalizeLanguage_acceptsEnglish() {
        assertEquals(AppLocaleManager.LANGUAGE_ENGLISH,
                AppLocaleManager.normalizeLanguage(AppLocaleManager.LANGUAGE_ENGLISH));
    }

    @Test
    void normalizeLanguage_defaultsUnsupportedValuesToKorean() {
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage(null));
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage("ja"));
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage(""));
    }

    @Test
    void normalizeLanguage_acceptsKoreanAsDefaultLanguage() {
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage(AppLocaleManager.LANGUAGE_KOREAN));
    }

    @Test
    void normalizeLanguage_doesNotCoerceUppercaseEnglish() {
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage("EN"));
    }

    @Test
    void normalizeLanguage_doesNotCoerceRegionalEnglishTag() {
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage("en-US"));
    }

    @Test
    void normalizeLanguage_doesNotTrimLanguageTags() {
        assertEquals(AppLocaleManager.LANGUAGE_KOREAN,
                AppLocaleManager.normalizeLanguage(" en "));
    }
}
