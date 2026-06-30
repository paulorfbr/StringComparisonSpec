package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class DamerauTest {

    private final Damerau ours = new Damerau();
    private final info.debatty.java.stringsimilarity.Damerau ref =
            new info.debatty.java.stringsimilarity.Damerau();

    // REQ-004.2 — matches reference oracle
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 15) String s1,
            @ForAll @StringLength(max = 15) String s2) {
        assertThat(ours.distance(s1, s2)).isEqualTo(ref.distance(s1, s2));
    }

    // REQ-004.3 — triangle inequality (true metric)
    @Property
    void triangleInequalityHolds(
            @ForAll @StringLength(max = 8) String a,
            @ForAll @StringLength(max = 8) String b,
            @ForAll @StringLength(max = 8) String c) {
        assertThat(ours.distance(a, c))
                .isLessThanOrEqualTo(ours.distance(a, b) + ours.distance(b, c));
    }

    // REQ-004.4 — transposition of adjacent chars costs 1
    @Test
    void adjacentTranspositionCostsOne() {
        assertThat(ours.distance("ab", "ba")).isEqualTo(1.0);
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void identicalIsZero() {
        assertThat(ours.distance("kitten", "kitten")).isZero();
    }
}
