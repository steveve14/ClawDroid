package com.clawdroid.core.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.clawdroid.core.data.db.entity.AiProviderEntity;
import com.clawdroid.core.data.repository.SettingsRepository;
import com.clawdroid.core.model.AiRequest;
import com.clawdroid.core.model.AiResponse;
import com.clawdroid.core.model.ModelInfo;
import com.clawdroid.core.model.ProviderType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

class AiProviderManagerTest {

    private SettingsRepository settingsRepository;
    private Map<String, AiProvider> providers;

    @BeforeEach
    void setUp() {
        settingsRepository = mock(SettingsRepository.class);
        providers = new HashMap<>();
        when(settingsRepository.getActiveProvider()).thenReturn(null);
        when(settingsRepository.isFallbackEnabled()).thenReturn(false);
    }

    @Test
    void generate_usesEnabledProvidersSortedByPriority() {
        FakeProvider lowPriorityProvider = new FakeProvider("low", true, "low response");
        FakeProvider highPriorityProvider = new FakeProvider("high", true, "high response");
        providers.put(lowPriorityProvider.getId(), lowPriorityProvider);
        providers.put(highPriorityProvider.getId(), highPriorityProvider);
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(list(
                entity("low", 20), entity("high", 10))));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        AiResponse response = manager.generate(emptyRequest()).blockingGet();

        assertEquals("high response", response.getContent());
        assertEquals(1, highPriorityProvider.generateCalls);
        assertEquals(0, lowPriorityProvider.generateCalls);
    }

    @Test
    void generate_fallsBackWhenFirstProviderUnavailable() {
        FakeProvider unavailableProvider = new FakeProvider("first", false, "first response");
        FakeProvider availableProvider = new FakeProvider("second", true, "second response");
        providers.put(unavailableProvider.getId(), unavailableProvider);
        providers.put(availableProvider.getId(), availableProvider);
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(list(
                entity("first", 1), entity("second", 2))));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        AiResponse response = manager.generate(emptyRequest()).blockingGet();

        assertEquals("second response", response.getContent());
        assertEquals(0, unavailableProvider.generateCalls);
        assertEquals(1, availableProvider.generateCalls);
    }

    @Test
    void generateStream_fallsBackWhenAvailableProviderErrorsDuringGeneration() {
        FakeProvider failingProvider = new FakeProvider("first", true, "first response");
        failingProvider.streamError = new RuntimeException("stream failed");
        FakeProvider backupProvider = new FakeProvider("second", true, "second response");
        backupProvider.streamChunks = new String[] {"hello", " ", "world"};
        providers.put(failingProvider.getId(), failingProvider);
        providers.put(backupProvider.getId(), backupProvider);
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(list(
                entity("first", 1), entity("second", 2))));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        List<String> chunks = manager.generateStream(emptyRequest()).toList().blockingGet();

        assertEquals(list("hello", " ", "world"), chunks);
        assertEquals(1, failingProvider.streamCalls);
        assertEquals(1, backupProvider.streamCalls);
    }

    @Test
    void isAnyProviderAvailable_returnsTrueWhenAnyChainProviderIsAvailable() {
        FakeProvider unavailableProvider = new FakeProvider("first", false, "first response");
        FakeProvider availableProvider = new FakeProvider("second", true, "second response");
        providers.put(unavailableProvider.getId(), unavailableProvider);
        providers.put(availableProvider.getId(), availableProvider);
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(list(
                entity("first", 1), entity("second", 2))));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        assertTrue(manager.isAnyProviderAvailable().blockingGet());
    }

    @Test
    void isAnyProviderAvailable_returnsFalseWhenNoKnownProvidersExist() {
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(list(entity("missing", 1))));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        assertFalse(manager.isAnyProviderAvailable().blockingGet());
    }

    @Test
    void getActiveProvider_returnsFirstProviderInBuiltChain() {
        FakeProvider enabledProvider = new FakeProvider("enabled", true, "enabled response");
        FakeProvider activeProvider = new FakeProvider("active", true, "active response");
        providers.put(enabledProvider.getId(), enabledProvider);
        providers.put(activeProvider.getId(), activeProvider);
        when(settingsRepository.getActiveProvider()).thenReturn("active");
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(list(entity("enabled", 1))));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        assertSame(enabledProvider, manager.getActiveProvider().blockingGet());
    }

    @Test
    void generate_includesFallbackProvidersWhenFallbackEnabled() {
        FakeProvider cloudProvider = new FakeProvider("gemini-cloud", true, "cloud response");
        providers.put(cloudProvider.getId(), cloudProvider);
        when(settingsRepository.isFallbackEnabled()).thenReturn(true);
        when(settingsRepository.getEnabledProviders()).thenReturn(Single.just(Collections.emptyList()));

        AiProviderManager manager = new AiProviderManager(providers, settingsRepository);

        AiResponse response = manager.generate(emptyRequest()).blockingGet();

        assertEquals("cloud response", response.getContent());
    }

    private AiRequest emptyRequest() {
        return new AiRequest(Collections.emptyList(), null, null, null);
    }

    private AiProviderEntity entity(String id, int priority) {
        AiProviderEntity entity = new AiProviderEntity();
        entity.setId(id);
        entity.setType("custom");
        entity.setName(id);
        entity.setPriority(priority);
        entity.setIsEnabled(1);
        entity.setCreatedAt("now");
        return entity;
    }

    @SafeVarargs
    private final <T> List<T> list(T... values) {
        List<T> list = new ArrayList<>();
        Collections.addAll(list, values);
        return list;
    }

    private static class FakeProvider implements AiProvider {
        private final String id;
        private final boolean available;
        private final String response;
        private Throwable streamError;
        private String[] streamChunks;
        private int generateCalls;
        private int streamCalls;

        FakeProvider(String id, boolean available, String response) {
            this.id = id;
            this.available = available;
            this.response = response;
            this.streamChunks = new String[] {response};
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getName() {
            return id;
        }

        @Override
        public ProviderType getType() {
            return ProviderType.CUSTOM;
        }

        @Override
        public Single<Boolean> isAvailable() {
            return Single.just(available);
        }

        @Override
        public Single<AiResponse> generate(AiRequest request) {
            generateCalls++;
            return Single.just(new AiResponse(response, id, id, null, null, null, null, "stop"));
        }

        @Override
        public Observable<String> generateStream(AiRequest request) {
            streamCalls++;
            if (streamError != null) {
                return Observable.error(streamError);
            }
            return Observable.fromArray(streamChunks);
        }

        @Override
        public Single<List<ModelInfo>> listModels() {
            return Single.just(Collections.emptyList());
        }
    }
}