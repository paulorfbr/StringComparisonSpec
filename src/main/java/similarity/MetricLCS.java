package similarity;

public class MetricLCS implements NormalizedStringDistance {

    private final LongestCommonSubsequence lcs = new LongestCommonSubsequence();

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        if (s1.isEmpty() && s2.isEmpty()) return 0.0;
        int maxLen = Math.max(s1.length(), s2.length());
        return 1.0 - (double) lcs.lcsLength(s1, s2) / maxLen;
    }
}
