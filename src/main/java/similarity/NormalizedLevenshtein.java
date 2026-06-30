package similarity;

public class NormalizedLevenshtein implements NormalizedStringDistance, NormalizedStringSimilarity {

    private final Levenshtein levenshtein = new Levenshtein();

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        if (s1.isEmpty() && s2.isEmpty()) return 0.0;
        int maxLen = Math.max(s1.length(), s2.length());
        return levenshtein.distance(s1, s2) / maxLen;
    }

    @Override
    public double similarity(String s1, String s2) {
        return 1.0 - distance(s1, s2);
    }
}
