package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class OptimalStringAlignmentTest {

    private final OptimalStringAlignment ours = new OptimalStringAlignment();
    private final info.debatty.java.stringsimilarity.OptimalStringAlignment ref =
            new info.debatty.java.stringsimilarity.OptimalStringAlignment();

    // REQ-005.2 — matches reference oracle
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isEqualTo(ref.distance(s1, s2));
    }

    // REQ-005.2 — identity
    @Property
    void identityIsZero(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.distance(s, s)).isZero();
    }

    // REQ-005.1 — adjacent transposition costs 1
    @Test
    void adjacentTranspositionCostsOne() {
        assertThat(ours.distance("ab", "ba")).isEqualTo(1.0);
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
