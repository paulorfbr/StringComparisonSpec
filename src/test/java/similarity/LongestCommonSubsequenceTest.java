package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class LongestCommonSubsequenceTest {

    private final LongestCommonSubsequence ours = new LongestCommonSubsequence();
    private final info.debatty.java.stringsimilarity.LongestCommonSubsequence ref =
            new info.debatty.java.stringsimilarity.LongestCommonSubsequence();

    // REQ-007.2 — matches oracle
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isEqualTo(ref.distance(s1, s2));
    }

    // REQ-007.2 — distance = |s1| + |s2| - 2*|LCS|, so identical strings → 0
    @Property
    void identityIsZero(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.distance(s, s)).isZero();
    }

    // REQ-007.2 — explicit formula check
    @Test
    void formulaCheck() {
        // LCS("ABCDEF", "ACDF") = "ACDF" (length 4)
        // distance = 6 + 4 - 2*4 = 2
        assertThat(ours.distance("ABCDEF", "ACDF")).isEqualTo(2.0);
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void bothEmptyIsZero() {
        assertThat(ours.distance("", "")).isZero();
    }
}
