package similarity;

import java.util.HashSet;
import java.util.Set;

public class Jaccard implements NormalizedStringSimilarity, NormalizedStringDistance {

    private final int k;

    public Jaccard(int k) {
        this.k = k;
    }

    @Override
    public double similarity(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        if (s1.equals(s2)) return 1.0;
        Set<String> set1 = ngrams(s1);
        Set<String> set2 = ngrams(s2);
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        if (union.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        return (double) intersection.size() / union.size();
    }

    @Override
    public double distance(String s1, String s2) {
        return 1.0 - similarity(s1, s2);
    }

    private Set<String> ngrams(String s) {
        Set<String> set = new HashSet<>();
        for (int i = 0; i <= s.length() - k; i++) set.add(s.substring(i, i + k));
        return set;
    }
}
