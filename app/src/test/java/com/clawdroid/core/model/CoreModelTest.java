package com.clawdroid.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clawdroid.core.ai.AvailableModelInfo;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class CoreModelTest {

    @Test
    void aiMessage_twoArgumentConstructor_setsRoleAndContentOnly() {
        AiMessage message = new AiMessage("user", "hello");

        assertEquals("user", message.getRole());
        assertEquals("hello", message.getContent());
        assertNull(message.getImages());
    }

    @Test
    void aiMessage_withImages_preservesImageReference() {
        List<byte[]> images = Collections.singletonList(new byte[] {1, 2, 3});

        AiMessage message = new AiMessage("user", "image", images);

        assertSame(images, message.getImages());
    }

    @Test
    void aiConfig_defaultValuesMatchModelDefaults() {
        AiConfig config = new AiConfig();

        assertEquals(0.7f, config.getTemperature());
        assertEquals(0.95f, config.getTopP());
        assertEquals(40, config.getTopK());
        assertEquals(4096, config.getMaxOutputTokens());
    }

    @Test
    void aiConfig_constructorAndSettersStoreValues() {
        AiConfig config = new AiConfig(0.1f, 0.2f, 3, 4);

        assertEquals(0.1f, config.getTemperature());
        assertEquals(0.2f, config.getTopP());
        assertEquals(3, config.getTopK());
        assertEquals(4, config.getMaxOutputTokens());

        config.setTemperature(0.5f);
        config.setTopP(0.6f);
        config.setTopK(7);
        config.setMaxOutputTokens(8);

        assertEquals(0.5f, config.getTemperature());
        assertEquals(0.6f, config.getTopP());
        assertEquals(7, config.getTopK());
        assertEquals(8, config.getMaxOutputTokens());
    }

    @Test
    void aiRequest_withNullConfig_createsDefaultConfig() {
        List<AiMessage> messages = Collections.singletonList(new AiMessage("user", "hello"));

        AiRequest request = new AiRequest(messages, "model", null, null);

        assertSame(messages, request.getMessages());
        assertEquals("model", request.getModelId());
        assertEquals(0.7f, request.getConfig().getTemperature());
        assertNull(request.getTools());
    }

    @Test
    void aiResponse_storesAllConstructorFields() {
        List<ToolCall> toolCalls = Collections.singletonList(new ToolCall("tool", Collections.emptyMap()));

        AiResponse response = new AiResponse("content", "provider", "model", 1, 2, 3L, toolCalls, "stop");

        assertEquals("content", response.getContent());
        assertEquals("provider", response.getModelProvider());
        assertEquals("model", response.getModelId());
        assertEquals(1, response.getInputTokens());
        assertEquals(2, response.getOutputTokens());
        assertEquals(3L, response.getDurationMs());
        assertSame(toolCalls, response.getToolCalls());
        assertEquals("stop", response.getFinishReason());
    }

    @Test
    void toolCall_storesNameAndParams() {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("text", "hello");

        ToolCall toolCall = new ToolCall("echo", params);

        assertEquals("echo", toolCall.getName());
        assertSame(params, toolCall.getParams());
    }

    @Test
    void toolDefinition_storesSchemaMetadata() {
        ToolDefinition definition = new ToolDefinition("name", "description", "{schema}");

        assertEquals("name", definition.getName());
        assertEquals("description", definition.getDescription());
        assertEquals("{schema}", definition.getParametersSchema());
    }

    @Test
    void toolResult_storesExecutionResult() {
        ToolResult result = new ToolResult("calculator", true, "4");

        assertEquals("calculator", result.getToolName());
        assertEquals("4", result.getResult());
        assertEquals(true, result.isSuccess());
    }

    @Test
    void modelInfo_storesDisplayMetadata() {
        ModelInfo info = new ModelInfo("id", "name", "description");

        assertEquals("id", info.getId());
        assertEquals("name", info.getName());
        assertEquals("description", info.getDescription());
    }

    @Test
    void availableModelInfo_exposesPublicFields() {
        AvailableModelInfo info = new AvailableModelInfo("provider", "Provider", "model", "Model");

        assertEquals("provider", info.providerId);
        assertEquals("Provider", info.providerName);
        assertEquals("model", info.modelId);
        assertEquals("Model", info.modelName);
    }

    @Test
    void message_defaultConstructorAndSettersRoundTrip() {
        Message message = new Message();
        List<byte[]> images = Collections.singletonList(new byte[] {1});

        message.setId("message-id");
        message.setConversationId("conversation-id");
        message.setRole("assistant");
        message.setContent("content");
        message.setModelProvider("provider");
        message.setModelId("model");
        message.setInputTokens(1);
        message.setOutputTokens(2);
        message.setDurationMs(3);
        message.setCreatedAt("created");
        message.setImages(images);

        assertEquals("message-id", message.getId());
        assertEquals("conversation-id", message.getConversationId());
        assertEquals("assistant", message.getRole());
        assertEquals("content", message.getContent());
        assertEquals("provider", message.getModelProvider());
        assertEquals("model", message.getModelId());
        assertEquals(1, message.getInputTokens());
        assertEquals(2, message.getOutputTokens());
        assertEquals(3, message.getDurationMs());
        assertEquals("created", message.getCreatedAt());
        assertSame(images, message.getImages());
    }

    @Test
    void message_constructorSetsCoreFields() {
        Message message = new Message("id", "conversation", "user", "hello");

        assertEquals("id", message.getId());
        assertEquals("conversation", message.getConversationId());
        assertEquals("user", message.getRole());
        assertEquals("hello", message.getContent());
    }

    @Test
    void conversation_defaultConstructorAndSettersRoundTrip() {
        Conversation conversation = new Conversation();

        conversation.setId("conversation-id");
        conversation.setTitle("title");
        conversation.setChannelId("channel-id");
        conversation.setSystemPrompt("system");
        conversation.setModelProvider("provider");
        conversation.setModelId("model");
        conversation.setMessageCount(4);
        conversation.setTokenCount(5);
        conversation.setLastMessagePreview("preview");
        conversation.setArchived(true);
        conversation.setCreatedAt("created");
        conversation.setUpdatedAt("updated");

        assertEquals("conversation-id", conversation.getId());
        assertEquals("title", conversation.getTitle());
        assertEquals("channel-id", conversation.getChannelId());
        assertEquals("system", conversation.getSystemPrompt());
        assertEquals("provider", conversation.getModelProvider());
        assertEquals("model", conversation.getModelId());
        assertEquals(4, conversation.getMessageCount());
        assertEquals(5, conversation.getTokenCount());
        assertEquals("preview", conversation.getLastMessagePreview());
        assertTrue(conversation.isArchived());
        assertEquals("created", conversation.getCreatedAt());
        assertEquals("updated", conversation.getUpdatedAt());
    }

    @Test
    void conversation_constructorSetsIdTitleAndDefaultsArchivedFalse() {
        Conversation conversation = new Conversation("id", "title");

        assertEquals("id", conversation.getId());
        assertEquals("title", conversation.getTitle());
        assertFalse(conversation.isArchived());
    }
}