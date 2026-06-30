package similarity;

public class RatcliffObershelp implements NormalizedStringSimilarity, NormalizedStringDistance {

    @Override
    public double similarity(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        if (s1.equals(s2)) return 1.0;
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;
        int matched = countMatchingChars(s1, 0, s1.length(), s2, 0, s2.length());
        return 2.0 * matched / (s1.length() + s2.length());
    }

    @Override
    public double distance(String s1, String s2) {
        return 1.0 - similarity(s1, s2);
    }

    private int countMatchingChars(String s1, int lo1, int hi1, String s2, int lo2, int hi2) {
        if (lo1 >= hi1 || lo2 >= hi2) return 0;
        // Find longest common substring
        int bestLen = 0, bestI = lo1, bestJ = lo2;
        for (int i = lo1; i < hi1; i++) {
            for (int j = lo2; j < hi2; j++) {
                int len = 0;
                while (i + len < hi1 && j + len < hi2 && s1.charAt(i + len) == s2.charAt(j + len)) len++;
                if (len > bestLen) { bestLen = len; bestI = i; bestJ = j; }
            }
        }
        if (bestLen == 0) return 0;
        return bestLen
                + countMatchingChars(s1, lo1, bestI, s2, lo2, bestJ)
                + countMatchingChars(s1, bestI + bestLen, hi1, s2, bestJ + bestLen, hi2);
    }
}
