package com.knowledgepixels.nanodash;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QueryWideBackoffTest {

    private static final String Q = "RAsdgRZ1Mj7fkgUH8WJbf5tlLakWkl8BMQtR0ISFS9LtE/list-part-view-displays";

    private final QueryWideBackoff backoff = new QueryWideBackoff();

    private static String id(int part) {
        return Q + "?partid=" + part;
    }

    /** Fails the query for five different parameter values, at times 0 to 4 s. */
    private void pauseQuery() {
        for (int i = 0; i < 4; i++) {
            assertEquals(0, backoff.failed(id(i), 0, 1_000L * i));
        }
        assertEquals(30_000, backoff.failed(id(4), 0, 4_000));
    }

    @Test
    void queryOfDropsTheParameters() {
        assertEquals(Q, QueryWideBackoff.queryOf(id(1)));
        assertEquals(Q, QueryWideBackoff.queryOf(Q));
    }

    @Test
    void fiveDifferentFailuresPauseTheQueryForAllParameters() {
        pauseQuery();
        assertTrue(backoff.isPaused(Q, 4_000));
        assertFalse(backoff.admit(Q, 4_000));
        assertFalse(backoff.admit(Q, 33_999));
        assertTrue(backoff.isPaused(Q, 33_999));
        assertFalse(backoff.isPaused(Q, 34_000));
        // Other queries are not affected.
        assertTrue(backoff.admit("RAother/q", 4_000));
        assertFalse(backoff.isPaused("RAother/q", 4_000));
    }

    @Test
    void repeatedFailuresOfOneParameterValueDoNotPause() {
        for (int i = 0; i < 20; i++) {
            assertEquals(0, backoff.failed(id(1), 0, 1_000L * i));
        }
        assertFalse(backoff.isPaused(Q, 20_000));
        assertTrue(backoff.admit(Q, 20_000));
    }

    @Test
    void aSuccessInBetweenStartsTheCountOver() {
        for (int i = 0; i < 4; i++) {
            backoff.failed(id(i), 0, 1_000L * i);
        }
        backoff.succeeded(id(99));
        for (int i = 4; i < 8; i++) {
            assertEquals(0, backoff.failed(id(i), 0, 1_000L * i));
        }
        assertFalse(backoff.isPaused(Q, 8_000));
    }

    @Test
    void onlyOneAttemptProbesWhenThePauseIsOver() {
        pauseQuery();
        assertTrue(backoff.admit(Q, 34_000));
        // While the probe is under way, nothing else starts, and views are told so.
        assertFalse(backoff.admit(Q, 34_001));
        assertFalse(backoff.admit(Q, 120_000));
        assertTrue(backoff.isPaused(Q, 120_000));
    }

    @Test
    void aSuccessfulProbeFreesTheQuery() {
        pauseQuery();
        assertTrue(backoff.admit(Q, 34_000));
        backoff.succeeded(id(7));
        assertFalse(backoff.isPaused(Q, 36_000));
        assertTrue(backoff.admit(Q, 36_000));
        assertTrue(backoff.admit(Q, 36_000));
        // The count starts over, too.
        assertEquals(0, backoff.failed(id(1), 36_000, 46_000));
    }

    @Test
    void failedProbesMakeThePauseLonger() {
        pauseQuery();
        assertTrue(backoff.admit(Q, 34_000));
        assertEquals(60_000, backoff.failed(id(7), 34_000, 124_000));   // the probe took 90 s
        assertFalse(backoff.admit(Q, 183_999));
        assertTrue(backoff.admit(Q, 184_000));
        assertEquals(300_000, backoff.failed(id(8), 184_000, 194_000));
        assertTrue(backoff.admit(Q, 494_000));
        assertEquals(300_000, backoff.failed(id(9), 494_000, 504_000));  // stays at five minutes
    }

    @Test
    void attemptsFromBeforeThePauseDoNotMakeItLonger() {
        pauseQuery();
        // Started at 0, as part of the burst that caused the pause; fails after 90 s.
        assertEquals(0, backoff.failed(id(50), 0, 90_000));
        assertFalse(backoff.isPaused(Q, 90_000));
        // Neither does one that comes back while a probe is under way.
        assertTrue(backoff.admit(Q, 90_000));
        assertEquals(0, backoff.failed(id(51), 0, 95_000));
        assertFalse(backoff.admit(Q, 95_000));
        assertEquals(60_000, backoff.failed(id(7), 90_000, 100_000));
    }

    @Test
    void aLostProbeIsReplacedAfterFiveMinutes() {
        pauseQuery();
        assertTrue(backoff.admit(Q, 34_000));
        assertFalse(backoff.admit(Q, 333_999));
        assertTrue(backoff.admit(Q, 334_000));
        assertFalse(backoff.admit(Q, 334_001));
    }

    @Test
    void oldFailuresAreForgotten() {
        for (int i = 0; i < 4; i++) {
            backoff.failed(id(i), 0, 1_000L * i);
        }
        // More than an hour later: the four from before do not count any more.
        long later = 2 * 60 * 60_000;
        assertEquals(0, backoff.failed(id(4), later, later));
        assertFalse(backoff.isPaused(Q, later));
    }

    @Test
    void resetForgetsEverything() {
        pauseQuery();
        backoff.reset();
        assertFalse(backoff.isPaused(Q, 5_000));
        assertTrue(backoff.admit(Q, 5_000));
    }

}
