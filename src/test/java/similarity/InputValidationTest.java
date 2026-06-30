package similarity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class InputValidationTest {

    // REQ-016.1 — null inputs throw IllegalArgumentException across all distance classes
    @Test
    void allDistanceClassesThrowOnNull() {
        List<StringDistance> distances = List.of(
                new Levenshtein(),
                new NormalizedLevenshtein(),
                new WeightedLevenshtein((c1, c2) -> 1.0),
                new Damerau(),
                new OptimalStringAlignment(),
                new LongestCommonSubsequence(),
                new MetricLCS(),
                new NGram(2),
                new QGram(2),
                new Cosine(2),
                new Jaccard(2),
                new SorensenDice(2),
                new SIFT4()
        );
        for (StringDistance d : distances) {
            assertThatThrownBy(() -> d.distance(null, "test"))
                    .as("null first arg on %s", d.getClass().getSimpleName())
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> d.distance("test", null))
                    .as("null second arg on %s", d.getClass().getSimpleName())
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void allSimilarityClassesThrowOnNull() {
        List<StringSimilarity> sims = List.of(
                new NormalizedLevenshtein(),
                new JaroWinkler(),
                new Cosine(2),
                new Jaccard(2),
                new SorensenDice(2),
                new RatcliffObershelp()
        );
        for (StringSimilarity s : sims) {
            assertThatThrownBy(() -> s.similarity(null, "test"))
                    .as("null first arg on %s", s.getClass().getSimpleName())
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> s.similarity("test", null))
                    .as("null second arg on %s", s.getClass().getSimpleName())
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    // REQ-016.2 — both empty strings
    @Test
    void allDistanceClassesBothEmptyIsZero() {
        List<StringDistance> distances = List.of(
                new Levenshtein(),
                new NormalizedLevenshtein(),
                new WeightedLevenshtein((c1, c2) -> 1.0),
                new Damerau(),
                new OptimalStringAlignment(),
                new LongestCommonSubsequence(),
                new MetricLCS(),
                new NGram(2),
                new QGram(2),
                new Cosine(2),
                new Jaccard(2),
                new SorensenDice(2),
                new SIFT4()
        );
        for (StringDistance d : distances) {
            assertThat(d.distance("", ""))
                    .as("both empty on %s", d.getClass().getSimpleName())
                    .isCloseTo(0.0, within(1e-10));
        }
    }

    // REQ-016.2 — both empty → similarity = 1.0
    @Test
    void normalizedSimilarityBothEmptyIsOne() {
        List<NormalizedStringSimilarity> sims = List.of(
                new NormalizedLevenshtein(),
                new JaroWinkler(),
                new Jaccard(2),
                new SorensenDice(2)
        );
        for (NormalizedStringSimilarity s : sims) {
            assertThat(s.similarity("", ""))
                    .as("both empty similarity on %s", s.getClass().getSimpleName())
                    .isCloseTo(1.0, within(1e-10));
        }
    }

    // REQ-016.3 — one empty → normalized similarity = 0.0
    @Property
    void normalizedSimilarityOneEmptyIsZero(@ForAll @StringLength(min = 1, max = 20) String s) {
        List<NormalizedStringSimilarity> sims = List.of(
                new NormalizedLevenshtein(),
                new Jaccard(2),
                new SorensenDice(2)
        );
        for (NormalizedStringSimilarity sim : sims) {
            assertThat(sim.similarity("", s))
                    .as("empty vs non-empty on %s", sim.getClass().getSimpleName())
                    .isCloseTo(0.0, within(1e-10));
        }
    }
}
