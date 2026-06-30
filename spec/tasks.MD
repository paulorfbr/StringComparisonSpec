# Implementation Plan — StringComparisonSpec

Goal: implement each string similarity/distance function defined in `requirements.MD`  
and verify results match the reference library (see `test.MD`).

---

## Phase 1 — Project Setup

- [ ] **TASK-001** Convert project to Maven (add `pom.xml` to project root)
  - Set Java version to 11+
  - Add reference library as test-scope dependency:
    ```xml
    <dependency>
      <groupId>info.debatty</groupId>
      <artifactId>java-string-similarity</artifactId>
      <version>2.0.0</version>
      <scope>test</scope>
    </dependency>
    ```
  - Add JUnit 5 (`junit-jupiter`) for tests
  - Add jqwik (`net.jqwik:jqwik`) for property-based testing
  - Configure `src/main/java` and `src/test/java` source roots

- [ ] **TASK-002** Remove plain module source root (`src`) and replace with standard Maven layout
  - `src/main/java/`
  - `src/test/java/`

---

## Phase 2 — Core Interfaces

- [ ] **TASK-003** Create interface `StringDistance`
  - Method: `double distance(String s1, String s2)`

- [ ] **TASK-004** Create interface `StringSimilarity`
  - Method: `double similarity(String s1, String s2)`

- [ ] **TASK-005** Create interface `NormalizedStringDistance` extends `StringDistance`
  - Guarantees return value in [0.0, 1.0]

- [ ] **TASK-006** Create interface `NormalizedStringSimilarity` extends `StringSimilarity`
  - Guarantees return value in [0.0, 1.0]

---

## Phase 3 — Algorithm Implementations

Each class goes in `src/main/java/similarity/`.

- [ ] **TASK-007** Implement `Levenshtein` (REQ-001)
  - `int distance(String s1, String s2)` via dynamic programming

- [ ] **TASK-008** Implement `NormalizedLevenshtein` (REQ-002)
  - `double distance(String s1, String s2)` = Levenshtein / max(|s1|, |s2|)
  - `double similarity(String s1, String s2)` = 1 - distance

- [ ] **TASK-009** Implement `WeightedLevenshtein` (REQ-003)
  - Create `CharacterSubstitutionInterface` with `double cost(char c1, char c2)`
  - `double distance(String s1, String s2)` using pluggable substitution cost

- [ ] **TASK-010** Implement `Damerau` (REQ-004)
  - `int distance(String s1, String s2)` — true Damerau-Levenshtein (allows re-editing)

- [ ] **TASK-011** Implement `OptimalStringAlignment` (REQ-005)
  - `int distance(String s1, String s2)` — restricted edit (no substring edited twice)

- [ ] **TASK-012** Implement `JaroWinkler` (REQ-006)
  - `double similarity(String s1, String s2)`
  - `double distance(String s1, String s2)` = 1 - similarity

- [ ] **TASK-013** Implement `LongestCommonSubsequence` (REQ-007)
  - `int distance(String s1, String s2)` = |s1| + |s2| - 2×|LCS|

- [ ] **TASK-014** Implement `MetricLCS` (REQ-008)
  - `double distance(String s1, String s2)` = 1 - |LCS| / max(|s1|, |s2|)

- [ ] **TASK-015** Implement `NGram` (REQ-009)
  - Constructor: `NGram(int k)`
  - `double distance(String s1, String s2)` with `\n` affixing

- [ ] **TASK-016** Implement `QGram` (REQ-010)
  - Constructor: `QGram(int k)`
  - `int distance(String s1, String s2)` = L1 norm of profile difference

- [ ] **TASK-017** Implement `Cosine` (REQ-011)
  - Constructor: `Cosine(int k)`
  - `Map<String, Integer> getProfile(String s)`
  - `double similarity(Map profile1, Map profile2)`
  - `double distance(String s1, String s2)` = 1 - similarity

- [ ] **TASK-018** Implement `Jaccard` (REQ-012)
  - Constructor: `Jaccard(int k)`
  - `double similarity(String s1, String s2)` = |V1∩V2| / |V1∪V2|
  - `double distance(String s1, String s2)` = 1 - similarity

- [ ] **TASK-019** Implement `SorensenDice` (REQ-013)
  - Constructor: `SorensenDice(int k)`
  - `double similarity(String s1, String s2)` = 2|V1∩V2| / (|V1|+|V2|)
  - `double distance(String s1, String s2)` = 1 - similarity

- [ ] **TASK-020** Implement `RatcliffObershelp` (REQ-014)
  - `double similarity(String s1, String s2)`
  - `double distance(String s1, String s2)` = 1 - similarity

- [ ] **TASK-021** Implement `SIFT4` (REQ-015)
  - `void setMaxOffset(int maxOffset)`
  - `double distance(String s1, String s2)`

---

## Phase 4 — Cross-Cutting Behaviour

- [ ] **TASK-022** Add input validation to all algorithm classes (REQ-016)
  - Throw `IllegalArgumentException` when either input is `null`
  - Return `0` / `0.0` for distance and `1.0` for similarity when both strings are empty
  - Return full-length distance / `0.0` similarity when one string is empty

---

## Phase 5 — Property-Based Tests

Each test class goes in `src/test/java/similarity/`.

### Testing strategy

Tests are written using **jqwik** (property-based) and use the reference library
(`info.debatty:java-string-similarity`, test scope) as the oracle.  
For each EARS requirement, one or more **PBC properties** are derived:

| EARS pattern                                  | PBC property shape                              |
|-----------------------------------------------|-------------------------------------------------|
| `WHEN … shall return value in [0,1]`          | `forAll s1,s2: 0.0 <= result <= 1.0`           |
| `WHEN identical strings … similarity = 1.0`   | `forAll s: similarity(s, s) == 1.0`             |
| `WHEN … distance = 1 - similarity`            | `forAll s1,s2: distance + similarity == 1.0`    |
| `… true metric (triangle inequality)`         | `forAll a,b,c: d(a,c) <= d(a,b) + d(b,c)`      |
| `… shall equal reference library`             | `forAll s1,s2: our.f(s1,s2) == ref.f(s1,s2)`   |
| `IF null input THEN throw`                    | `forAll s: assertThrows(IAE, () -> f(null, s))` |

---

- [ ] **TASK-023** Write `LevenshteinTest` (REQ-001)
  - Property: output equals `info.debatty.java.stringsimilarity.Levenshtein#distance`
  - Property: `distance(s, s) == 0` for all `s`
  - Property: triangle inequality holds for all triples

- [ ] **TASK-024** Write `NormalizedLevenshteinTest` (REQ-002)
  - Property: `distance` in [0.0, 1.0] for all inputs
  - Property: `distance + similarity == 1.0` for all inputs
  - Property: output equals reference `NormalizedLevenshtein`

- [ ] **TASK-025** Write `WeightedLevenshteinTest` (REQ-003)
  - Property: with uniform weights (cost=1), output equals plain Levenshtein
  - Property: output equals reference `WeightedLevenshtein` for same weight function

- [ ] **TASK-026** Write `DamerauTest` (REQ-004)
  - Property: output equals reference `Damerau#distance`
  - Property: triangle inequality holds for all triples
  - Property: transposition of adjacent chars costs 1

- [ ] **TASK-027** Write `OptimalStringAlignmentTest` (REQ-005)
  - Property: output equals reference `OptimalStringAlignment#distance`
  - Property: `distance(s, s) == 0` for all `s`

- [ ] **TASK-028** Write `JaroWinklerTest` (REQ-006)
  - Property: `similarity` in [0.0, 1.0] for all inputs
  - Property: `distance + similarity == 1.0` for all inputs
  - Property: output equals reference `JaroWinkler`

- [ ] **TASK-029** Write `LongestCommonSubsequenceTest` (REQ-007)
  - Property: `distance(s1, s2) == |s1| + |s2| - 2×|LCS|`
  - Property: output equals reference `LongestCommonSubsequence#distance`

- [ ] **TASK-030** Write `MetricLCSTest` (REQ-008)
  - Property: `distance` in [0.0, 1.0] for all inputs
  - Property: triangle inequality holds for all triples
  - Property: output equals reference `MetricLCS#distance`

- [ ] **TASK-031** Write `NGramTest` (REQ-009)
  - Property: `distance` in [0.0, 1.0] for all inputs
  - Property: output equals reference `NGram#distance` for same `k`

- [ ] **TASK-032** Write `QGramTest` (REQ-010)
  - Property: `distance(s1,s2) >= 0` for all inputs
  - Property: `distance(s1,s2) <= Levenshtein.distance(s1,s2)` (lower-bound property)
  - Property: output equals reference `QGram#distance` for same `k`

- [ ] **TASK-033** Write `CosineTest` (REQ-011)
  - Property: `similarity` in [0.0, 1.0] for all inputs
  - Property: `similarity(getProfile(s), getProfile(s)) == 1.0`
  - Property: output equals reference `Cosine`

- [ ] **TASK-034** Write `JaccardTest` (REQ-012)
  - Property: `similarity` in [0.0, 1.0] for all inputs
  - Property: `distance + similarity == 1.0` for all inputs
  - Property: triangle inequality holds for all triples
  - Property: output equals reference `Jaccard`

- [ ] **TASK-035** Write `SorensenDiceTest` (REQ-013)
  - Property: `similarity` in [0.0, 1.0] for all inputs
  - Property: `distance + similarity == 1.0` for all inputs
  - Property: output equals reference `SorensenDice`

- [ ] **TASK-036** Write `RatcliffObershelpTest` (REQ-014)
  - Property: `similarity` in [0.0, 1.0] for all inputs
  - Property: `distance + similarity == 1.0` for all inputs
  - Property: output equals reference `RatcliffObershelp`

- [ ] **TASK-037** Write `SIFT4Test` (REQ-015)
  - Property: `distance(s, s) == 0` for all `s`
  - Property: output equals reference `SIFT4#distance` for same `maxOffset`

- [ ] **TASK-038** Write `InputValidationTest` (REQ-016)
  - Property: `∀ s, f(null, s)` throws `IllegalArgumentException` for every class
  - Property: `∀ s, f(s, null)` throws `IllegalArgumentException` for every class
  - Property: `distance("", "") == 0` and `similarity("", "") == 1.0` for every class
  - Property: `distance("", s) > 0` and `similarity("", s) == 0.0` for every non-empty `s`

---

## Dependency Order

```
TASK-001 → TASK-002
TASK-002 → TASK-003..006
TASK-003..006 → TASK-007..021
TASK-007..021 → TASK-022
TASK-022 → TASK-023..038
```

---

## Definition of Done

- All tasks marked complete
- Each algorithm produces output equal to the reference library for the same inputs
- All tests green (`mvn test`)
- No `null`-input crash in any class
