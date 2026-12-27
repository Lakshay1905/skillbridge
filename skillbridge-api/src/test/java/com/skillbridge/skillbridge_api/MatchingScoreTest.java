package com.skillbridge.skillbridge_api;

import com.skillbridge.skillbridge_api.service.MatchScorer;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchingScoreTest {

    @Test
    void scoreIsTheAverageOfBothDirections() {
        int score = MatchScorer.score(Set.of(1L, 2L), Set.of(3L, 4L), Set.of(3L, 4L), Set.of(1L, 5L));

        assertEquals(75, score);
    }

    @Test
    void halfPercentIsRoundedUp() {
        int score = MatchScorer.score(Set.of(1L), Set.of(2L, 3L, 4L, 5L), Set.of(2L), Set.of(1L));

        assertEquals(63, score);
    }
}
