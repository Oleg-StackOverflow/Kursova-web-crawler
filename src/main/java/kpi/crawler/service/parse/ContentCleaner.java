package kpi.crawler.service.parse;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

/** Видаляє рекламу, JavaScript, стилі, коментарі та інші несемантичні вузли сторінки. */
public class ContentCleaner {
    /** Теги, що не несуть змісту сторінки. */
    static final String NON_SEMANTIC = "script, noscript, style, iframe, object, embed, svg, form";
    /** Класи та id рекламних блоків, банерів, трекерів. */
    static final Pattern AD_PATTERN = Pattern.compile(
            "(^|[-_ ])(ad|ads|advert|banner|promo|sponsor|popup|cookie)([-_ ]|$)", Pattern.CASE_INSENSITIVE);

    /** Очищує документ на місці; повертає кількість видалених елементів. */
    public int clean(Document doc) {
        int removed = 0;
        for (Element el : doc.select(NON_SEMANTIC)) {
            if (el.parent() != null) {
                el.remove();
                removed++;
            }
        }
        List<Comment> comments = new ArrayList<>();
        collectComments(doc, comments);
        for (Comment c : comments) {
            c.remove();
            removed++;
        }
        for (Element el : doc.getAllElements()) {
            if (el.ownerDocument() == null) {
                continue;                       // елемент уже видалено разом з батьківським
            }
            String marker = el.className() + " " + el.id();
            if (el != doc.body() && el != doc && AD_PATTERN.matcher(marker).find()) {
                el.remove();
                removed++;
                continue;
            }
            List<String> handlers = new ArrayList<>();
            for (Attribute a : el.attributes()) {
                if (a.getKey().toLowerCase().startsWith("on")) {     // onclick, onload...
                    handlers.add(a.getKey());
                }
            }
            handlers.forEach(el::removeAttr);
        }
        return removed;
    }

    private static void collectComments(Node node, List<Comment> out) {
        for (Node child : node.childNodes()) {
            if (child instanceof Comment c) {
                out.add(c);
            } else {
                collectComments(child, out);
            }
        }
    }
}
