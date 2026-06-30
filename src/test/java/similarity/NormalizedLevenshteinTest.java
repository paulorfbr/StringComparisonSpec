package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class NormalizedLevenshteinTest {

    private final NormalizedLevenshtein ours = new NormalizedLevenshtein();
    private final info.debatty.java.stringsimilarity.NormalizedLevenshtein ref =
            new info.debatty.java.stringsimilarity.NormalizedLevenshtein();

    // REQ-002.2 — distance in [0, 1]
    @Property
    void distanceInRange(@ForAll @StringLength(max = 20) String s1,
                         @ForAll @StringLength(max = 20) String s2) {
        double d = ours.distance(s1, s2);
        assertThat(d).isBetween(0.0, 1.0);
    }

    // REQ-002.3 — similarity = 1 - distance
    @Property
    void similarityIsOneMinusDistance(@ForAll @StringLength(max = 20) String s1,
                                      @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2))
                .isCloseTo(1.0 - ours.distance(s1, s2), within(1e-10));
    }

    // REQ-002.4 — identical strings
    @Property
    void identicalStringsHaveSimilarityOne(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.similarity(s, s)).isCloseTo(1.0, within(1e-10));
        assertThat(ours.distance(s, s)).isCloseTo(0.0, within(1e-10));
    }

    // oracle comparison
    @Property
    void matchesReferenceDistance(@ForAll @StringLength(max = 20) String s1,
                                  @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(ref.distance(s1, s2), within(1e-10));
    }

    @Property
    void matchesReferenceSimilarity(@ForAll @StringLength(max = 20) String s1,
                                    @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2))
                .isCloseTo(ref.similarity(s1, s2), within(1e-10));
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void bothEmptyDistanceIsZero() {
        assertThat(ours.distance("", "")).isZero();
        assertThat(ours.similarity("", "")).isCloseTo(1.0, within(1e-10));
    }
}
