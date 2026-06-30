package similarity;

import java.util.HashMap;
import java.util.Map;

public class Damerau implements StringDistance {

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        int m = s1.length(), n = s2.length();
        int maxDist = m + n;
        Map<Character, Integer> da = new HashMap<>();

        // d[i+1][j+1] corresponds to d[i][j] with one-based indexing plus sentinel row/col
        int[][] d = new int[m + 2][n + 2];
        d[0][0] = maxDist;
        for (int i = 0; i <= m; i++) { d[i + 1][0] = maxDist; d[i + 1][1] = i; }
        for (int j = 0; j <= n; j++) { d[0][j + 1] = maxDist; d[1][j + 1] = j; }

        for (int i = 1; i <= m; i++) {
            int db = 0;
            for (int j = 1; j <= n; j++) {
                int k = da.getOrDefault(s2.charAt(j - 1), 0);
                int l = db;
                int cost;
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) { cost = 0; db = j; } else { cost = 1; }
                d[i + 1][j + 1] = Math.min(
                        d[i][j] + cost,
                        Math.min(d[i + 1][j] + 1,
                        Math.min(d[i][j + 1] + 1,
                                 d[k][l] + (i - k - 1) + 1 + (j - l - 1))));
            }
            da.put(s1.charAt(i - 1), i);
        }
        return d[m + 1][n + 1];
    }
}
