package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class LevenshteinTest {

    private final Levenshtein ours = new Levenshtein();
    private final info.debatty.java.stringsimilarity.Levenshtein ref =
            new info.debatty.java.stringsimilarity.Levenshtein();

    // REQ-001.2 — matches reference oracle
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isEqualTo(ref.distance(s1, s2));
    }

    // REQ-001.3 — identity: distance to self is zero
    @Property
    void identityIsZero(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.distance(s, s)).isZero();
    }

    // REQ-001.3 — triangle inequality (true metric)
    @Property
    void triangleInequalityHolds(
            @ForAll @StringLength(max = 10) String a,
            @ForAll @StringLength(max = 10) String b,
            @ForAll @StringLength(max = 10) String c) {
        assertThat(ours.distance(a, c))
                .isLessThanOrEqualTo(ours.distance(a, b) + ours.distance(b, c));
    }

    // REQ-016.1 — null inputs throw
    @Test
    void throwsOnNullFirst() {
        assertThatThrownBy(() -> ours.distance(null, "abc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void throwsOnNullSecond() {
        assertThatThrownBy(() -> ours.distance("abc", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // REQ-016.2 — both empty → distance 0
    @Test
    void bothEmptyIsZero() {
        assertThat(ours.distance("", "")).isZero();
    }

    // REQ-016.3 — one empty → distance = length of other
    @Property
    void oneEmptyEqualsLength(@ForAll @StringLength(min = 1, max = 20) String s) {
        assertThat(ours.distance("", s)).isEqualTo(s.length());
        assertThat(ours.distance(s, "")).isEqualTo(s.length());
    }
}
