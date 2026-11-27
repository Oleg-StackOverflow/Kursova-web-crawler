package kpi.crawler.service.fetch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Правила файлу robots.txt для нашого User-Agent (або для «*»). */
public class RobotsRules {
    private record Rule(String prefix, boolean allow) {
    }

    private static final class Group {
        final List<String> agents = new ArrayList<>();
        final List<Rule> rules = new ArrayList<>();
    }

    private final List<Rule> rules;

    private RobotsRules(List<Rule> rules) {
        this.rules = rules;
    }

    /** robots.txt відсутній — дозволено все. */
    public static RobotsRules allowAll() {
        return new RobotsRules(List.of());
    }

    public static RobotsRules parse(String text, String userAgent) {
        List<Group> groups = new ArrayList<>();
        Group current = null;
        boolean lastWasAgent = false;
        for (String raw : text.split("\\R")) {
            String line = raw.contains("#") ? raw.substring(0, raw.indexOf('#')) : raw;
            int colon = line.indexOf(':');
            if (colon < 0) {
                continue;
            }
            String key = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            String value = line.substring(colon + 1).trim();
            if (key.equals("user-agent")) {
                if (current == null || !lastWasAgent) {        // нова група правил
                    current = new Group();
                    groups.add(current);
                }
                current.agents.add(value.toLowerCase(Locale.ROOT));
                lastWasAgent = true;
            } else if ((key.equals("disallow") || key.equals("allow")) && current != null) {
                if (!value.isEmpty()) {                        // порожній Disallow — дозволено все
                    current.rules.add(new Rule(value, key.equals("allow")));
                }
                lastWasAgent = false;
            }
        }
        String agent = userAgent.toLowerCase(Locale.ROOT).split("/")[0];
        Group forAll = null;
        for (Group g : groups) {
            for (String a : g.agents) {
                if (!a.equals("*") && agent.contains(a)) {
                    return new RobotsRules(g.rules);
                }
                if (a.equals("*") && forAll == null) {
                    forAll = g;
                }
            }
        }
        return forAll == null ? allowAll() : new RobotsRules(forAll.rules);
    }

    /** Найдовше збіжне правило визначає результат; за замовчуванням — дозволено. */
    public boolean allowed(String pathAndQuery) {
        Rule best = null;
        for (Rule r : rules) {
            if (pathAndQuery.startsWith(r.prefix()) && (best == null || r.prefix().length() > best.prefix().length())) {
                best = r;
            }
        }
        return best == null || best.allow();
    }
}
