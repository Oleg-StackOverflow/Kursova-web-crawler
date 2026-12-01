package kpi.crawler.service.memento;

import java.util.List;
import java.util.Map;

import kpi.crawler.service.QueueItem;
import kpi.crawler.service.storage.SavedPage;

// Вміст знімка, що серіалізується в JSON
record SessionState(List<QueueItem> queue, List<String> visited, List<String> queued,
                    List<SavedPage> saved, Map<String, Integer> filterStats) {
}
