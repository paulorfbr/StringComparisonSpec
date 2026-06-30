package similarity;

import java.util.ArrayList;
import java.util.List;

public class SIFT4 implements StringDistance {

    private int maxOffset = 10;

    public void setMaxOffset(int maxOffset) {
        this.maxOffset = maxOffset;
    }

    @Override
    public double distance(String s1, String s2) {
        if (s1 == null || s2 == null) throw new IllegalArgumentException("Strings must not be null");
        int l1 = s1.length(), l2 = s2.length();
        if (l1 == 0) return l2;
        if (l2 == 0) return l1;

        int c1 = 0, c2 = 0, lcss = 0, localCs = 0, trans = 0;
        List<int[]> offsetArr = new ArrayList<>();

        while (c1 < l1 && c2 < l2) {
            if (s1.charAt(c1) == s2.charAt(c2)) {
                localCs++;
                boolean isTrans = false;
                int i = 0;
                while (i < offsetArr.size()) {
                    int[] ofs = offsetArr.get(i);
                    if (c1 <= ofs[0] || c2 <= ofs[1]) {
                        isTrans = Math.abs(c2 - c1) >= Math.abs(ofs[1] - ofs[0]);
                        if (isTrans) {
                            trans++;
                        } else if (ofs[2] == 0) {
                            ofs[2] = 1;
                            trans++;
                        }
                        break;
                    } else {
                        if (c1 > ofs[1] && c2 > ofs[0]) {
                            offsetArr.remove(i);
                        } else {
                            i++;
                        }
                    }
                }
                offsetArr.add(new int[]{c1, c2, isTrans ? 1 : 0});
            } else {
                lcss += localCs;
                localCs = 0;
                if (c1 != c2) c1 = c2 = Math.min(c1, c2);
                for (int i = 0; i < maxOffset; i++) {
                    if (c1 + i >= l1 && c2 + i >= l2) break;
                    if (c1 + i < l1 && s1.charAt(c1 + i) == s2.charAt(c2)) {
                        c1 += i - 1;
                        c2--;
                        break;
                    }
                    if (c2 + i < l2 && s1.charAt(c1) == s2.charAt(c2 + i)) {
                        c1--;
                        c2 += i - 1;
                        break;
                    }
                }
            }
            c1++;
            c2++;
            // Sift strategy: when one pointer overshoots, reset both to the lower position
            if (c1 >= l1 || c2 >= l2) {
                lcss += localCs;
                localCs = 0;
                c1 = c2 = Math.min(c1, c2);
            }
        }
        lcss += localCs;
        return Math.round((float) (Math.max(l1, l2) - lcss + trans));
    }
}
