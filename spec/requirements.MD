# Requirements — java-string-similarity Library

Source: https://github.com/tdebatty/java-string-similarity  
Format: EARS (Easy Approach to Requirements Syntax)

---

## REQ-001: Levenshtein Distance

**REQ-001.1** The `Levenshtein` class shall compute the minimum number of single-character edits (insertions, deletions, and substitutions) required to transform one string into another.

**REQ-001.2** WHEN `distance(String s1, String s2)` is called, the `Levenshtein` class shall return a non-negative integer representing the edit distance between `s1` and `s2`.

**REQ-001.3** The `Levenshtein` class shall satisfy the triangle inequality, making it a true metric distance.

**REQ-001.4** The `Levenshtein` class shall implement the algorithm using dynamic programming with O(m×n) time and space complexity, where m and n are the lengths of the input strings.

---

## REQ-002: Normalized Levenshtein

**REQ-002.1** The `NormalizedLevenshtein` class shall compute a normalized distance between two strings by dividing the Levenshtein distance by the length of the longest string.

**REQ-002.2** WHEN `distance(String s1, String s2)` is called, the `NormalizedLevenshtein` class shall return a double value in the range [0.0, 1.0].

**REQ-002.3** WHEN `similarity(String s1, String s2)` is called, the `NormalizedLevenshtein` class shall return a double value equal to `1 - distance(s1, s2)`, in the range [0.0, 1.0].

**REQ-002.4** IF two strings are identical, THEN `similarity(s1, s2)` shall return `1.0` and `distance(s1, s2)` shall return `0.0`.

---

## REQ-003: Weighted Levenshtein

**REQ-003.1** The `WeightedLevenshtein` class shall compute a weighted edit distance between two strings, where substitution costs between characters can be customized.

**REQ-003.2** WHEN constructed, the `WeightedLevenshtein` class shall accept a `CharacterSubstitutionInterface` implementation that defines the cost of substituting one character for another.

**REQ-003.3** WHEN `distance(String s1, String s2)` is called, the `WeightedLevenshtein` class shall use the provided substitution costs when computing character replacements.

**REQ-003.4** The `WeightedLevenshtein` class shall maintain O(m×n) time complexity regardless of the substitution weights provided.

---

## REQ-004: Damerau-Levenshtein Distance

**REQ-004.1** The `Damerau` class shall compute the edit distance between two strings allowing insertions, deletions, substitutions, and transpositions of adjacent characters.

**REQ-004.2** WHEN `distance(String s1, String s2)` is called, the `Damerau` class shall return a non-negative integer representing the true Damerau-Levenshtein distance.

**REQ-004.3** The `Damerau` class shall satisfy the triangle inequality, making it a true metric distance.

**REQ-004.4** The `Damerau` class shall differ from Optimal String Alignment in that it permits a substring to be edited more than once.

---

## REQ-005: Optimal String Alignment (OSA)

**REQ-005.1** The `OptimalStringAlignment` class shall compute a restricted edit distance allowing insertions, deletions, substitutions, and transpositions of adjacent characters, where no substring may be edited more than once.

**REQ-005.2** WHEN `distance(String s1, String s2)` is called, the `OptimalStringAlignment` class shall return a non-negative integer representing the OSA distance.

**REQ-005.3** The `OptimalStringAlignment` class shall NOT guarantee the triangle inequality and therefore shall NOT be considered a true metric.

---

## REQ-006: Jaro-Winkler

**REQ-006.1** The `JaroWinkler` class shall compute a similarity score between two strings that penalizes distant transpositions more heavily than nearby ones.

**REQ-006.2** WHEN `similarity(String s1, String s2)` is called, the `JaroWinkler` class shall return a double value in the range [0.0, 1.0].

**REQ-006.3** WHEN `distance(String s1, String s2)` is called, the `JaroWinkler` class shall return a double value equal to `1 - similarity(s1, s2)`.

**REQ-006.4** The `JaroWinkler` class shall be optimized for short strings such as person names.

**REQ-006.5** The `JaroWinkler` class shall implement the algorithm with O(m×n) time complexity.

---

## REQ-007: Longest Common Subsequence (LCS)

**REQ-007.1** The `LongestCommonSubsequence` class shall compute the distance between two strings based on their longest common subsequence.

**REQ-007.2** WHEN `distance(String s1, String s2)` is called, the `LongestCommonSubsequence` class shall return `|s1| + |s2| - 2 × |LCS(s1, s2)|`, where `|LCS|` is the length of the longest common subsequence.

**REQ-007.3** The `LongestCommonSubsequence` class shall use O(m×n) time and space complexity.

**REQ-007.4** The `LongestCommonSubsequence` class shall NOT be considered a true metric distance.

---

## REQ-008: Metric LCS

**REQ-008.1** The `MetricLCS` class shall compute a normalized LCS-based distance that satisfies all metric properties.

**REQ-008.2** WHEN `distance(String s1, String s2)` is called, the `MetricLCS` class shall return `1 - |LCS(s1, s2)| / max(|s1|, |s2|)`, as a double in the range [0.0, 1.0].

**REQ-008.3** The `MetricLCS` class shall satisfy the triangle inequality, making it a true metric distance.

---

## REQ-009: N-Gram Distance

**REQ-009.1** The `NGram` class shall compute a normalized distance between two strings based on their n-gram overlap.

**REQ-009.2** WHEN constructed with an integer `k`, the `NGram` class shall use k-character sequences (k-grams) when computing the distance.

**REQ-009.3** WHEN `distance(String s1, String s2)` is called, the `NGram` class shall apply affixing with the newline character (`\n`) before computing n-gram overlap.

**REQ-009.4** WHEN `distance(String s1, String s2)` is called, the `NGram` class shall return a double value in the range [0.0, 1.0].

**REQ-009.5** The `NGram` class shall NOT be considered a true metric distance.

---

## REQ-010: Q-Gram Distance

**REQ-010.1** The `QGram` class shall compute a distance between two strings based on the L1 norm of their q-gram profile differences.

**REQ-010.2** WHEN constructed with an integer `k`, the `QGram` class shall use k-character sequences when building profiles.

**REQ-010.3** WHEN `distance(String s1, String s2)` is called, the `QGram` class shall return `SUM(|profile1_i - profile2_i|)` over all q-grams.

**REQ-010.4** The `QGram` distance shall serve as a lower bound on the Levenshtein distance between the two strings.

**REQ-010.5** The `QGram` class shall implement the algorithm with O(m+n) time complexity.

---

## REQ-011: Cosine Similarity

**REQ-011.1** The `Cosine` class shall compute the cosine similarity between the n-gram vector profiles of two strings.

**REQ-011.2** WHEN constructed with an integer `k`, the `Cosine` class shall use k-character sequences when building profiles.

**REQ-011.3** WHEN `getProfile(String s)` is called, the `Cosine` class shall return a `Map<String, Integer>` representing the k-gram frequency profile of the string.

**REQ-011.4** WHEN `similarity(Map profile1, Map profile2)` is called, the `Cosine` class shall return `(V1 · V2) / (|V1| × |V2|)` as a double in the range [0.0, 1.0].

**REQ-011.5** WHEN `distance(String s1, String s2)` is called, the `Cosine` class shall return `1 - similarity(s1, s2)`.

**REQ-011.6** The `Cosine` class shall support pre-computed profiles to enable efficient repeated comparisons against the same string.

---

## REQ-012: Jaccard Index

**REQ-012.1** The `Jaccard` class shall compute similarity between two strings by treating them as sets of n-grams and computing set intersection over set union.

**REQ-012.2** WHEN constructed with an integer `k`, the `Jaccard` class shall use k-character sequences as the set elements.

**REQ-012.3** WHEN `similarity(String s1, String s2)` is called, the `Jaccard` class shall return `|V1 ∩ V2| / |V1 ∪ V2|` as a double in the range [0.0, 1.0].

**REQ-012.4** WHEN `distance(String s1, String s2)` is called, the `Jaccard` class shall return `1 - similarity(s1, s2)`.

**REQ-012.5** The `Jaccard` class shall treat n-gram profiles as sets (ignoring duplicate counts) when computing intersection and union.

**REQ-012.6** The `Jaccard` class shall satisfy the triangle inequality, making it a true metric distance.

**REQ-012.7** The `Jaccard` class shall implement the algorithm with O(m+n) time complexity.

---

## REQ-013: Sorensen-Dice Coefficient

**REQ-013.1** The `SorensenDice` class shall compute similarity between two strings based on the Sorensen-Dice coefficient of their n-gram sets.

**REQ-013.2** WHEN constructed with an integer `k`, the `SorensenDice` class shall use k-character sequences as set elements.

**REQ-013.3** WHEN `similarity(String s1, String s2)` is called, the `SorensenDice` class shall return `2 × |V1 ∩ V2| / (|V1| + |V2|)` as a double in the range [0.0, 1.0].

**REQ-013.4** WHEN `distance(String s1, String s2)` is called, the `SorensenDice` class shall return `1 - similarity(s1, s2)`.

---

## REQ-014: Ratcliff-Obershelp (Gestalt Pattern Matching)

**REQ-014.1** The `RatcliffObershelp` class shall compute the similarity between two strings using the Ratcliff-Obershelp pattern recognition algorithm.

**REQ-014.2** WHEN `similarity(String s1, String s2)` is called, the `RatcliffObershelp` class shall return a double value in the range [0.0, 1.0].

**REQ-014.3** WHEN `distance(String s1, String s2)` is called, the `RatcliffObershelp` class shall return `1 - similarity(s1, s2)`.

**REQ-014.4** The `RatcliffObershelp` class shall NOT be considered a true metric distance.

---

## REQ-015: SIFT4 (Experimental)

**REQ-015.1** The `SIFT4` class shall compute an approximate string distance designed to align with human perception of string similarity.

**REQ-015.2** WHEN `setMaxOffset(int maxOffset)` is called, the `SIFT4` class shall use the given maximum offset when searching for common characters.

**REQ-015.3** WHEN `distance(String s1, String s2)` is called, the `SIFT4` class shall return a non-negative numeric distance value inspired by Jaro-Winkler and LCS algorithms.

**REQ-015.4** The `SIFT4` class shall be considered experimental and its behavior may differ from formally defined string metrics.

---

## Cross-Cutting Requirements

**REQ-016.1** WHEN either input string is `null`, the library shall throw an `IllegalArgumentException`.

**REQ-016.2** WHEN both input strings are empty, all distance methods shall return `0` and all similarity methods shall return `1.0`.

**REQ-016.3** WHEN one input string is empty and the other is not, distance methods shall return a value reflecting the full length of the non-empty string, and similarity methods shall return `0.0`.

**REQ-016.4** All normalized distance and similarity values shall be bounded within the range [0.0, 1.0].
