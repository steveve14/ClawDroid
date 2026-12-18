package com.clawdroid.core.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SettingsRepositoryTest {

    private SettingsRepository repository;

    @BeforeEach
    void setUp() {
        repository = new SettingsRepository(null, null, null);
    }

    @Test
    void buildModelKey_preservesSafeCharacters() {
        assertEquals("provider-1_model_2", repository.buildModelKey("provider-1", "model_2"));
    }

    @Test
    void buildModelKey_replacesUnsafeCharactersWithUnderscores() {
        assertEquals("gemini_cloud_gemini_2_5_flash", repository.buildModelKey("gemini/cloud", "gemini 2.5:flash"));
    }

    @Test
    void buildModelKey_handlesNullPartsAsEmptyStrings() {
        assertEquals("_", repository.buildModelKey(null, null));
        assertEquals("provider_", repository.buildModelKey("provider", null));
        assertEquals("_model", repository.buildModelKey(null, "model"));
    }
}