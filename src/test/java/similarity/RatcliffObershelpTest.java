package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class RatcliffObershelpTest {

    private final RatcliffObershelp ours = new RatcliffObershelp();
    private final info.debatty.java.stringsimilarity.RatcliffObershelp ref =
            new info.debatty.java.stringsimilarity.RatcliffObershelp();

    // REQ-014.2 — similarity in [0, 1]
    @Property
    void similarityInRange(@ForAll @StringLength(max = 20) String s1,
                           @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2)).isBetween(0.0, 1.0);
    }

    // REQ-014.3 — distance = 1 - similarity
    @Property
    void distanceIsOneMinusSimilarity(@ForAll @StringLength(max = 20) String s1,
                                      @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(1.0 - ours.similarity(s1, s2), within(1e-10));
    }

    // oracle
    @Property
    void matchesReferenceSimilarity(@ForAll @StringLength(max = 20) String s1,
                                    @ForAll @StringLength(max = 20) String s2) {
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
