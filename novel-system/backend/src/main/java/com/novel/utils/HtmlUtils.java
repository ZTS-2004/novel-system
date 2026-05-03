package com.novel.utils;

import java.util.regex.Pattern;

public class HtmlUtils {

    private static final Pattern SCRIPT_PATTERN = Pattern.compile(
        "<script[^>]*?>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern STYLE_PATTERN = Pattern.compile(
        "<style[^>]*?>.*?</style>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile(
        "<[^>]+>", Pattern.CASE_INSENSITIVE);
    private static final Pattern EVENT_HANDLER_PATTERN = Pattern.compile(
        "on\\w+\\s*=\\s*[\"'][^\"']*[\"']", Pattern.CASE_INSENSITIVE);

    public static String escapeHtml(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }

        String escaped = content;
        escaped = escaped.replace("&", "&amp;");
        escaped = escaped.replace("<", "&lt;");
        escaped = escaped.replace(">", "&gt;");
        escaped = escaped.replace("\"", "&quot;");
        escaped = escaped.replace("'", "&#x27;");
        escaped = escaped.replace("/", "&#x2F;");

        return escaped;
    }

    public static String removeHtmlTags(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }

        String removed = SCRIPT_PATTERN.matcher(content).replaceAll("");
        removed = STYLE_PATTERN.matcher(removed).replaceAll("");
        removed = HTML_TAG_PATTERN.matcher(removed).replaceAll("");
        removed = EVENT_HANDLER_PATTERN.matcher(removed).replaceAll("");

        return removed;
    }

    public static String sanitize(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }

        String removed = removeHtmlTags(content);
        return escapeHtml(removed);
    }
}
