package kpi.crawler.service.filter;

/*
  Лабораторна робота №5 — шаблон «Chain of Responsibility» (Ланцюжок обов'язків).
 
  LinkHandler — Handler: спільний інтерфейс і посилання на наступний обробник.
  Нащадки (ConcreteHandler) перевіряють одну умову: або відхиляють посилання
  (ланцюжок зупиняється), або передають його далі.
 */
public abstract class LinkHandler {
    private LinkHandler next;

    // Повертає переданий обробник, щоб можна було писати a.setNext(b).setNext(c)
    public LinkHandler setNext(LinkHandler handler) {
        this.next = handler;
        return handler;
    }

    public FilterDecision handle(String url, CrawlContext ctx) {
        if (rejects(url, ctx)) {
            return new FilterDecision(false, getClass().getSimpleName(), reason());
        }
        if (next != null) {
            return next.handle(url, ctx);
        }
        return FilterDecision.accept();             // кінець ланцюжка — посилання прийнято
    }

    // Умова відхилення, яку перевіряє конкретний обробник
    protected abstract boolean rejects(String url, CrawlContext ctx);

    // Пояснення для статистики
    protected abstract String reason();
}
