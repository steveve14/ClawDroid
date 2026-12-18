package com.clawdroid.feature.tools.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clawdroid.core.model.ToolCall;
import com.google.gson.Gson;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

class NanoFunctionCallingParserTest {

    private NanoFunctionCallingParser parser;

    @BeforeEach
    void setUp() {
        parser = new NanoFunctionCallingParser(new Gson());
    }

    @Test
    void parse_withNoToolCalls_returnsPlainTextOnly() {
        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse("그냥 일반 응답입니다.");

        assertEquals("그냥 일반 응답입니다.", parsed.getTextContent());
        assertFalse(parsed.hasToolCalls());
        assertTrue(parsed.getToolCalls().isEmpty());
    }

    @Test
    void parse_withValidToolCall_extractsNameAndParams() {
        String response = "계산할게요 <tool_call>{\"name\":\"calculator\",\"params\":{\"expression\":\"2+3\"}}</tool_call> 완료";

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);

        assertEquals("계산할게요  완료", parsed.getTextContent());
        assertTrue(parsed.hasToolCalls());
        ToolCall toolCall = parsed.getToolCalls().get(0);
        assertEquals("calculator", toolCall.getName());
        assertEquals("2+3", toolCall.getParams().get("expression"));
    }

    @Test
    void parse_multipleToolCalls_returnsAllCallsInOrder() {
        String response = """
                start
                <tool_call>{"name":"calculator","params":{"expression":"1+1"}}</tool_call>
                middle
                <tool_call>{"name":"browser","params":{"url":"https://example.com"}}</tool_call>
                end
                """;

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);
        List<ToolCall> toolCalls = parsed.getToolCalls();

        assertEquals(2, toolCalls.size());
        assertEquals("calculator", toolCalls.get(0).getName());
        assertEquals("1+1", toolCalls.get(0).getParams().get("expression"));
        assertEquals("browser", toolCalls.get(1).getName());
        assertEquals("https://example.com", toolCalls.get(1).getParams().get("url"));
        assertFalse(parsed.getTextContent().contains("tool_call"));
    }

    @Test
    void parse_withMissingParams_usesEmptyParamMap() {
        String response = "<tool_call>{\"name\":\"camera\"}</tool_call>";

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);

        assertEquals(1, parsed.getToolCalls().size());
        assertEquals("camera", parsed.getToolCalls().get(0).getName());
        assertTrue(parsed.getToolCalls().get(0).getParams().isEmpty());
    }

    @Test
    void parse_withMissingName_skipsToolCall() {
        String response = "before <tool_call>{\"params\":{\"x\":1}}</tool_call> after";

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);

        assertTrue(parsed.getToolCalls().isEmpty());
        assertEquals("before  after", parsed.getTextContent());
    }

    @Test
    void parse_withMalformedJson_skipsCallAndRemovesMarkup() {
        String response = "before <tool_call>{bad json}</tool_call> after";

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);

        assertTrue(parsed.getToolCalls().isEmpty());
        assertEquals("before  after", parsed.getTextContent());
    }

    @Test
    void parse_withNestedParams_preservesNestedMapValues() {
        String response = "<tool_call>{\"name\":\"file\",\"params\":{\"path\":\"a.txt\",\"meta\":{\"attempt\":3}}}</tool_call>";

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);
        Map<String, Object> params = parsed.getToolCalls().get(0).getParams();

        assertEquals("a.txt", params.get("path"));
        @SuppressWarnings("unchecked")
        Map<String, Object> meta = (Map<String, Object>) params.get("meta");
        assertEquals(3.0, meta.get("attempt"));
    }

    @Test
    void parse_withWhitespaceInsideTags_acceptsCall() {
        String response = "<tool_call>\n  {\"name\":\"alarm\",\"params\":{\"hour\":7}}\n</tool_call>";

        NanoFunctionCallingParser.ParsedResponse parsed = parser.parse(response);

        assertEquals(1, parsed.getToolCalls().size());
        assertEquals("alarm", parsed.getToolCalls().get(0).getName());
        assertEquals(7.0, parsed.getToolCalls().get(0).getParams().get("hour"));
    }
}