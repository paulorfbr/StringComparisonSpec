package similarity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Cosine implements NormalizedStringSimilarity, NormalizedStringDistance {

    private final int k;

    public Cosine(int k) {
        this.k = k;
    }

    public Map<String, Integer> getProfile(String s) {
        if (s == null) throw new IllegalArgumentException("String must not be null");
        String stripped = s.replaceAll("\\s+", "");
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i <= stripped.length() - k; i++) {
            map.merge(stripped.substring(i, i + k), 1, Integer::sum);
        }
        return map;
    }

    public double similarity(Map<String, Integer> p1, Map<String, Integer> p2) {
        if (p1.isEmpty() || p2.isEmpty()) return 0.0;
        Set<String> all = new HashSet<>(p1.keySet());
        all.addAll(p2.keySet());
        double dot = 0, norm1 = 0, norm2 = 0;
        for (String gram : all) {
            double v1 = p1.getOrDefault(gram, 0);
            double v2 = p2.getOrDefault(gram, 0);
            dot += v1 * v2;
            norm1 += v1 * v1;
            norm2 += v2 * v2;
        }
        if (norm1 == 0 || norm2 == 0) return 0.0;
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    @Override
    public double similarity(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        return similarity(getProfile(s1), getProfile(s2));
    }

    @Override
    public double distance(String s1, String s2) {
        return 1.0 - similarity(s1, s2);
    }
}
