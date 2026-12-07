package kpi.crawler.p2p;

import java.util.ArrayList;
import java.util.List;

import kpi.crawler.service.PageAnalyser;
import kpi.crawler.service.PageResult;

// Аналіз сторінок лише на цьому вузлі.
public class LocalDispatcher implements WorkDispatcher {
    private final PageAnalyser analyser;

    public LocalDispatcher(PageAnalyser analyser) {
        this.analyser = analyser;
    }

    @Override
    public int capacity() {
        return 1;
    }

    @Override
    public List<PageResult> analyse(List<String> urls, String term) {
        List<PageResult> results = new ArrayList<>();
        for (String url : urls) {
            results.add(analyser.analyse(url, term));
        }
        return results;
    }
}
