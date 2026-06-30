package similarity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class QGram implements StringDistance {

    private final int k;

    public QGram(int k) {
        this.k = k;
    }

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        Map<String, Integer> p1 = profile(s1);
        Map<String, Integer> p2 = profile(s2);
        Set<String> all = new HashSet<>(p1.keySet());
        all.addAll(p2.keySet());
        int sum = 0;
        for (String gram : all) {
            sum += Math.abs(p1.getOrDefault(gram, 0) - p2.getOrDefault(gram, 0));
        }
        return sum;
    }

    Map<String, Integer> profile(String s) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i <= s.length() - k; i++) {
            String gram = s.substring(i, i + k);
            map.merge(gram, 1, Integer::sum);
        }
        return map;
    }
}
