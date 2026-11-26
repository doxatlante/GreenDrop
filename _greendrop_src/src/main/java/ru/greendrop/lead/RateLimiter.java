package ru.greendrop.lead;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.springframework.stereotype.Component;
import ru.greendrop.config.LeadProperties;

/** Простой лимит в памяти: защищает форму от спама. На несколько серверов не рассчитан. */
@Component
public class RateLimiter {
    private final LeadProperties props;
    private final Map<String, Deque<Instant>> perIp = new HashMap<>();
    private final Deque<Instant> global = new ArrayDeque<>();

    public RateLimiter(LeadProperties props) { this.props = props; }

    public synchronized boolean allow(String ip, Instant now) {
        Instant border = now.minus(props.limitWindow());
        trim(global, border);
        for (Iterator<Deque<Instant>> it = perIp.values().iterator(); it.hasNext(); ) {
            Deque<Instant> hits = it.next();
            trim(hits, border);
            if (hits.isEmpty()) it.remove();
        }
        Deque<Instant> hits = perIp.computeIfAbsent(ip, k -> new ArrayDeque<>());
        if (hits.size() >= props.perIpLimit() || global.size() >= props.globalLimit()) {
            if (hits.isEmpty()) perIp.remove(ip);
            return false;
        }
        hits.addLast(now);
        global.addLast(now);
        return true;
    }

    private static void trim(Deque<Instant> hits, Instant border) {
        while (!hits.isEmpty() && hits.peekFirst().isBefore(border)) hits.removeFirst();
    }
}
