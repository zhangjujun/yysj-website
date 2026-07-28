package com.yysj.util;

/**
 * XSS转义工具
 * 转义 HTML 特殊字符: < > & " ' /
 */
public final class HtmlUtils {

    private HtmlUtils() {}

    private static final String[] ESCAPE_CHARS = {
            "&", "<", ">", "\"", "'", "/"
    };

    private static final String[] ESCAPED_CHARS = {
            "&amp;", "&lt;", "&gt;", "&quot;", "&#x27;", "&#x2F;"
    };

    /**
     * 对字符串进行HTML转义
     * @param input 原始字符串
     * @return 转义后的字符串，若输入为null则返回null
     */
    public static String escape(String input) {
        if (input == null) {
            return null;
        }

        String result = input;
        for (int i = 0; i < ESCAPE_CHARS.length; i++) {
            result = result.replace(ESCAPE_CHARS[i], ESCAPED_CHARS[i]);
        }
        return result;
    }

    /**
     * 反转义HTML实体字符
     * @param input 转义后的字符串
     * @return 原始字符串，若输入为null则返回null
     */
    public static String unescape(String input) {
        if (input == null) {
            return null;
        }

        String result = input;
        for (int i = 0; i < ESCAPED_CHARS.length; i++) {
            result = result.replace(ESCAPED_CHARS[i], ESCAPE_CHARS[i]);
        }
        return result;
    }
}
