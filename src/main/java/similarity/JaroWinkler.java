package similarity;

public class JaroWinkler implements NormalizedStringSimilarity, NormalizedStringDistance {

    private static final double WINKLER_P = 0.1;

    @Override
    public double similarity(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        if (s1.equals(s2)) return 1.0;
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;

        int matchWindow = Math.max(Math.max(s1.length(), s2.length()) / 2 - 1, 0);
        boolean[] s1Matched = new boolean[s1.length()];
        boolean[] s2Matched = new boolean[s2.length()];
        int matches = 0;

        for (int i = 0; i < s1.length(); i++) {
            int lo = Math.max(0, i - matchWindow);
            int hi = Math.min(i + matchWindow + 1, s2.length());
            for (int j = lo; j < hi; j++) {
                if (!s2Matched[j] && s1.charAt(i) == s2.charAt(j)) {
                    s1Matched[i] = true;
                    s2Matched[j] = true;
                    matches++;
                    break;
                }
            }
        }

        if (matches == 0) return 0.0;

        int transpositions = 0;
        int k = 0;
        for (int i = 0; i < s1.length(); i++) {
            if (!s1Matched[i]) continue;
            while (!s2Matched[k]) k++;
            if (s1.charAt(i) != s2.charAt(k)) transpositions++;
            k++;
        }

        double jaro = (matches / (double) s1.length()
                + matches / (double) s2.length()
                + (matches - transpositions / 2.0) / matches) / 3.0;

        // Winkler prefix bonus (up to 4 chars)
        int prefix = 0;
        for (int i = 0; i < Math.min(4, Math.min(s1.length(), s2.length())); i++) {
            if (s1.charAt(i) == s2.charAt(i)) prefix++;
            else break;
        }

        return jaro + prefix * WINKLER_P * (1.0 - jaro);
    }

    @Override
    public double distance(String s1, String s2) {
        return 1.0 - similarity(s1, s2);
    }
}
