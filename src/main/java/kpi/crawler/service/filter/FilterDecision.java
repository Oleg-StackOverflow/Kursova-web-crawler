package kpi.crawler.service.filter;

// Рішення ланцюжка: прийнято посилання чи ні, хто і чому відхилив.
public record FilterDecision(boolean accepted, String handler, String reason) {
    public static FilterDecision accept() {
        return new FilterDecision(true, "", "");
    }
}
