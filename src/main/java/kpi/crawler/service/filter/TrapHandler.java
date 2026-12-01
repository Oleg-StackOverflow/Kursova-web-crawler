package kpi.crawler.service.filter;

import java.util.regex.Pattern;

// Відсікає «пастки» для сканера: вихід з акаунта, сортування, календарі, дуже довгі URL.
public class TrapHandler extends LinkHandler {
    private static final Pattern TRAPS = Pattern.compile(
            "(logout|signout|login|/cart|[?&](sort|order|sessionid|replytocom)=|/calendar/)",
            Pattern.CASE_INSENSITIVE);

    @Override
    protected boolean rejects(String url, CrawlContext ctx) {
        return url.length() > 300 || TRAPS.matcher(url).find();
    }

    @Override
    protected String reason() {
        return "службове посилання або пастка для сканера";
    }
}
