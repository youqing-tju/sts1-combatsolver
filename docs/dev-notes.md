# Development notes: environment and pitfalls

> This file records **machine-specific** problems and verified workarounds. Some entries may not apply on another machine.

## 1. Place build output outside the workspace

`build.gradle.kts` sets the default build directory to `~/.sts1-combatsolver/build` rather than the project's `build/`.

**Reason:** an external indexing process locks `build/test-results/**.xml` and `build/reports/tests/**` in the workspace, causing Gradle to fail when overwriting old reports:

```
Execution failed for task ':test'
> Could not write XML test results for ... to file ...TEST-...TraceTest.xml
```

The symptom is misleading: the tests themselves **pass**, but writing the report fails. With the build directory moved outside the workspace, three consecutive `--rerun-tasks` runs passed and the problem disappeared.

Override it by setting `build.dir=...` in `local.properties`.

## 2. Disable HTML test reports

`reports.html.required = false`, retaining only JUnit XML. This is the same underlying problem as Section 1 (HTML reports were repeatedly locked).
HTML reports may be enabled temporarily for human reading, but move the build directory outside the workspace first.

## 3. `Settings.WIDTH/HEIGHT` are zero during mod initialization

When `@SpireInitializer` calls `initialize()`, the game window has not yet been created and `Settings.HEIGHT` is 0.
Calculating UI coordinates at that point produces **negative values**, positioning the panel offscreen (the symptom is a missing panel).

**Workaround:** defer coordinate calculation until the first frame (`SolverPanel.ensurePlaced()`).

## 4. The hand has not been dealt at `MonsterRoom.onPlayerEntry`

At this hook, `hand=0 draw=0 energy=0`; do not treat it as the combat root state.

**Workaround:** the hook only arms capture. Capture on the main-thread tick once
`room.phase == COMBAT && hand.size() >= player.gameHandSize && energy > 0`.

**Cards are dealt one by one:** testing only `hand.size() > 0` captures prematurely at `hand=1`, which has been observed.
Use `gameHandSize` as expected hand size (changed by effects such as Snecko Eye), with a 180-frame fallback and a warning.

## 4.1 Compute UI font size and line spacing from font metrics

Fixed pixel spacing is unreliable: `FontHelper.charDescFont` has a line height much greater than 24px, causing four lines of text to overlap.
A fixed-width 440px panel cannot accommodate long text either.

**Workaround:** measure the widest line with `GlyphLayout` to calculate panel width and use `font.getLineHeight()` for line spacing.
Cache the results and recalculate only when text changes, avoiding every-frame allocation.

## 5. Bytecode class version must be 52 (Java 8)

The game runs on JRE 8. Classes above version 52 cause `UnsupportedClassVersionError` on loading.
`options.release.set(8)` is set; check using:

```bash
od -An -tu1 -j6 -N2 path/to/X.class    # Expected output: 0 52
```

## 6. Dependency JAR locations

| JAR | Location |
|---|---|
| `desktop-1.0.jar` | Game root directory |
| `ModTheSpire.jar` | Steam Workshop `646570/1605060445/` (**not** in the game root) |

`tools/sync-libs.ps1` synchronizes these to `lib/` (untracked).

## 7. `.ps1` scripts must be ASCII

PowerShell 5.1 reads scripts using ANSI encoding; UTF-8 Chinese text can cause parsing errors (unexpected token).
Use English output and comments in all scripts.

## 8. RNG semantics (verified with live game data)

Three evidence-backed findings:

1. **`Random.random(n)` returns a value from the inclusive interval `[0, n]`.** Decompiled implementation:
   `counter++; return random.nextInt(n + 1);`. Modelling it as `[0, n)` changes draw boundaries.
2. **The stream can be reconstructed exactly from `(state0, state1, counter)`.** `RandomXS128.getState(0/1)` obtains the two state values;
   restoring with `new RandomXS128(s0, s1)` produces a bit-for-bit identical sequence.
   Live-game evidence: captured `cardRandomRng` at 2026-10-21 12:34; `RngForkProbe` drew eight numbers,
   `584,505,979,733,584,398,877,516`, reproduced exactly offline (regression test
   `RngStreamTest.restoresTheExactStreamSeenInTheLiveGame`).
3. **`counter` is bookkeeping only** and does not affect RNG state. Retain it for log reconciliation.

Unresolved: the live snapshot's `shuffle` and `misc` streams had **identical** `(counter, s0, s1)`
(both `1, 5149783851214758911, 6590155140523980037`). The game may initialize them from the same random source,
or the `getState` capture may be incorrect. M1 should fork both streams independently and confirm that advancing one does not affect the other.
If they genuinely share a source, shuffle and miscellaneous RNG cannot be treated as independent streams in multi-turn search.

## 9. Build, install, and launch

```powershell
powershell -File tools/sync-libs.ps1      # First time
powershell -File tools/gradle.ps1 build   # Or .\gradlew.bat build
powershell -File tools/install.ps1        # Copy JAR to mods/
# Start Steam, then double-click MTS-launch.cmd in the game directory.
```

Logs: `<game-directory>/solver-logs/sts1-combatsolver-YYYY-MM-DD.log` (UTF-8).
