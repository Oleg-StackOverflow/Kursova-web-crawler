package kpi.crawler.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Допоміжні функції для роботи з часом (рядки ISO-8601, як у БД). */
public final class Times {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Times() {
    }

    public static String nowIso() {
        return LocalDateTime.now().format(ISO);
    }
}
