package com.clawdroid.core.data.db.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.UUID;

class DatabaseEntityTest {

    @Test
    void messageEntity_constructorCreatesUuidAndSettersRoundTrip() {
        MessageEntity entity = new MessageEntity();

        assertNotNull(UUID.fromString(entity.getId()));
        entity.setId("message-id");
        entity.setConversationId("conversation-id");
        entity.setRole("assistant");
        entity.setContent("hello");
        entity.setModelProvider("gemini-nano");
        entity.setModelId("nano");
        entity.setInputTokens(1);
        entity.setOutputTokens(2);
        entity.setDurationMs(3);
        entity.setCreatedAt("2026-05-05T00:00:00Z");

        assertEquals("message-id", entity.getId());
        assertEquals("conversation-id", entity.getConversationId());
        assertEquals("assistant", entity.getRole());
        assertEquals("hello", entity.getContent());
        assertEquals("gemini-nano", entity.getModelProvider());
        assertEquals("nano", entity.getModelId());
        assertEquals(1, entity.getInputTokens());
        assertEquals(2, entity.getOutputTokens());
        assertEquals(3, entity.getDurationMs());
        assertEquals("2026-05-05T00:00:00Z", entity.getCreatedAt());
    }

    @Test
    void conversationEntity_constructorCreatesUuidAndSettersRoundTrip() {
        ConversationEntity entity = new ConversationEntity();

        assertNotNull(UUID.fromString(entity.getId()));
        entity.setId("conversation-id");
        entity.setTitle("title");
        entity.setChannelId("channel-id");
        entity.setSystemPrompt("system");
        entity.setModelProvider("provider");
        entity.setModelId("model");
        entity.setMessageCount(4);
        entity.setTokenCount(5);
        entity.setLastMessagePreview("preview");
        entity.setIsArchived(1);
        entity.setIsPinned(1);
        entity.setCreatedAt("created");
        entity.setUpdatedAt("updated");

        assertEquals("conversation-id", entity.getId());
        assertEquals("title", entity.getTitle());
        assertEquals("channel-id", entity.getChannelId());
        assertEquals("system", entity.getSystemPrompt());
        assertEquals("provider", entity.getModelProvider());
        assertEquals("model", entity.getModelId());
        assertEquals(4, entity.getMessageCount());
        assertEquals(5, entity.getTokenCount());
        assertEquals("preview", entity.getLastMessagePreview());
        assertEquals(1, entity.getIsArchived());
        assertEquals(1, entity.getIsPinned());
        assertEquals("created", entity.getCreatedAt());
        assertEquals("updated", entity.getUpdatedAt());
    }

    @Test
    void channelEntity_constructorCreatesUuidAndSettersRoundTrip() {
        ChannelEntity entity = new ChannelEntity();

        assertNotNull(UUID.fromString(entity.getId()));
        entity.setId("channel-id");
        entity.setType("telegram");
        entity.setName("Telegram");
        entity.setConfig("{}");
        entity.setDmPolicy("pairing");
        entity.setSystemPrompt("system");
        entity.setModelProvider("provider");
        entity.setModelId("model");
        entity.setStatus("connected");
        entity.setCreatedAt("created");
        entity.setUpdatedAt("updated");

        assertEquals("channel-id", entity.getId());
        assertEquals("telegram", entity.getType());
        assertEquals("Telegram", entity.getName());
        assertEquals("{}", entity.getConfig());
        assertEquals("pairing", entity.getDmPolicy());
        assertEquals("system", entity.getSystemPrompt());
        assertEquals("provider", entity.getModelProvider());
        assertEquals("model", entity.getModelId());
        assertEquals("connected", entity.getStatus());
        assertEquals("created", entity.getCreatedAt());
        assertEquals("updated", entity.getUpdatedAt());
    }

    @Test
    void aiProviderEntity_settersRoundTrip() {
        AiProviderEntity entity = new AiProviderEntity();

        entity.setId("provider-id");
        entity.setType("gemini");
        entity.setName("Gemini");
        entity.setEndpoint("https://example.com");
        entity.setModelId("gemini-2.5-flash");
        entity.setPriority(7);
        entity.setIsEnabled(1);
        entity.setConfig("{}");
        entity.setCreatedAt("created");

        assertEquals("provider-id", entity.getId());
        assertEquals("gemini", entity.getType());
        assertEquals("Gemini", entity.getName());
        assertEquals("https://example.com", entity.getEndpoint());
        assertEquals("gemini-2.5-flash", entity.getModelId());
        assertEquals(7, entity.getPriority());
        assertEquals(1, entity.getIsEnabled());
        assertEquals("{}", entity.getConfig());
        assertEquals("created", entity.getCreatedAt());
    }

    @Test
    void toolCallEntity_constructorCreatesUuidAndSettersRoundTrip() {
        ToolCallEntity entity = new ToolCallEntity();

        assertNotNull(UUID.fromString(entity.getId()));
        entity.setId("tool-call-id");
        entity.setMessageId("message-id");
        entity.setToolName("calculator");
        entity.setToolParams("{\"expression\":\"2+2\"}");
        entity.setToolResult("4");
        entity.setStatus("success");
        entity.setDurationMs(12);
        entity.setCreatedAt("created");

        assertEquals("tool-call-id", entity.getId());
        assertEquals("message-id", entity.getMessageId());
        assertEquals("calculator", entity.getToolName());
        assertEquals("{\"expression\":\"2+2\"}", entity.getToolParams());
        assertEquals("4", entity.getToolResult());
        assertEquals("success", entity.getStatus());
        assertEquals(12, entity.getDurationMs());
        assertEquals("created", entity.getCreatedAt());
    }

    @Test
    void personaEntity_constructorCreatesUuidTimestampAndSettersRoundTrip() {
        long before = System.currentTimeMillis();
        PersonaEntity entity = new PersonaEntity();
        long after = System.currentTimeMillis();

        assertNotNull(UUID.fromString(entity.getId()));
        assertTrue(entity.getCreatedAt() >= before);
        assertTrue(entity.getCreatedAt() <= after);
        assertFalse(entity.isActive());

        entity.setId("persona-id");
        entity.setName("ClawDroid");
        entity.setSystemPrompt("system");
        entity.setConversationStyle("casual");
        entity.setActive(true);
        entity.setCreatedAt(123L);

        assertEquals("persona-id", entity.getId());
        assertEquals("ClawDroid", entity.getName());
        assertEquals("system", entity.getSystemPrompt());
        assertEquals("casual", entity.getConversationStyle());
        assertTrue(entity.isActive());
        assertEquals(123L, entity.getCreatedAt());
    }
}