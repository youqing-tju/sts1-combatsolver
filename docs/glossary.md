# Glossary (for nontechnical readers)

> Technical and English terms used in this project are explained here in plain language. Add newly introduced terms to this glossary in each iteration.
> If a term in another document is unfamiliar, look it up here first.

## 1. Naming conventions

| Name | Meaning |
|---|---|
| **sts1-combatsolver** | This project: a combat solver for Slay the Spire 1 |
| **sts2-combatsolver** | The reference implementation for this project, GitHub's `Torch1230/CombatSolver` (a similar tool for Slay the Spire 2) |
| **Reference implementation** | Same as above: sts2-combatsolver |

## 2. Game and modding

| Term | Plain-language definition |
|---|---|
| **Mod** | A player-created plugin that extends the game's functionality without modifying the original game files. |
| **ModTheSpire (MTS)** | Slay the Spire's mod loader, which installs mods as the game starts. |
| **BaseMod** | A foundational mod framework that many other mods depend on. |
| **Steam Workshop** | Steam's integrated mod store; subscribed items download automatically. |
| **libGDX** | The game engine responsible for graphics, input, and audio. Our UI is rendered on top of it. |
| **Potion / relic / power** | Three game mechanics: consumable items, permanent passive equipment, and persistent combat effects (e.g. Strength +2). |

## 3. Core mechanics

| Term | Plain-language definition | In this project |
|---|---|---|
| **Combat solver** | Searches candidate ways to play the current position and chooses a plan that minimizes expected HP loss. | The core application. |
| **Mirror** | An equivalent substitute for an original implementation, allowing experiments without affecting the original. | The reference implementation mirrors methods by rewriting game rules individually into equivalent logic. |
| **Object cloning** | Deep-copy every object on the battlefield (hand, enemies, energy, etc.) to produce an identical live-game copy. | Not adopted: main-thread only and roughly an order of magnitude slower. |
| **Shadow simulation** | Build a separate simplified model and implement the rules independently rather than copying live objects. | Adopted (D3 = option A). |
| **Method mirroring** | Reimplement each original-game rule to produce the same computed result. | The reference implementation's `Mirrors/` directory; we follow its approach. |
| **Differential test harness** | Execute the same action in the live game and shadow, compare each field, and report mismatches. | The project's reliable mechanism for checking correctness. |
| **Continuation stamp** | Before executing each step, verify that live state still matches the predicted state; replan if not. | `ContinuationStamp` in the reference implementation. |
| **Copy-on-write (COW)** | Shares data between branches until a mutation requires an independent copy, saving memory. | Used during shadow-state branching. |
| **Sandbox** | An isolated experiment in which actions cannot affect the real combat. | The copied battlefield is tested in the sandbox. |
| **Fork** | Split a position into independent parallel branches, each following its own actions. | Each candidate card play is a search branch. |
| **Root state / snapshot** | A complete record of the battlefield at a moment in time (HP, energy, hand, piles, enemy intent, etc.). | Each search starts from a root. |
| **RNG (random-number generator)** | A pseudorandom component: given its starting state (seed), later outcomes are determined. | Knowing its internal state allows prediction of future draws. |
| **Seed / counter** | The starting point of the random stream / number of draws already consumed. | Slay the Spire's RNG object has a `copy()` method, supporting forks. |
| **Full-information setting** | The solver can access future draw order and predict enemy actions. | Adopted (D8), as in the reference implementation. |
| **Strict information set** | Uses only information visible to a human player and models future draws probabilistically. | Fairer, but weaker at the same search budget. |

## 4. Search algorithms

| Term | Plain-language definition |
|---|---|
| **Beam Search** | Keep only the most promising N paths and discard the rest. N is the beam width. This does not guarantee the mathematical optimum but can find strong solutions under a budget. |
| **Node** | A position in the search tree. Expanding a node means trying another action. |
| **Search budget** | The time, node, or memory limit. Return the best current answer when the budget is reached. |
| **Transposition table** | A cache of previously evaluated positions to avoid duplicate work. |
| **State fingerprint** | A compact representation of a position used to identify equivalent states. |
| **Heuristic / evaluation function** | A scoring rule estimating how promising a position is. |
| **Rollout** | Start at a position, use a simple policy until combat ends, then score the original position by that terminal result. |
| **Main thread / background thread** | The main thread handles the game's rendering, input, and logic; background threads can compute in parallel but must not touch live game objects. |
| **Time slicing** | Divide long computations into short intervals (e.g. 10 ms per frame) so rendering stays responsive. |

## 5. Engineering and build

| Term | Plain-language definition |
|---|---|
| **Java / JDK / JRE** | Java is the game's programming language; JDK supplies compiler and development tools; JRE executes programs. |
| **javac / jar** | `javac` compiles source into bytecode; `jar` packages compiled files into an archive (a mod uses this package format). |
| **Bytecode / class version** | The compiled artifact. Slay the Spire runs on Java 8, so class version must be 52. |
| **Gradle** | Automates dependencies, compilation, packaging, and tests. This project uses Gradle (9.8.2 at the documented milestone, command `gradlew build`). |
| **Overlay** | A user interface rendered on top of the game screen, such as the plan panel. |
| **API** | An agreed interface through which one program communicates with another. |
| **JSON** | A human- and machine-readable text data format. |
| **diff** | A field-by-field comparison listing differences. `diff = 0` denotes identical data. |
| **Reflection** | Java runtime access to inspect or modify object fields. |
| **Static field** | One shared global variable for the entire program (e.g. the current player); changing it affects all code, so sandboxes must swap such references carefully. |
| **CI (continuous integration)** | A server automatically runs tests on code changes to catch regressions. |

## 6. Internal project identifiers

| Identifier | Meaning |
|---|---|
| **A1–A6** | Acceptance criteria, each an automatically verifiable hard metric. |
| **M0–M5** | Milestones: M0 builds the skeleton, M4 enables fully automated combat, M5 leaves extension interfaces. |
| **D1–D9** | Design decisions: D8 is the information setting; D9 is the coverage-audit pass threshold. |
| **Coverage matrix** | Checklist of which cards, monsters, relics, and potions have been verified; not a mathematical matrix. |

## 7. Future model stage

| Term | Plain-language definition |
|---|---|
| **Behavior cloning / imitation learning** | Train a neural network to imitate the solver's choices: position in, next-card decision out. |
| **Reinforcement learning (RL)** | An agent learns through repeated trials using rewards based on outcomes. |
| **Teacher data** | Reference answers generated by a stronger solver to train a smaller model. |
| **Distillation** | Compress the capabilities of a larger, slower solver into a smaller, faster model. |
