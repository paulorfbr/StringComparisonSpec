package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class JaroWinklerTest {

    private final JaroWinkler ours = new JaroWinkler();
    private final info.debatty.java.stringsimilarity.JaroWinkler ref =
            new info.debatty.java.stringsimilarity.JaroWinkler();

    // REQ-006.2 — similarity in [0, 1]
    @Property
    void similarityInRange(@ForAll @StringLength(max = 20) String s1,
                           @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2)).isBetween(0.0, 1.0);
    }

    // REQ-006.3 — distance = 1 - similarity
    @Property
    void distanceIsOneMinusSimilarity(@ForAll @StringLength(max = 20) String s1,
                                      @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(1.0 - ours.similarity(s1, s2), within(1e-10));
    }

    // oracle — 1e-6 tolerance: JaroWinkler intermediate floats differ by ~1.8e-8
    @Property
    void matchesReferenceSimilarity(@ForAll @StringLength(max = 20) String s1,
                                    @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2))
                .isCloseTo(ref.similarity(s1, s2), within(1e-6));
    }

    @Property
    void identicalStringsHaveSimilarityOne(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.similarity(s, s)).isCloseTo(1.0, within(1e-10));
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.similarity(null, "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void bothEmptySimilarityIsOne() {
        assertThat(ours.similarity("", "")).isCloseTo(1.0, within(1e-10));
    }
}
