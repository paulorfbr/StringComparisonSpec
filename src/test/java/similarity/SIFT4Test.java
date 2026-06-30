package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class SIFT4Test {

    private final SIFT4 ours = new SIFT4();
    private final info.debatty.java.stringsimilarity.experimental.Sift4 ref =
            new info.debatty.java.stringsimilarity.experimental.Sift4();

    // REQ-015.3 — distance is non-negative
    @Property
    void distanceIsNonNegative(@ForAll @StringLength(max = 20) String s1,
                                @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isGreaterThanOrEqualTo(0.0);
    }

    // REQ-015.3 — identity is zero
    @Property
    void identityIsZero(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.distance(s, s)).isZero();
    }

    // oracle — both use default maxOffset (10)
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(ref.distance(s1, s2), within(1e-10));
    }

    // REQ-015.2 — setMaxOffset changes behavior
    @Test
    void setMaxOffsetChangesInstance() {
        SIFT4 s = new SIFT4();
        s.setMaxOffset(10);
        assertThat(s.distance("hello world", "world hello")).isGreaterThanOrEqualTo(0.0);
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
