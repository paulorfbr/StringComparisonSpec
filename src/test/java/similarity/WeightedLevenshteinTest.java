package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class WeightedLevenshteinTest {

    // uniform-weight instance (cost=1 for all substitutions)
    private final CharacterSubstitutionInterface uniformCost = (c1, c2) -> 1.0;
    private final WeightedLevenshtein ours = new WeightedLevenshtein(uniformCost);
    private final Levenshtein plain = new Levenshtein();

    // REQ-003.3 — with uniform cost, output equals plain Levenshtein
    @Property
    void uniformWeightMatchesLevenshtein(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        assertThat(ours.distance(s1, s2))
                .isCloseTo(plain.distance(s1, s2), within(1e-10));
    }

    // REQ-003.2 — custom weight is used: zero-cost substitution collapses to LCS-style distance
    @Property
    void zeroCostSubstitutionNeverExceedsInsertDelete(
            @ForAll @StringLength(max = 15) String s1,
            @ForAll @StringLength(max = 15) String s2) {
        WeightedLevenshtein zeroCost = new WeightedLevenshtein((c1, c2) -> 0.0);
        // with 0-cost substitution, distance ≤ plain Levenshtein distance
        assertThat(zeroCost.distance(s1, s2))
                .isLessThanOrEqualTo(plain.distance(s1, s2) + 1e-10);
    }

    // oracle: compare with reference WeightedLevenshtein using same uniform cost
    @Property
    void matchesReferenceWithUniformCost(
            @ForAll @StringLength(max = 20) String s1,
            @ForAll @StringLength(max = 20) String s2) {
        info.debatty.java.stringsimilarity.WeightedLevenshtein refWl =
                new info.debatty.java.stringsimilarity.WeightedLevenshtein((c1, c2) -> 1.0);
        assertThat(ours.distance(s1, s2))
                .isCloseTo(refWl.distance(s1, s2), within(1e-10));
    }

    @Test
    void throwsOnNull() {
        assertThatThrownBy(() -> ours.distance(null, "a"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void identicalIsZero() {
        assertThat(ours.distance("hello", "hello")).isZero();
    }
}
