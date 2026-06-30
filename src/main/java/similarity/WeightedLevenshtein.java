package similarity;

public class WeightedLevenshtein implements StringDistance {

    private final CharacterSubstitutionInterface substitution;

    public WeightedLevenshtein(CharacterSubstitutionInterface substitution) {
        this.substitution = substitution;
    }

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        int m = s1.length(), n = s2.length();
        double[][] dp = new double[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                double cost = s1.charAt(i - 1) == s2.charAt(j - 1)
                        ? 0.0 : substitution.cost(s1.charAt(i - 1), s2.charAt(j - 1));
                dp[i][j] = Math.min(dp[i - 1][j - 1] + cost,
                            Math.min(dp[i - 1][j] + 1.0, dp[i][j - 1] + 1.0));
            }
        }
        return dp[m][n];
    }
}
