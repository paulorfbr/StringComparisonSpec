package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class NGramTest {

    private final NGram ours = new NGram(2);
    private final info.debatty.java.stringsimilarity.NGram ref =
            new info.debatty.java.stringsimilarity.NGram(2);

    // REQ-009.4 — distance in [0, 1]
    @Property
    void distanceInRange(@ForAll @StringLength(max = 20) String s1,
                         @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isBetween(0.0, 1.0);
    }

    // oracle — restrict to printable ASCII (≥n chars) to avoid sentinel '\n' collision
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(min = 2, max = 20) @net.jqwik.api.constraints.CharRange(from = ' ', to = '~') String s1,
            @ForAll @StringLength(min = 2, max = 20) @net.jqwik.api.constraints.CharRange(from = ' ', to = '~') String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(ref.distance(s1, s2), within(1e-10));
    }

    // REQ-009.2 — different k produces different granularity
    @Test
    void differentKValues() {
        NGram n3 = new NGram(3);
        info.debatty.java.stringsimilarity.NGram ref3 =
                new info.debatty.java.stringsimilarity.NGram(3);
        assertThat(n3.distance("night", "nacht"))
                .isCloseTo(ref3.distance("night", "nacht"), within(1e-10));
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
