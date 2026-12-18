package com.clawdroid.feature.channels.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

class ChannelMessageTest {

    @Test
    void inboundMessage_storesAllFieldsAndSetsTimestamp() {
        long before = System.currentTimeMillis();
        List<byte[]> images = Collections.singletonList(new byte[] {9});

        InboundMessage message = new InboundMessage(
                "channel", "sender", "Sender Name", "hello", images, "reply");

        long after = System.currentTimeMillis();
        assertEquals("channel", message.getChannelId());
        assertEquals("sender", message.getSenderId());
        assertEquals("Sender Name", message.getSenderName());
        assertEquals("hello", message.getContent());
        assertSame(images, message.getImages());
        assertEquals("reply", message.getReplyToId());
        assertTrue(message.getTimestamp() >= before);
        assertTrue(message.getTimestamp() <= after);
    }

    @Test
    void inboundMessage_acceptsNullOptionalFields() {
        InboundMessage message = new InboundMessage("channel", "sender", "name", "hello", null, null);

        assertNull(message.getImages());
        assertNull(message.getReplyToId());
    }

    @Test
    void outboundMessage_storesTargetAndOptionalReply() {
        OutboundMessage message = new OutboundMessage("channel", "target", "hello", "reply");

        assertEquals("channel", message.getChannelId());
        assertEquals("target", message.getTargetId());
        assertEquals("hello", message.getContent());
        assertEquals("reply", message.getReplyToId());
    }

    @Test
    void outboundMessage_acceptsNullReply() {
        OutboundMessage message = new OutboundMessage("channel", "target", "hello", null);

        assertNull(message.getReplyToId());
        assertNotNull(message.getContent());
    }
}