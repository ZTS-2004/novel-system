package com.novel.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XssUtilTest {

    @Test
    @DisplayName("XSS过滤 - script标签")
    void testCleanScriptTag() {
        String input = "<script>alert('xss')</script>Hello";
        String result = XssUtil.clean(input);
        
        assertFalse(result.contains("<script>"));
        assertTrue(result.contains("Hello"));
    }

    @Test
    @DisplayName("XSS过滤 - 正常文本")
    void testCleanNormalText() {
        String input = "这是一段正常的文本";
        String result = XssUtil.clean(input);
        
        assertEquals(input, result);
    }

    @Test
    @DisplayName("XSS过滤 - null值处理")
    void testCleanNull() {
        String result = XssUtil.clean(null);
        assertNull(result);
    }

    @Test
    @DisplayName("XSS过滤 - 空字符串")
    void testCleanEmpty() {
        String result = XssUtil.clean("");
        assertEquals("", result);
    }

    @Test
    @DisplayName("XSS过滤 - javascript协议")
    void testCleanJavascriptProtocol() {
        String input = "<a href=\"javascript:alert('xss')\">click</a>";
        String result = XssUtil.clean(input);
        
        assertFalse(result.contains("javascript:"));
    }

    @Test
    @DisplayName("XSS过滤 - on事件属性")
    void testCleanOnEventAttribute() {
        String input = "<img src=\"x\" onerror=\"alert('xss')\">";
        String result = XssUtil.clean(input);
        
        assertFalse(result.contains("onerror"));
    }
}
