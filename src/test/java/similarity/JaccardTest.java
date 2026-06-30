package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class JaccardTest {

    private final Jaccard ours = new Jaccard(2);
    private final info.debatty.java.stringsimilarity.Jaccard ref =
            new info.debatty.java.stringsimilarity.Jaccard(2);

    // REQ-012.3 — similarity in [0, 1]
    @Property
    void similarityInRange(@ForAll @StringLength(max = 20) String s1,
                           @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2)).isBetween(0.0, 1.0);
    }

    // REQ-012.4 — distance = 1 - similarity
    @Property
    void distanceIsOneMinusSimilarity(@ForAll @StringLength(max = 20) String s1,
                                      @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(1.0 - ours.similarity(s1, s2), within(1e-10));
    }

    // REQ-012.6 — triangle inequality (true metric)
    @Property
    void triangleInequalityHolds(
            @ForAll @StringLength(max = 10) String a,
            @ForAll @StringLength(max = 10) String b,
            @ForAll @StringLength(max = 10) String c) {
        assertThat(ours.distance(a, c))
                .isLessThanOrEqualTo(ours.distance(a, b) + ours.distance(b, c) + 1e-10);
    }

    // oracle — require length≥k to ensure non-empty profiles
    @Property
    void matchesReferenceSimilarity(@ForAll @StringLength(min = 2, max = 20) String s1,
                                    @ForAll @StringLength(min = 2, max = 20) String s2) {
        assertThat(ours.similarity(s1, s2))
                .isCloseTo(ref.similarity(s1, s2), within(1e-10));
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.similarity(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void identityIsOne() {
        assertThat(ours.similarity("hello", "hello")).isCloseTo(1.0, within(1e-10));
    }
}
