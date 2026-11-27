package kpi.crawler.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Екранування тексту для вставки в HTML. */
public final class Html {
    private Html() {
    }

    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder b = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&' -> b.append("&amp;");
                case '<' -> b.append("&lt;");
                case '>' -> b.append("&gt;");
                case '"' -> b.append("&quot;");
                case '\'' -> b.append("&#x27;");
                default -> b.append(c);
            }
        }
        return b.toString();
    }

    /** Екранований фрагмент тексту з виділеним (mark) терміном. */
    public static String highlight(String snippet, String term) {
        String escaped = escape(snippet);
        if (term == null || term.isBlank()) {
            return escaped;
        }
        Pattern p = Pattern.compile(Pattern.quote(escape(term)), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        return p.matcher(escaped).replaceAll(m -> "<mark>" + Matcher.quoteReplacement(m.group()) + "</mark>");
    }
}
