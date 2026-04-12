package com.novel.utils;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

public class XssUtil {

    private static final Safelist SAFE_LIST = Safelist.relaxed()
            .addTags("h1", "h2", "h3", "h4", "h5", "h6", "p", "br", "hr", "span", "div")
            .addAttributes("span", "class")
            .addAttributes("div", "class")
            .addProtocols("img", "src", "http", "https", "data");

    private static final Safelist STRIP_LIST = Safelist.none();

    public static String clean(String input) {
        if (input == null) {
            return null;
        }
        return Jsoup.clean(input, "", SAFE_LIST);
    }

    public static String stripXss(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = Jsoup.clean(input, "", STRIP_LIST);
        if (cleaned.isEmpty() && !input.trim().isEmpty()) {
            return input.replaceAll("<[^>]*>", "").trim();
        }
        return cleaned;
    }

    public static boolean isValid(String input) {
        if (input == null) {
            return true;
        }
        String cleaned = clean(input);
        return cleaned.equals(input);
    }
}
