package io.github.youqing.sts1solver.sim;

import java.util.List;

/**
 * Shuffle mirrors {@code CardGroup.shuffle()} bytecode instruction by instruction, not an invented Fisher-Yates implementation.
 *
 * <pre>
 * // CardGroup.shuffle() (no-argument version uses shuffleRng)
 * Collections.shuffle(group, new java.util.Random(AbstractDungeon.shuffleRng.randomLong()));
 * </pre>
 *
 * <p>Two common pitfalls:
 * <ol>
 *   <li>Do <b>not</b> shuffle with {@code rng.random(n)}. Draw one long as seed
 *       and delegate shuffling to {@code java.util.Random}; the whole shuffle consumes {@code shuffleRng} only once.</li>
 *   <li>The LCG of {@code java.util.Random} differs completely from {@code RandomXS128}; implement the JDK's
 *       48-bit linear congruential generator. The {@code Collections.shuffle} loop is
 *       {@code for (i = size; i > 1; i--) swap(i-1, rnd.nextInt(i))}。</li>
 * </ol>
 *
 * <p>Even with only 0/1 cards, the original calls {@code randomLong()} first, still incrementing the counter.
 */
public final class Shuffle {

    private static final long MULTIPLIER = 0x5DEECE66DL;
    private static final long ADDEND = 0xBL;
    private static final long MASK = (1L << 48) - 1;

    private Shuffle() {
    }

    /**
     * Shuffle in place, consuming one long from {@code rng}.
     *
     * @param rng shuffle stream (original {@code AbstractDungeon.shuffleRng})
     */
    public static void shuffle(List<?> list, RngStream rng) {
        long seed = rng == null ? 0L : rng.randomLong();
        shuffleWithSeed(list, seed);
    }

    /**
     * Shuffle using an already-drawn seed. Expose separately to allow comparison with real {@code Collections.shuffle}
     * element by element (see {@code ShuffleTest}) instead of trusting apparent correctness.
     */
    public static void shuffleWithSeed(List<?> list, long seed) {
        if (list == null || list.size() < 2) {
            return;      // Collections.shuffle returns immediately for size<2, but the seed is already consumed.
        }
        JavaRandom random = new JavaRandom(seed);
        for (int i = list.size(); i > 1; i--) {
            swap(list, i - 1, random.nextInt(i));
        }
    }

    private static void swap(List<?> list, int i, int j) {
        if (i == j) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<Object> raw = (List<Object>) list;
        Object tmp = raw.get(i);
        raw.set(i, raw.get(j));
        raw.set(j, tmp);
    }

    /** Minimal mirror of {@code java.util.Random}: 48-bit LCG + {@code nextInt(bound)}. */
    private static final class JavaRandom {

        private long seed;

        JavaRandom(long seed) {
            this.seed = (seed ^ MULTIPLIER) & MASK;
        }

        private int next(int bits) {
            seed = (seed * MULTIPLIER + ADDEND) & MASK;
            return (int) (seed >>> (48 - bits));
        }

        /** Bit-identical to JDK {@code Random.nextInt(int)} (including rejection sampling). */
        int nextInt(int bound) {
            if (bound <= 0) {
                throw new IllegalArgumentException("bound must be positive");
            }
            int r = next(31);
            int m = bound - 1;
            if ((bound & m) == 0) {
                r = (int) ((bound * (long) r) >> 31);
            } else {
                for (int u = r; u - (r = u % bound) + m < 0; u = next(31)) {
                    // Rejection sampling, at most twice.
                }
            }
            return r;
        }
    }
}
