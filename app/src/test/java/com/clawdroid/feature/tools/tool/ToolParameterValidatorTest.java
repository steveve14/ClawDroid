package com.clawdroid.feature.tools.tool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ToolParameterValidatorTest {

    private ToolParameterValidator validator;
    private JsonObject schema;

    @BeforeEach
    void setUp() {
        validator = new ToolParameterValidator();
        schema = new JsonObject();
        schema.addProperty("type", "object");

        JsonObject properties = new JsonObject();
        JsonObject action = new JsonObject();
        action.addProperty("type", "string");
        JsonArray enumValues = new JsonArray();
        enumValues.add("read");
        enumValues.add("write");
        action.add("enum", enumValues);
        properties.add("action", action);

        JsonObject title = new JsonObject();
        title.addProperty("type", "string");
        title.addProperty("maxLength", 5);
        properties.add("title", title);

        JsonObject count = new JsonObject();
        count.addProperty("type", "integer");
        count.addProperty("minimum", 1);
        count.addProperty("maximum", 3);
        properties.add("count", count);

        schema.add("properties", properties);
        JsonArray required = new JsonArray();
        required.add("action");
        schema.add("required", required);
    }

    @Test
    void validate_acceptsValidParams() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("title", "hello");
        params.addProperty("count", 2);

        assertNull(validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsMissingRequiredParam() {
        JsonObject params = new JsonObject();

        assertEquals("필수 파라미터가 누락되었습니다: action",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsUnknownParam() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("extra", "value");

        assertEquals("허용되지 않은 파라미터입니다: extra",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsEnumValueOutsideAllowList() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "delete");

        assertEquals("action 파라미터 값이 허용 목록에 없습니다: delete",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsTooLongString() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("title", "toolong");

        assertEquals("title 파라미터가 너무 깁니다 (최대 5자).",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsIntegerOutsideBounds() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("count", 4);

        assertEquals("count 파라미터가 최대값보다 큽니다: 3",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsNullParams() {
        assertEquals("파라미터는 JSON 객체여야 합니다.",
                validator.validate("test", schema, null));
    }

    @Test
    void validate_rejectsRequiredParamSetToJsonNull() {
        JsonObject params = new JsonObject();
        params.add("action", JsonNull.INSTANCE);

        assertEquals("필수 파라미터가 누락되었습니다: action",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsOptionalParamSetToJsonNull() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.add("title", JsonNull.INSTANCE);

        assertEquals("title 파라미터는 null일 수 없습니다.",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsStringTypeMismatch() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("title", 123);

        assertEquals("title 파라미터는 문자열이어야 합니다.",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsIntegerTypeMismatchForDecimal() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("count", 2.5);

        assertEquals("count 파라미터는 정수여야 합니다.",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_acceptsNumberTypeForIntegerAndDecimalValues() {
        addProperty("score", "number");
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("score", 2.5);

        assertNull(validator.validate("test", schema, params));

        params.addProperty("score", 2);
        assertNull(validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsNumberTypeMismatch() {
        addProperty("score", "number");
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("score", "high");

        assertEquals("score 파라미터는 숫자여야 합니다.",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_acceptsBooleanObjectAndArrayTypes() {
        addProperty("enabled", "boolean");
        addProperty("metadata", "object");
        addProperty("items", "array");
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("enabled", true);
        params.add("metadata", new JsonObject());
        params.add("items", new JsonArray());

        assertNull(validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsBooleanObjectAndArrayTypeMismatches() {
        addProperty("enabled", "boolean");
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("enabled", "yes");

        assertEquals("enabled 파라미터는 boolean이어야 합니다.",
                validator.validate("test", schema, params));

        addProperty("metadata", "object");
        params.remove("enabled");
        params.addProperty("metadata", "not-object");
        assertEquals("metadata 파라미터는 객체여야 합니다.",
                validator.validate("test", schema, params));

        addProperty("items", "array");
        params.remove("metadata");
        params.addProperty("items", "not-array");
        assertEquals("items 파라미터는 배열이어야 합니다.",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_rejectsIntegerBelowMinimum() {
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("count", 0);

        assertEquals("count 파라미터가 최소값보다 작습니다: 1",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_appliesDefaultMaxStringLengthWhenSchemaOmitsMaxLength() {
        addProperty("note", "string");
        JsonObject params = new JsonObject();
        params.addProperty("action", "read");
        params.addProperty("note", "x".repeat(2049));

        assertEquals("note 파라미터가 너무 깁니다 (최대 2048자).",
                validator.validate("test", schema, params));
    }

    @Test
    void validate_acceptsEmptyParamsWhenSchemaHasNoRequiredProperties() {
        JsonObject emptySchema = new JsonObject();
        emptySchema.addProperty("type", "object");

        assertNull(validator.validate("test", emptySchema, new JsonObject()));
    }

    private void addProperty(String name, String type) {
        JsonObject properties = schema.getAsJsonObject("properties");
        JsonObject property = new JsonObject();
        property.addProperty("type", type);
        properties.add(name, property);
    }
}