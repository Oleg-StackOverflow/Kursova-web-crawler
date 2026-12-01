package kpi.crawler.service.memento;

/*
 Memento — незмінний знімок стану сесії сканування.
 Відкриті лише описові поля (для показу історії); сам стан доступний
 тільки класам пакета memento (CrawlSession та CrawlCaretaker).
 */
public final class CrawlMemento {
    private final long taskId;
    private final int pagesDone;
    private final int queueSize;
    private final String createdAt;
    private final String state;            // серіалізований стан (JSON), закритий для інших класів

    CrawlMemento(long taskId, int pagesDone, int queueSize, String createdAt, String state) {
        this.taskId = taskId;
        this.pagesDone = pagesDone;
        this.queueSize = queueSize;
        this.createdAt = createdAt;
        this.state = state;
    }

    String state() {
        return state;
    }

    public long getTaskId() { return taskId; }
    public int getPagesDone() { return pagesDone; }
    public int getQueueSize() { return queueSize; }
    public String getCreatedAt() { return createdAt; }
}
