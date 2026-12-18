package com.clawdroid.feature.tools.tool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;

import com.clawdroid.core.data.db.dao.ToolCallDao;
import com.clawdroid.core.data.db.entity.ToolCallEntity;
import com.clawdroid.core.model.ToolCall;
import com.clawdroid.core.model.ToolResult;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.LinkedHashMap;
import java.util.Map;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

class ToolExecutorTest {

    private ToolRegistry registry;
    private ToolCallDao toolCallDao;
    private ToolExecutor executor;

    @BeforeEach
    void setUp() {
        registry = new ToolRegistry();
        toolCallDao = mock(ToolCallDao.class);
        when(toolCallDao.insert(any(ToolCallEntity.class))).thenReturn(Completable.complete());
        executor = new ToolExecutor(
                registry,
                new Gson(),
                mock(Context.class),
                new ToolParameterValidator(),
                toolCallDao);
    }

    @Test
    void execute_withAuditMessageId_persistsSuccessfulToolCall() {
        registry.register(new EchoTool());
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("text", "hello");

        ToolResult result = executor.execute(new ToolCall("echo", params), "message-1")
                .blockingGet();

        assertTrue(result.isSuccess());
        ArgumentCaptor<ToolCallEntity> captor = ArgumentCaptor.forClass(ToolCallEntity.class);
        verify(toolCallDao).insert(captor.capture());
        ToolCallEntity entity = captor.getValue();
        assertEquals("message-1", entity.getMessageId());
        assertEquals("echo", entity.getToolName());
        assertEquals("success", entity.getStatus());
        assertEquals("hello", entity.getToolResult());
        assertEquals("{\"text\":\"hello\"}", entity.getToolParams());
    }

    @Test
    void execute_withoutToolName_returnsValidationErrorAndDoesNotAudit() {
        ToolResult result = executor.execute(new ToolCall("", new LinkedHashMap<>()), "message-1")
                .blockingGet();

        assertEquals("unknown", result.getToolName());
        assertEquals("도구 이름이 필요합니다.", result.getResult());
        verify(toolCallDao, never()).insert(any(ToolCallEntity.class));
    }

    @Test
    void execute_withUnknownTool_persistsErrorAudit() {
        ToolResult result = executor.execute(new ToolCall("missing", new LinkedHashMap<>()), "message-1")
                .blockingGet();

        assertEquals("missing", result.getToolName());
        assertEquals("도구를 찾을 수 없습니다: missing", result.getResult());
        ArgumentCaptor<ToolCallEntity> captor = ArgumentCaptor.forClass(ToolCallEntity.class);
        verify(toolCallDao).insert(captor.capture());
        assertEquals("error", captor.getValue().getStatus());
        assertEquals("missing", captor.getValue().getToolName());
    }

    @Test
    void execute_withDisabledTool_returnsErrorAndPersistsAudit() {
        registry.register(new EchoTool());
        registry.setEnabled("echo", false);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("text", "hello");

        ToolResult result = executor.execute(new ToolCall("echo", params), "message-1")
                .blockingGet();

        assertEquals("echo", result.getToolName());
        assertEquals("도구가 비활성화되어 있습니다: echo", result.getResult());
        ArgumentCaptor<ToolCallEntity> captor = ArgumentCaptor.forClass(ToolCallEntity.class);
        verify(toolCallDao).insert(captor.capture());
        assertEquals("error", captor.getValue().getStatus());
    }

    @Test
    void execute_withInvalidParams_returnsValidationErrorAndPersistsAudit() {
        registry.register(new EchoTool());

        ToolResult result = executor.execute(new ToolCall("echo", new LinkedHashMap<>()), "message-1")
                .blockingGet();

        assertEquals("필수 파라미터가 누락되었습니다: text", result.getResult());
        ArgumentCaptor<ToolCallEntity> captor = ArgumentCaptor.forClass(ToolCallEntity.class);
        verify(toolCallDao).insert(captor.capture());
        assertEquals("error", captor.getValue().getStatus());
        assertEquals("{}", captor.getValue().getToolParams());
    }

    @Test
    void execute_whenToolThrows_returnsExecutionErrorAndPersistsAudit() {
        registry.register(new FailingTool());

        ToolResult result = executor.execute(new ToolCall("fail", new LinkedHashMap<>()), "message-1")
                .blockingGet();

        assertEquals("fail", result.getToolName());
        assertEquals("도구 실행 오류: boom", result.getResult());
        ArgumentCaptor<ToolCallEntity> captor = ArgumentCaptor.forClass(ToolCallEntity.class);
        verify(toolCallDao).insert(captor.capture());
        assertEquals("error", captor.getValue().getStatus());
        assertEquals("도구 실행 오류: boom", captor.getValue().getToolResult());
    }

    private static class EchoTool implements Tool {

        @Override
        public String getName() {
            return "echo";
        }

        @Override
        public String getDescription() {
            return "Echoes text.";
        }

        @Override
        public JsonObject getParameters() {
            JsonObject params = new JsonObject();
            params.addProperty("type", "object");
            JsonObject properties = new JsonObject();
            JsonObject text = new JsonObject();
            text.addProperty("type", "string");
            text.addProperty("maxLength", 20);
            properties.add("text", text);
            params.add("properties", properties);
            JsonArray required = new JsonArray();
            required.add("text");
            params.add("required", required);
            return params;
        }

        @Override
        public Single<ToolResult> execute(JsonObject params) {
            return Single.just(new ToolResult("echo", true, params.get("text").getAsString()));
        }
    }

    private static class FailingTool implements Tool {

        @Override
        public String getName() {
            return "fail";
        }

        @Override
        public String getDescription() {
            return "Fails intentionally.";
        }

        @Override
        public JsonObject getParameters() {
            JsonObject params = new JsonObject();
            params.addProperty("type", "object");
            params.add("properties", new JsonObject());
            return params;
        }

        @Override
        public Single<ToolResult> execute(JsonObject params) {
            return Single.error(new RuntimeException("boom"));
        }
    }
}