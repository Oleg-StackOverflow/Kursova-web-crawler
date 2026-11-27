package kpi.crawler.db;

/** Помилка роботи з базою даних (неперевірюваний виняток над SQLException). */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
