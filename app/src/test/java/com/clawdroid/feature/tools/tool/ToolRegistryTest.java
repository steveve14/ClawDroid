package com.clawdroid.feature.tools.tool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clawdroid.core.model.ToolDefinition;
import com.clawdroid.core.model.ToolResult;
import com.google.gson.JsonObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

class ToolRegistryTest {

    private ToolRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ToolRegistry();
    }

    @Test
    void register_storesToolByNameAndEnablesIt() {
        Tool tool = new SimpleTool("first");

        registry.register(tool);

        assertSame(tool, registry.getTool("first"));
        assertTrue(registry.isEnabled("first"));
    }

    @Test
    void register_multipleTools_preservesInsertionOrder() {
        registry.register(new SimpleTool("first"));
        registry.register(new SimpleTool("second"));
        registry.register(new SimpleTool("third"));

        List<Tool> tools = registry.getAllTools();

        assertEquals("first", tools.get(0).getName());
        assertEquals("second", tools.get(1).getName());
        assertEquals("third", tools.get(2).getName());
    }

    @Test
    void unregister_removesToolAndEnabledState() {
        registry.register(new SimpleTool("first"));

        registry.unregister("first");

        assertNull(registry.getTool("first"));
        assertFalse(registry.isEnabled("first"));
    }

    @Test
    void getAllTools_returnsIndependentList() {
        registry.register(new SimpleTool("first"));

        List<Tool> tools = registry.getAllTools();
        tools.clear();

        assertEquals(1, registry.getAllTools().size());
        assertEquals("first", registry.getAllTools().get(0).getName());
    }

    @Test
    void getEnabledTools_filtersDisabledToolsAndKeepsOrder() {
        registry.register(new SimpleTool("first"));
        registry.register(new SimpleTool("second"));
        registry.register(new SimpleTool("third"));
        registry.setEnabled("second", false);

        List<Tool> enabledTools = registry.getEnabledTools();

        assertEquals(2, enabledTools.size());
        assertEquals("first", enabledTools.get(0).getName());
        assertEquals("third", enabledTools.get(1).getName());
    }

    @Test
    void setEnabled_canReEnableTool() {
        registry.register(new SimpleTool("first"));

        registry.setEnabled("first", false);
        registry.setEnabled("first", true);

        assertTrue(registry.isEnabled("first"));
    }

    @Test
    void register_existingName_replacesToolAndResetsEnabledState() {
        Tool original = new SimpleTool("same", "original");
        Tool replacement = new SimpleTool("same", "replacement");
        registry.register(original);
        registry.setEnabled("same", false);

        registry.register(replacement);

        assertSame(replacement, registry.getTool("same"));
        assertTrue(registry.isEnabled("same"));
        assertEquals(1, registry.getAllTools().size());
    }

    @Test
    void getToolDefinitions_returnsOnlyEnabledToolSchemas() {
        registry.register(new SimpleTool("first", "First description"));
        registry.register(new SimpleTool("second", "Second description"));
        registry.setEnabled("second", false);

        List<ToolDefinition> definitions = registry.getToolDefinitions();

        assertEquals(1, definitions.size());
        assertEquals("first", definitions.get(0).getName());
        assertEquals("First description", definitions.get(0).getDescription());
        assertTrue(definitions.get(0).getParametersSchema().contains("\"type\":\"object\""));
    }

    private static class SimpleTool implements Tool {
        private final String name;
        private final String description;

        SimpleTool(String name) {
            this(name, name + " description");
        }

        SimpleTool(String name, String description) {
            this.name = name;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public JsonObject getParameters() {
            JsonObject parameters = new JsonObject();
            parameters.addProperty("type", "object");
            return parameters;
        }

        @Override
        public Single<ToolResult> execute(JsonObject params) {
            return Single.just(new ToolResult(name, true, "ok"));
        }
    }
}