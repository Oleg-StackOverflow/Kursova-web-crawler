package kpi.crawler.util;

import java.net.URI;
import java.net.URISyntaxException;

/** Розбір адрес URL без винятків: некоректна адреса дає порожні частини. */
public final class Urls {
    private Urls() {
    }

    private static URI parse(String url) {
        try {
            return new URI(url);
        } catch (URISyntaxException | NullPointerException e) {
            return null;
        }
    }

    public static String scheme(String url) {
        URI u = parse(url);
        return u == null || u.getScheme() == null ? "" : u.getScheme().toLowerCase();
    }

    /** Хост разом з портом, напр. 127.0.0.1:8080 (аналог netloc). */
    public static String netloc(String url) {
        URI u = parse(url);
        return u == null || u.getRawAuthority() == null ? "" : u.getRawAuthority().toLowerCase();
    }

    public static String path(String url) {
        URI u = parse(url);
        return u == null || u.getPath() == null ? "" : u.getPath();
    }

    public static String query(String url) {
        URI u = parse(url);
        return u == null || u.getRawQuery() == null ? "" : u.getRawQuery();
    }

    public static boolean isHttp(String url) {
        String s = scheme(url);
        return (s.equals("http") || s.equals("https")) && !netloc(url).isEmpty();
    }

    /** Адреса без фрагмента (#...). */
    public static String withoutFragment(String url) {
        int i = url.indexOf('#');
        return i >= 0 ? url.substring(0, i) : url;
    }
}
