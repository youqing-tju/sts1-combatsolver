package io.github.youqing.sts1solver.search;

import java.util.HashMap;
import java.util.Map;

/**
 * Transposition table (plan M2-2): evaluate a state only once when reached via different action orders.
 *
 * <p>Key = state fingerprint (see {@code SimState.fingerprint()}).
 * The fingerprint excludes turn number (`toJson` does not contain `turn`; see {@code mechanics-reference} §29.4).
 * The previous claim that it includes turn number was incorrect and corrected on 2026-10-24.
 * Value = best score seen for the state. If the new score is no better, the branch is not worth further expansion.
 *
 * <p>Track hits/misses to assess whether deduplication is useful;
 * a persistent near-zero hit rate indicates wasted effort and calls for a more effective strategy.
 */
public final class TranspositionTable {

    private final Map<String, Long> bestByState = new HashMap<String, Long>();
    private int hits;
    private int misses;

    /**
     * @return true if this state was previously seen and the new score is no better (discard);
     *         update and return false for a better score because the improved branch is worth expanding.
     */
    public boolean dominated(String key, long score) {
        Long previous = bestByState.get(key);
        if (previous == null) {
            misses++;
            bestByState.put(key, score);
            return false;
        }
        hits++;
        if (score > previous) {
            bestByState.put(key, score);
            return false;
        }
        return true;
    }

    public int hits() {
        return hits;
    }

    public int misses() {
        return misses;
    }

    public int size() {
        return bestByState.size();
    }

    public void clear() {
        bestByState.clear();
        hits = 0;
        misses = 0;
    }
}
