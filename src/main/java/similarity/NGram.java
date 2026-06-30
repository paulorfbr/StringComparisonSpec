package similarity;

public class NGram implements NormalizedStringDistance {

    private final int n;

    public NGram(int n) {
        this.n = n;
    }

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        if (s1.equals(s2)) return 0.0;
        int l1 = s1.length(), l2 = s2.length();
        if (l1 == 0 || l2 == 0) return 1.0;

        // Short string path (reference behaviour: position-wise char match / max length)
        if (l1 < n || l2 < n) {
            int count = 0;
            int minLen = Math.min(l1, l2);
            for (int i = 0; i < minLen; i++) {
                if (s1.charAt(i) == s2.charAt(i)) count++;
            }
            return (float) count / (float) Math.max(l1, l2);
        }

        // Build t1: prefix-pad s1 with (n-1) sentinel chars (front only, no suffix)
        char[] t1 = new char[l1 + n - 1];
        for (int i = 0; i < n - 1; i++) t1[i] = '\n';
        for (int i = 0; i < l1; i++) t1[n - 1 + i] = s1.charAt(i);

        // DP with float arrays to match reference single-precision arithmetic
        float[] s = new float[l1 + 1];
        for (int i = 0; i <= l1; i++) s[i] = i;

        float[] p = new float[l1 + 1];
        char[] ng = new char[n];

        for (int j = 1; j <= l2; j++) {
            // Build j-th n-gram of s2, prefix-padded for first (n-1) positions
            if (j < n) {
                for (int k = 0; k < n - j; k++) ng[k] = '\n';
                for (int k = n - j; k < n; k++) ng[k] = s2.charAt(k - n + j);
            } else {
                for (int k = 0; k < n; k++) ng[k] = s2.charAt(j - n + k);
            }

            p[0] = j;
            for (int i = 1; i <= l1; i++) {
                int mismatches = 0, effectiveN = n;
                for (int k = 0; k < n; k++) {
                    char c1 = t1[i - 1 + k], c2 = ng[k];
                    if (c1 != c2) {
                        mismatches++;
                    } else if (c1 == '\n') {
                        effectiveN--;
                    }
                }
                float fd = effectiveN == 0 ? 0.0f : (float) mismatches / (float) effectiveN;
                p[i] = Math.min(p[i - 1] + 1.0f, Math.min(s[i] + fd, s[i - 1] + fd));
            }

            float[] tmp = s; s = p; p = tmp;
        }

        return (double) (s[l1] / (float) Math.max(l1, l2));
    }
}
