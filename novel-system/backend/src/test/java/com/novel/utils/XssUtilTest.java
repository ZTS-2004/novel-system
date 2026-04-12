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

    @Test
    @DisplayName("stripXss - 剥离所有HTML标签")
    void testStripXssScriptTag() {
        String input = "<script>alert('xss')</script>Hello";
        String result = XssUtil.stripXss(input);
        assertFalse(result.contains("<script>"));
        assertTrue(result.contains("Hello"));
    }

    @Test
    @DisplayName("stripXss - 剥离事件属性")
    void testStripXssOnEvent() {
        String input = "<img src=\"x\" onerror=\"alert('xss')\">";
        String result = XssUtil.stripXss(input);
        assertFalse(result.contains("onerror"));
        assertFalse(result.contains("<img"));
    }

    @Test
    @DisplayName("stripXss - 正常文本不受影响")
    void testStripXssNormalText() {
        String input = "这是一段正常的文本";
        String result = XssUtil.stripXss(input);
        assertEquals(input, result);
    }

    @Test
    @DisplayName("stripXss - null值处理")
    void testStripXssNull() {
        assertNull(XssUtil.stripXss(null));
    }

    @Test
    @DisplayName("stripXss - 剥离所有HTML保留纯文本")
    void testStripXssAllHtml() {
        String input = "<p>Hello</p><b>World</b>";
        String result = XssUtil.stripXss(input);
        assertFalse(result.contains("<p>"));
        assertFalse(result.contains("<b>"));
        assertTrue(result.contains("Hello"));
        assertTrue(result.contains("World"));
    }
}
