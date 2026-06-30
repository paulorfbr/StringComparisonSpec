# StringComparisonSpec

A Java 17 specification and clean-room implementation of 15 string similarity/distance algorithms, built with **Test-Driven Development** and **Property-Based Checking**.

## Overview

Each algorithm is:
- Specified with [EARS](https://alistairmavin.com/ears/) (Easy Approach to Requirements Syntax) requirements in [`spec/requirements.MD`](spec/requirements.MD)
- Implemented from scratch in `src/main/java/similarity/`
- Verified with [jqwik](https://jqwik.net/) property-based tests that use the reference library [`tdebatty/java-string-similarity`](https://github.com/tdebatty/java-string-similarity) as a test oracle

## Algorithms Implemented

| # | Algorithm | Interface(s) | Notes |
|---|-----------|-------------|-------|
| 1 | Levenshtein | `StringDistance` | Rolling two-row DP |
| 2 | Normalized Levenshtein | `NormalizedStringDistance`, `NormalizedStringSimilarity` | |
| 3 | Weighted Levenshtein | `StringDistance` | Custom substitution cost |
| 4 | Damerau-Levenshtein | `StringDistance` | True metric (OSA-free re-editing) |
| 5 | Optimal String Alignment | `StringDistance` | Restricted transpositions |
| 6 | Jaro-Winkler | `NormalizedStringSimilarity`, `NormalizedStringDistance` | Prefix bonus p=0.1 |
| 7 | Longest Common Subsequence | `StringDistance` | |
| 8 | Metric LCS | `NormalizedStringDistance` | |
| 9 | N-Gram | `NormalizedStringDistance` | Kondrak (2005) fractional DP |
| 10 | Q-Gram | `StringDistance` | L1-norm over character k-gram profiles |
| 11 | Cosine | `NormalizedStringSimilarity`, `NormalizedStringDistance` | k-gram tf-vectors |
| 12 | Jaccard | `NormalizedStringSimilarity`, `NormalizedStringDistance` | k-gram set similarity |
| 13 | Sørensen-Dice | `NormalizedStringSimilarity`, `NormalizedStringDistance` | k-gram multiset |
| 14 | Ratcliff/Obershelp | `NormalizedStringSimilarity`, `NormalizedStringDistance` | Recursive LCS |
| 15 | SIFT4 | `StringDistance` | Siderite's approximate distance |

## Test Strategy

Tests use two complementary techniques:

**Mathematical properties (PBC)**
- Identity: `d(s, s) = 0`, `sim(s, s) = 1.0`
- Range: normalized values ∈ [0, 1]
- Symmetry: `d(a, b) = d(b, a)`
- Triangle inequality: `d(a, c) ≤ d(a, b) + d(b, c)`
- Empty-string edge cases

**Oracle comparison**
Every algorithm's output is compared against the reference library using jqwik's `@Property` tests over randomly generated string pairs, verifying agreement within `1e-10`.

## Project Structure

```
src/
  main/java/similarity/      # implementations
  test/java/similarity/      # jqwik + JUnit 5 tests
spec/
  requirements.MD            # EARS requirements (REQ-001 … REQ-016)
  tasks.MD                   # implementation plan
pom.xml
```

## Building & Running Tests

Requires Java 17 and Maven 3.8+.

```bash
mvn test
```

On Windows with Java that cannot verify Maven Central's TLS certificate:

```powershell
$env:MAVEN_OPTS="-Djavax.net.ssl.trustStoreType=Windows-ROOT"
mvn test
```

## Dependencies (test scope only)

| Dependency | Version | Purpose |
|-----------|---------|---------|
| `info.debatty:java-string-similarity` | 2.0.0 | Test oracle |
| `org.junit.jupiter:junit-jupiter` | 5.10.1 | Test runner |
| `net.jqwik:jqwik` | 1.8.1 | Property-based tests |
| `org.assertj:assertj-core` | 3.25.1 | Fluent assertions |

The production `src/main` code has **zero runtime dependencies**.

## References

- [java-string-similarity](https://github.com/tdebatty/java-string-similarity) — reference implementation by Thibault Debatty
- [EARS syntax](https://alistairmavin.com/ears/) — Alistair Mavin
- [jqwik](https://jqwik.net/) — property-based testing for the JVM
- Kondrak, G. (2005). *N-gram similarity and distance* — N-Gram algorithm
- Siderite (2014). *Super Fast and Accurate string distance algorithm: Sift4* — SIFT4
