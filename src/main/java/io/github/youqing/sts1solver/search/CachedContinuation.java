package io.github.youqing.sts1solver.search;

/**
 * A cached trajectory boundary: from turn {@link #startTurnNumber}, the state is predicted to be {@link #expectedState}.
 *
 * <p>Corresponds to the reference {@code src/Search/CombatPlan.cs:258-303}
 * {@code ExpectedState + StartTurnNumber + ForecastOffset}. All three are required:
 * <ul>
 *   <li>{@code expectedState} — verification basis (exact state text, not a hash);</li>
 *   <li>{@code startTurnNumber} — player turn to which this prediction belongs;</li>
 *   <li>{@code forecastOffset} — starting index in the complete {@code RouteStep} list.
 *       On a hit, trim the execution steps to this turn and beyond; retain the complete preview including past turns.</li>
 * </ul>
 *
 * <p>Immutable: created by background search and read on the main thread, with no modification between them.
 */
public final class CachedContinuation {

    public final ContinuationStamp expectedState;
    public final int startTurnNumber;
    /**
     * Index of this turn's first action in the complete step list.
     *
     * <p>This is neither remaining step count nor turn number: on a hit, the execution layer uses
     * {@code steps.subList(forecastOffset, size)}. An off-by-one error would execute the previous turn's END_TURN again.
     */
    public final int forecastOffset;

    public CachedContinuation(ContinuationStamp expectedState, int startTurnNumber,
                              int forecastOffset) {
        if (expectedState == null) {
            throw new IllegalArgumentException("expectedState must not be null");
        }
        if (startTurnNumber <= 0) {
            throw new IllegalArgumentException("startTurnNumber must be positive");
        }
        if (forecastOffset < 0) {
            throw new IllegalArgumentException("forecastOffset must not be negative");
        }
        this.expectedState = expectedState;
        this.startTurnNumber = startTurnNumber;
        this.forecastOffset = forecastOffset;
    }

    @Override
    public String toString() {
        return "T" + startTurnNumber + "@" + forecastOffset;
    }
}
