package com.knowledgepixels.nanodash;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Leaves a query alone, whatever its parameters, while it keeps failing for different
 * parameter values.
 * <p>
 * {@link ApiCache} backs off each query-with-parameters on its own. That is not enough when a
 * query is in trouble as a whole and is asked with many different parameter values: on
 * 22 December 2026 the part pages of one space asked a single query for about 400 parts. Each
 * request timed out and was put off on its own, so the three Nanodash instances went on making
 * about 400 attempts every five minutes, each of which goes to every query server and is
 * evaluated there for up to a minute after the caller has given up. That kept all the query
 * servers overloaded for hours, which in turn kept the query failing.
 * <p>
 * The rules, per query (its identifier and name, without parameters):
 * <ul>
 *   <li>When attempts for {@link #DISTINCT_FAILURES_TO_PAUSE} different parameter values have
 *       failed with no success in between, the query is paused: no attempt is started for
 *       it, whatever the parameters.</li>
 *   <li>When the pause is over, a single attempt is let through to probe. If it succeeds, the
 *       query is free again at once. If it fails, the query is paused again, for longer (see
 *       {@link #PAUSE_MS}).</li>
 *   <li>Any success ends it, since the failures no longer stand for the query as a whole. A
 *       query that fails for some parameter values and works for others is therefore not
 *       paused, as long as the working ones are asked too.</li>
 * </ul>
 * Thread-safe. Times are passed in, so that tests need no clock.
 */
final class QueryWideBackoff {

    /** How many different parameter values must fail in a row before the query is paused. */
    static final int DISTINCT_FAILURES_TO_PAUSE = 5;

    /** How long the query is paused the first, second, and every further time in a row. */
    static final long[] PAUSE_MS = {30_000, 60_000, 5 * 60_000};

    /** Failures older than this say nothing about the query's state now. */
    static final long FORGET_AFTER_MS = 60 * 60_000;

    /**
     * When a probe that has not reported back counts as lost, so that another may start. It
     * has to outlast the slowest attempt, which takes about 90 s (see
     * {@code ApiCache.REFRESH_PRESUMED_LOST_MS}).
     */
    static final long PROBE_PRESUMED_LOST_MS = 5 * 60_000;

    private static final class State {
        final Set<String> failedIds = new HashSet<>();
        int pauses;
        long pausedUntil;
        long lastFailure;
        // When the probe under way started, or -1 if there is none.
        long probeStart = -1;

        boolean probing(long now) {
            return probeStart >= 0 && now - probeStart < PROBE_PRESUMED_LOST_MS;
        }
    }

    private final Map<String, State> states = new HashMap<>();

    /**
     * The query a cache id belongs to: the cache id without its parameters.
     *
     * @param cacheId the cache id (the query's URL string)
     * @return the part before the first question mark, or all of it if there is none
     */
    static String queryOf(String cacheId) {
        int q = cacheId.indexOf('?');
        return q < 0 ? cacheId : cacheId.substring(0, q);
    }

    /**
     * Whether the query is paused: no attempt may start for it, whatever the parameters.
     *
     * @param query the query, as given by {@link #queryOf(String)}
     * @param now   the current time in milliseconds
     * @return true if the query is paused
     */
    synchronized boolean isPaused(String query, long now) {
        State s = states.get(query);
        return s != null && (now < s.pausedUntil || s.probing(now));
    }

    /**
     * Asks whether an attempt may start now. Unlike {@link #isPaused}, this lets one attempt
     * through when a pause is over: the probe. The query stays paused for everything else
     * until the probe has reported back, and its outcome decides whether the pause ends or
     * grows. Call it only for an attempt that really starts if the answer is true.
     *
     * @param query the query, as given by {@link #queryOf(String)}
     * @param now   the current time in milliseconds, which is also the attempt's start
     * @return true if the attempt may start
     */
    synchronized boolean admit(String query, long now) {
        State s = states.get(query);
        if (s == null || s.pauses == 0) {
            return true;
        }
        if (now < s.pausedUntil || s.probing(now)) {
            return false;
        }
        s.probeStart = now;
        return true;
    }

    /**
     * Records a failed attempt.
     *
     * @param cacheId      the cache id of the attempt
     * @param attemptStart when the attempt started, in milliseconds
     * @param now          the current time in milliseconds
     * @return how long the query is paused from now, in milliseconds, if this failure paused
     * it or made the pause longer; 0 otherwise
     */
    synchronized long failed(String cacheId, long attemptStart, long now) {
        String query = queryOf(cacheId);
        State s = states.get(query);
        if (s == null || now - s.lastFailure > FORGET_AFTER_MS) {
            s = new State();
            states.put(query, s);
        }
        s.lastFailure = now;
        if (s.failedIds.size() < DISTINCT_FAILURES_TO_PAUSE) {
            s.failedIds.add(cacheId);
        }
        if (s.pauses == 0) {
            if (s.failedIds.size() < DISTINCT_FAILURES_TO_PAUSE) {
                return 0;
            }
        } else if (attemptStart != s.probeStart) {
            // An attempt from before the pause that only now came back. It says nothing new.
            return 0;
        }
        s.probeStart = -1;
        s.pauses++;
        s.pausedUntil = now + pause(s.pauses);
        return s.pausedUntil - now;
    }

    /**
     * Records a successful attempt, which frees the query.
     *
     * @param cacheId the cache id of the attempt
     */
    synchronized void succeeded(String cacheId) {
        states.remove(queryOf(cacheId));
    }

    /** Forgets everything (for tests). */
    synchronized void reset() {
        states.clear();
    }

    private static long pause(int pauses) {
        return PAUSE_MS[Math.min(Math.max(pauses, 1), PAUSE_MS.length) - 1];
    }

}
