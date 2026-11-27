package kpi.crawler.service.parse;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Шукає всі входження терміну в тексті сторінки (без урахування регістру) з контекстом. */
public class TermFinder {
    private final int context;

    public TermFinder() {
        this(80);
    }

    public TermFinder(int context) {
        this.context = context;
    }

    public List<TermHit> find(String text, String term) {
        List<TermHit> found = new ArrayList<>();
        if (term == null || term.isBlank()) {
            return found;
        }
        Matcher m = Pattern.compile(Pattern.quote(term), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                .matcher(text);
        while (m.find()) {
            int a = Math.max(0, m.start() - context);
            int b = Math.min(text.length(), m.end() + context);
            String snippet = (a > 0 ? "…" : "") + text.substring(a, b) + (b < text.length() ? "…" : "");
            found.add(new TermHit(m.start(), snippet));
        }
        return found;
    }
}
