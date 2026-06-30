package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MetricLCSTest {

    private final MetricLCS ours = new MetricLCS();
    private final info.debatty.java.stringsimilarity.MetricLCS ref =
            new info.debatty.java.stringsimilarity.MetricLCS();

    // REQ-008.2 — distance in [0, 1]
    @Property
    void distanceInRange(@ForAll @StringLength(max = 20) String s1,
                         @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2)).isBetween(0.0, 1.0);
    }

    // REQ-008.3 — triangle inequality (true metric)
    @Property
    void triangleInequalityHolds(
            @ForAll @StringLength(max = 10) String a,
            @ForAll @StringLength(max = 10) String b,
            @ForAll @StringLength(max = 10) String c) {
        assertThat(ours.distance(a, c))
                .isLessThanOrEqualTo(ours.distance(a, b) + ours.distance(b, c) + 1e-10);
    }

    // oracle
    @Property
    void matchesReferenceLibrary(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(ref.distance(s1, s2), within(1e-10));
    }

    @Property
    void identityIsZero(@ForAll @StringLength(max = 20) String s) {
        assertThat(ours.distance(s, s)).isCloseTo(0.0, within(1e-10));
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
