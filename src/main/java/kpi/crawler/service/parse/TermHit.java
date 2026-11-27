package kpi.crawler.service.parse;

/** Входження терміну: позиція в тексті та фрагмент навколо нього. */
public record TermHit(int position, String snippet) {
}
