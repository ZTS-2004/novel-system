package com.novel.utils;

public class XssUtil {

    private static final String[] XSS_PATTERNS = {
        "<script[^>]*?>.*?</script>",
        "javascript:",
        "on\\w+\\s*=",
        "<iframe[^>]*?>.*?</iframe>",
        "<embed[^>]*?>.*?</embed>",
        "<object[^>]*?>.*?</object>"
    };

    public static String clean(String input) {
        if (input == null) {
            return null;
        }
        String result = input;
        for (String pattern : XSS_PATTERNS) {
            result = result.replaceAll("(?i)" + pattern, "");
        }
        return result;
    }

    public static boolean isValid(String input) {
        if (input == null) {
            return true;
        }
        for (String pattern : XSS_PATTERNS) {
            if (input.matches("(?i).*" + pattern + ".*")) {
                return false;
            }
        }
        return true;
    }
}