package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class CosineTest {

    private final Cosine ours = new Cosine(2);
    private final info.debatty.java.stringsimilarity.Cosine ref =
            new info.debatty.java.stringsimilarity.Cosine(2);

    // REQ-011.4 — similarity in [0, 1]
    @Property
    void similarityInRange(@ForAll @StringLength(max = 20) String s1,
                           @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.similarity(s1, s2)).isBetween(0.0, 1.0);
    }

    // REQ-011.5 — distance = 1 - similarity
    @Property
    void distanceIsOneMinusSimilarity(@ForAll @StringLength(max = 20) String s1,
                                      @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(1.0 - ours.similarity(s1, s2), within(1e-10));
    }

    // REQ-011.3 — getProfile returns same-string similarity = 1 (skip whitespace-only; profile strips whitespace)
    @Property
    void profileOfSameStringGivesSimilarityOne(@ForAll @StringLength(min = 2, max = 20) String s) {
        var p = ours.getProfile(s);
        net.jqwik.api.Assume.that(!p.isEmpty());
        assertThat(ours.similarity(p, p)).isCloseTo(1.0, within(1e-10));
    }

    // oracle — reference strips whitespace before k-grams; skip when that produces NaN (empty profile pair)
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
        assertThatThrownBy(() -> ours.similarity((String) null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void identityIsOne() {
        assertThat(ours.similarity("hello", "hello")).isCloseTo(1.0, within(1e-10));
    }
}
