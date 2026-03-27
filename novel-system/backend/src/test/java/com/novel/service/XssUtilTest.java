package com.novel.service;

import com.novel.utils.XssUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XssUtilTest {

    @Test
    void testCleanScriptTag() {
        String input = "<script>alert('xss')</script>Hello";
        String result = XssUtil.clean(input);
        assertFalse(result.contains("<script>"));
        assertTrue(result.contains("Hello"));
    }

    @Test
    void testCleanJavascriptProtocol() {
        String input = "javascript:alert('xss')";
        String result = XssUtil.clean(input);
        assertFalse(result.contains("javascript:"));
    }

    @Test
    void testCleanOnClickHandler() {
        String input = "<img src='x' onerror='alert(1)'>";
        String result = XssUtil.clean(input);
        assertFalse(result.contains("onerror="));
    }

    @Test
    void testCleanIframeTag() {
        String input = "<iframe src='http://evil.com'></iframe>Content";
        String result = XssUtil.clean(input);
        assertFalse(result.contains("<iframe>"));
    }

    @Test
    void testCleanNullInput() {
        assertNull(XssUtil.clean(null));
    }

    @Test
    void testCleanNormalText() {
        String input = "这是一段正常文本，不包含任何XSS攻击代码";
        String result = XssUtil.clean(input);
        assertEquals(input, result);
    }

    @Test
    void testIsValidWithXss() {
        assertFalse(XssUtil.isValid("<script>alert('xss')</script>"));
        assertFalse(XssUtil.isValid("javascript:alert('xss')"));
        assertFalse(XssUtil.isValid("<img onerror='alert(1)'>"));
    }

    @Test
    void testIsValidWithoutXss() {
        assertTrue(XssUtil.isValid("正常文本"));
        assertTrue(XssUtil.isValid(null));
    }
}