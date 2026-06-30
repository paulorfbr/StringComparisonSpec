package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class SorensenDiceTest {

    private final SorensenDice ours = new SorensenDice(2);
    private final info.debatty.java.stringsimilarity.SorensenDice ref =
            new info.debatty.java.stringsimilarity.SorensenDice(2);

    // REQ-013.3 — similarity in [0, 1]
    @Property
    void similarityInRange(@ForAll @StringLength(max = 20) String s1,
                           @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2)).isBetween(0.0, 1.0);
    }

    // REQ-013.4 — distance = 1 - similarity
    @Property
    void distanceIsOneMinusSimilarity(@ForAll @StringLength(max = 20) String s1,
                                      @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(1.0 - ours.similarity(s1, s2), within(1e-10));
    }

    // oracle — require length≥k; reference returns NaN for empty-profile pairs
    @Property
    void matchesReferenceSimilarity(@ForAll @StringLength(min = 2, max = 20) String s1,
                                    @ForAll @StringLength(min = 2, max = 20) String s2) {
        double expected = ref.similarity(s1, s2);
        net.jqwik.api.Assume.that(!Double.isNaN(expected));
        assertThat(ours.similarity(s1, s2))
                .isCloseTo(expected, within(1e-10));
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
