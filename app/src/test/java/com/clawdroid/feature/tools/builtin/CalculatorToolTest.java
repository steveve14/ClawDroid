package com.clawdroid.feature.tools.builtin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clawdroid.core.model.ToolResult;
import com.google.gson.JsonObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CalculatorToolTest {

    private CalculatorTool tool;

    @BeforeEach
    void setUp() {
        tool = new CalculatorTool();
    }

    @Test
    void execute_withBasicAddition_returnsIntegerResult() {
        assertSuccessfulCalculation("2+3", "5");
    }

    @Test
    void execute_withOperatorPrecedence_appliesMultiplicationBeforeAddition() {
        assertSuccessfulCalculation("2+3*4", "14");
    }

    @Test
    void execute_withParentheses_overridesPrecedence() {
        assertSuccessfulCalculation("(2+3)*4", "20");
    }

    @Test
    void execute_withDivision_returnsDecimalResult() {
        assertSuccessfulCalculation("10/4", "2.5");
    }

    @Test
    void execute_withModulo_returnsRemainder() {
        assertSuccessfulCalculation("10%4", "2");
    }

    @Test
    void execute_withExponent_returnsPowerResult() {
        assertSuccessfulCalculation("2^10", "1024");
    }

    @Test
    void execute_withUnaryNegative_returnsNegativeResult() {
        assertSuccessfulCalculation("-2*3", "-6");
    }

    @Test
    void execute_withSqrtFunction_returnsSquareRoot() {
        assertSuccessfulCalculation("sqrt(16)", "4");
    }

    @Test
    void execute_withAbsFunction_returnsAbsoluteValue() {
        assertSuccessfulCalculation("abs(-9)", "9");
    }

    @Test
    void execute_withTrigonometricDegrees_returnsExpectedValue() {
        assertSuccessfulCalculation("sin(90)", "1");
    }

    @Test
    void execute_withPiConstant_usesMathConstant() {
        ToolResult result = tool.execute(params("PI")).blockingGet();

        assertTrue(result.isSuccess());
        assertEquals(String.valueOf(Math.PI), result.getResult());
    }

    @Test
    void execute_withNestedFunctions_returnsExpectedValue() {
        assertSuccessfulCalculation("round(sqrt(15))", "4");
    }

    @Test
    void execute_withMissingExpression_returnsError() {
        ToolResult result = tool.execute(new JsonObject()).blockingGet();

        assertFalse(result.isSuccess());
        assertEquals("expression 파라미터가 필요합니다.", result.getResult());
    }

    @Test
    void execute_withEmptyExpression_returnsError() {
        ToolResult result = tool.execute(params("")).blockingGet();

        assertFalse(result.isSuccess());
        assertEquals("expression 파라미터가 필요합니다.", result.getResult());
    }

    @Test
    void execute_withTooLongExpression_returnsError() {
        String longExpression = "1".repeat(501);

        ToolResult result = tool.execute(params(longExpression)).blockingGet();

        assertFalse(result.isSuccess());
        assertEquals("수식이 너무 깁니다 (최대 500자).", result.getResult());
    }

    @Test
    void execute_withMalformedExpression_returnsCalculationError() {
        ToolResult result = tool.execute(params("2+")).blockingGet();

        assertFalse(result.isSuccess());
        assertTrue(result.getResult().startsWith("계산 오류:"));
    }

    @Test
    void execute_withUnknownFunction_returnsCalculationError() {
        ToolResult result = tool.execute(params("unknown(1)")).blockingGet();

        assertFalse(result.isSuccess());
        assertTrue(result.getResult().contains("Unknown function: unknown"));
    }

    @Test
    void getParameters_declaresExpressionAsRequiredString() {
        JsonObject parameters = tool.getParameters();

        assertEquals("object", parameters.get("type").getAsString());
        assertTrue(parameters.getAsJsonArray("required").contains(new com.google.gson.JsonPrimitive("expression")));
        assertEquals("string", parameters.getAsJsonObject("properties")
                .getAsJsonObject("expression")
                .get("type")
                .getAsString());
    }

    private void assertSuccessfulCalculation(String expression, String expected) {
        ToolResult result = tool.execute(params(expression)).blockingGet();

        assertTrue(result.isSuccess());
        assertEquals("calculator", result.getToolName());
        assertEquals(expected, result.getResult());
    }

    private JsonObject params(String expression) {
        JsonObject params = new JsonObject();
        params.addProperty("expression", expression);
        return params;
    }
}