package com.clawdroid.app.di;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import okhttp3.HttpUrl;

class SensitiveHeaderInterceptorTest {

    @Test
    void redactUrl_masksTelegramBotTokenInPath() {
        HttpUrl url = HttpUrl.get("https://api.telegram.org/bot123456:ABC_def-ghi/sendMessage?chat_id=1");

        String redacted = SensitiveHeaderInterceptor.redactUrl(url);

        assertEquals("https://api.telegram.org/bot***REDACTED***/sendMessage?chat_id=1", redacted);
        assertFalse(redacted.contains("123456:ABC_def-ghi"));
    }

    @Test
    void redactUrl_masksAccessTokenQueryParam() {
        HttpUrl url = HttpUrl.get("https://example.com/callback?access_token=secret-value&state=ok");

        String redacted = SensitiveHeaderInterceptor.redactUrl(url);

        assertEquals("https://example.com/callback?access_token=***REDACTED***&state=ok", redacted);
    }

    @Test
    void redactUrl_masksApiKeyAliases() {
        HttpUrl url = HttpUrl.get("https://example.com/path?api_key=one&apikey=two&key=three&token=four");

        String redacted = SensitiveHeaderInterceptor.redactUrl(url);

        assertEquals("https://example.com/path?api_key=***REDACTED***&apikey=***REDACTED***&key=***REDACTED***&token=***REDACTED***", redacted);
    }

    @Test
    void redactUrl_preservesNonSensitiveQueryParams() {
        HttpUrl url = HttpUrl.get("https://example.com/path?q=test&page=2");

        String redacted = SensitiveHeaderInterceptor.redactUrl(url);

        assertEquals("https://example.com/path?q=test&page=2", redacted);
    }

    @Test
    void redactUrl_masksPathAndQueryInSameUrl() {
        HttpUrl url = HttpUrl.get("https://api.telegram.org/bot1:token/getUpdates?token=also-secret&limit=1");

        String redacted = SensitiveHeaderInterceptor.redactUrl(url);

        assertEquals("https://api.telegram.org/bot***REDACTED***/getUpdates?token=***REDACTED***&limit=1", redacted);
    }
}