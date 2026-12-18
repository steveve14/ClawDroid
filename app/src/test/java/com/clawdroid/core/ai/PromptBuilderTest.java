package com.clawdroid.core.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.clawdroid.core.model.AiMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class PromptBuilderTest {

    private PromptBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new PromptBuilder();
    }

    @Test
    void build_withAllInputs_ordersSystemHistoryToolAndUserMessages() {
        List<AiMessage> history = Arrays.asList(
                new AiMessage("user", "old question"),
                new AiMessage("assistant", "old answer"));

        List<AiMessage> messages = builder.build(
                "system prompt", history, "new question", "tool result");

        assertEquals(5, messages.size());
        assertMessage(messages.get(0), "system", "system prompt");
        assertMessage(messages.get(1), "user", "old question");
        assertMessage(messages.get(2), "assistant", "old answer");
        assertMessage(messages.get(3), "tool", "tool result");
        assertMessage(messages.get(4), "user", "new question");
    }

    @Test
    void build_withNullSystemPrompt_skipsSystemMessage() {
        List<AiMessage> messages = builder.build(null, null, "hello", null);

        assertEquals(1, messages.size());
        assertMessage(messages.get(0), "user", "hello");
    }

    @Test
    void build_withEmptySystemPrompt_skipsSystemMessage() {
        List<AiMessage> messages = builder.build("", null, "hello", null);

        assertEquals(1, messages.size());
        assertMessage(messages.get(0), "user", "hello");
    }

    @Test
    void build_withNullHistory_addsOnlyAvailableMessages() {
        List<AiMessage> messages = builder.build("system", null, "user", "tool");

        assertEquals(3, messages.size());
        assertMessage(messages.get(0), "system", "system");
        assertMessage(messages.get(1), "tool", "tool");
        assertMessage(messages.get(2), "user", "user");
    }

    @Test
    void build_withEmptyToolResults_skipsToolMessage() {
        List<AiMessage> messages = builder.build("system", null, "user", "");

        assertEquals(2, messages.size());
        assertMessage(messages.get(0), "system", "system");
        assertMessage(messages.get(1), "user", "user");
    }

    @Test
    void build_copiesHistoryListStructure() {
        List<AiMessage> history = new ArrayList<>();
        AiMessage historicalMessage = new AiMessage("assistant", "saved");
        history.add(historicalMessage);

        List<AiMessage> messages = builder.build(null, history, "current", null);
        history.add(new AiMessage("assistant", "late mutation"));

        assertEquals(2, messages.size());
        assertSame(historicalMessage, messages.get(0));
        assertMessage(messages.get(1), "user", "current");
    }

    @Test
    void build_withNullUserMessage_stillCreatesUserMessage() {
        List<AiMessage> messages = builder.build(null, null, null, null);

        assertEquals(1, messages.size());
        assertEquals("user", messages.get(0).getRole());
        assertNull(messages.get(0).getContent());
    }

    private void assertMessage(AiMessage message, String role, String content) {
        assertEquals(role, message.getRole());
        assertEquals(content, message.getContent());
    }
}