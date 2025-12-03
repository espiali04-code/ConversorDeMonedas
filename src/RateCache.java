import java.util.HashMap;
import java.util.Map;

public class RateCache {

    private static final long TTL_MS = 10 * 60 * 1000; // 10 minutos
    private final Map<String, CachedRates> cache = new HashMap<>();

    public Map<String, Double> getRatesIfFresh(String base) {
        CachedRates c = cache.get(base);
        if (c == null) return null;
        if (System.currentTimeMillis() - c.fetchedAt > TTL_MS) {
            cache.remove(base);
            return null;
        }
        return c.rates;
    }

    public void putRates(String base, Map<String, Double> rates) {
        cache.put(base, new CachedRates(rates, System.currentTimeMillis()));
    }

    private static class CachedRates {
        final Map<String, Double> rates;
        final long fetchedAt;
        CachedRates(Map<String, Double> r, long t) { rates = r; fetchedAt = t; }
    }
}
