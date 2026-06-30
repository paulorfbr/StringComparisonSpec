package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class QGramTest {

    private final QGram ours = new QGram(2);
    private final info.debatty.java.stringsimilarity.QGram ref =
            new info.debatty.java.stringsimilarity.QGram(2);
    private final Levenshtein lev = new Levenshtein();

    // REQ-010.3 — distance >= 0
    @Property
    void distanceIsNonNegative(@ForAll @StringLength(max = 20) String s1,
                                @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isGreaterThanOrEqualTo(0.0);
    }

    // REQ-010.3 — distance is non-decreasing with edit distance (bounded above)
    // Note: q-gram distance is NOT a lower bound on Levenshtein; each edit affects ≤2*k q-grams
    @Property
    void distanceBoundedByEditDistance(
            @ForAll @StringLength(max = 15) String s1,
            @ForAll @StringLength(max = 15) String s2) {
        assertThat(ours.distance(s1, s2))
                .isLessThanOrEqualTo(2.0 * 2 * lev.distance(s1, s2) + 1e-10);
    }

    // oracle
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(ref.distance(s1, s2), within(1e-10));
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void identityIsZero() {
        assertThat(ours.distance("hello", "hello")).isCloseTo(0.0, within(1e-10));
    }
}
