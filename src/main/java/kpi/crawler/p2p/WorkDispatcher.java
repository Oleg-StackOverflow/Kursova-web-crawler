package kpi.crawler.p2p;

import java.util.List;

import kpi.crawler.service.PageResult;

// Хто аналізує сторінки: лише цей вузол чи вся мережа.
public interface WorkDispatcher {
    // Скільки адрес варто передати за один крок.
    int capacity();

    List<PageResult> analyse(List<String> urls, String term);
}
