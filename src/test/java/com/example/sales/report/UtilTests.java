package com.example.sales.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UtilTests {

    private Util util;

    @BeforeEach
    void setUp() {
        util = new Util(new ObjectMapper());
    }

    @Test
    void parsesJsonToRequestedType() {
        ParsedValue result = util.parseJsonToType("{\"value\":\"sales\"}", ParsedValue.class);

        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo("sales");
    }

    @Test
    void removesUtf8BomBeforeParsing() {
        ParsedValue result = util.parseJsonToType("\uFEFF{\"value\":\"sales\"}", ParsedValue.class);

        assertThat(result).isEqualTo(new ParsedValue("sales"));
    }

    @Test
    void throwsForInvalidJson() {
        assertThatThrownBy(() -> util.parseJsonToType("secret-payload", ParsedValue.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid JSON");
    }

    @Test
    void returnsNullForNullJson() {
        assertThat(util.parseJsonToType(null, ParsedValue.class)).isNull();
    }

    @Test
    void returnsNullForNullTargetType() {
        Object result = util.parseJsonToType("{}", null);

        assertThat(result).isNull();
    }

    private record ParsedValue(String value) {
    }
}
