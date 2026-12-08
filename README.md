# Project Fantasy

A turn-based fan game, developed in small playable increments.

## Implemented through the Ignite increment of Iteration 4

Ifrit can Ignite a surviving enemy with Sword Swing or base Pyroclasm. Ignite ticks for 4 true damage at the end of five affected turns. The libGDX client presents the action and each status event in order. [Reproducible desktop review](docs/14-libgdx-combat.md#reproducible-ignite-review) · [Approved combat rules](docs/03-combat-rules.md)

The existing project uses **Java 17**, Maven, and base package **org.example**.
Immutable definitions are separate from battle-owned mutable HP, SP and Shielding. The roster is Ifrit,
Saria, and Training Enemy (`placeholder_enemy`). Ifrit has Sword Swing and base Pyroclasm; Saria has First Aid and Shielding; Training Enemy has Basic Attack.
An explicit Sword Swing request deals physical damage to one living enemy and returns
readable feedback. Invalid requests leave all battle state unchanged.

`Main` starts an interactive console session. Living units act by descending speed, with
ascending instance ID breaking ties. Order is frozen for each round and rebuilt at
the next round. Accepted actions advance the turn; rejected actions preserve HP,
round, and active unit. Defeated units are skipped. Scheduling stops on player
victory or defeat. `passTurnForDevelopment` temporarily lets the active unit pass;
it is a development aid, not a finalized character ability.

Iteration 2 now includes interactive action/target menus and fresh-battle restart. First Aid and a deterministic enemy basic attack are implemented. SP, base Pyroclasm and temporary Shielding are also implemented; general conditions and all roguelike
systems remain deferred. Provisional speeds are Ifrit 30, Saria 20, Training Enemy 10.

## Build, test, and run

Project root: `C:\Users\Public\myGames\ProjectFantasy`.
A **JDK 17 is still required**; the wrapper installs Maven, not Java. Set `JAVA_HOME`
to your JDK directory, or make Java available on PATH. No global Maven installation
or Maven on PATH is needed.

From Windows PowerShell:

```powershell
Set-Location 'C:\Users\Public\myGames\ProjectFantasy'
.\mvnw.cmd --version
.\mvnw.cmd clean verify
java -cp target/classes org.example.Main
```

The final launch command requires `java` on PATH; with only `JAVA_HOME` set,
use `& "$env:JAVA_HOME\bin\java.exe" -cp target/classes org.example.Main` instead.

The first wrapper run needs internet access to download Maven, and builds need
internet access for any uncached dependencies and plugins. Maven is cached under
`~/.m2/wrapper/dists`; dependencies are normally cached under `~/.m2/repository`.
The root project has no external runtime dependencies. The separate animation demo
resolves its desktop dependencies from its own POM.

The official [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)
is version **3.3.4**, using the `only-script` distribution. It pins **Maven 3.9.16**,
the same version used by the successful IntelliJ-bundled build. The generated
scripts download Maven directly, so no `maven-wrapper.jar` is required.

Commit `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, and
`.gitattributes` along with this README. These paths are not excluded by the
project's `.gitignore`. The attributes preserve Unix and Windows launcher line
endings. On Unix, use `sh ./mvnw --version` and `sh ./mvnw clean verify`, or mark
`mvnw` executable and use `./mvnw`. When adding to Git, preserve its executable bit
with `git update-index --chmod=+x mvnw` after staging it.

In IntelliJ, open/reload `pom.xml`, use JDK 17 for the project SDK and Maven runner,
and select the Maven Wrapper as Maven home. Run Maven's `verify` lifecycle or run
JUnit tests directly from `src/test/java/org/example/combat/BattleStateTest.java`.

For reproducibility, the wrapper was generated using the installed IntelliJ Maven
bundle (this machine-specific command is not needed for normal builds):

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2024.3.2.2\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' -B org.apache.maven.plugins:maven-wrapper-plugin:3.3.4:wrapper '-Dmaven=3.9.16' '-Dtype=only-script'
```

## Playing the graphical battle

The playable libGDX client uses the root combat jar. From PowerShell in the root:

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java
```

Click a skill for details or drag it onto a highlighted target to act. The next turn opens
after action feedback. See the [playable libGDX guide](docs/14-libgdx-combat.md)
for IntelliJ setup, tests and the desktop checklist.

To try the separate **libGDX animation prototype** with sample
data, run this from the repository root:

```powershell
.\mvnw.cmd -f animation-demo/pom.xml compile exec:java
```

The [animation demo guide](docs/13-libgdx-animation-demo.md) covers keys,
IntelliJ setup, build verification and the desktop review checklist.

For the existing **Swing battle**, after the root wrapper build run:

```powershell
java -cp target/classes org.example.presentation.battle.BattleApplicationMain
```

Choose an affordable action, click a highlighted unit, then Confirm. Cancel or
Escape clears the selection. Enemy turns run automatically. After the outcome,
Play again starts a fresh battle. See the [graphical battle guide](docs/12-graphical-battle.md).

## Playing the console prototype

Run `java -cp target/classes org.example.Main` after the wrapper build, or run Main
in IntelliJ. Each turn shows the round, active unit and complete roster (team,
name, current/maximum HP and SP, living/defeated). Choose an action number, then a target
number. Ifrit has Sword Swing and Pyroclasm; Saria has First Aid and self-only Shielding.

- Enter a listed number at action, target and completion menus.
- Enter `c` at a target prompt to return to action selection without consuming a turn.
- Enter `q` or `quit` at any prompt to exit the session. EOF also exits cleanly.
- Blank, nonnumeric, overflowing and out-of-range input re-prompts without mutation.
- Enemy turns automatically use the existing lowest-HP policy.
- After victory/defeat, final party HP is shown: `1` plays again, `2` exits.
  Every restart creates a new battle with full HP, round 1 and a fresh turn position.

No development pass is exposed in the playable menus. Quitting is not defeat.
Provisional balance is unchanged. A normal victory takes three Sword Swings;
controlled test fixtures verify defeat and restart independently of this easy balance.

## Trying SP and Pyroclasm

Choose Pyroclasm by its displayed name, then an opponent: initial 1 SP is insufficient
for its 2 SP cost. The rejection preserves the turn. Choose Sword Swing instead;
Ifrit finishes at 2 SP. After Saria and the enemy act, select Pyroclasm again: it
spends 2, deals 30 Arts damage against Training Enemy, and regenerates to 1 SP.
Menus show costs, descriptions and insufficient-SP labels. Free actions regenerate
1 SP too, capped at 3. Restart resets SP to 1. Menu numbers are not API contracts.

On 2026-11-22 the wrapper build passed all 52 tests. A scripted console battle
exercised all five production actions and ended in victory. True damage completes
Iteration 3. Ignite now supplies true damage during normal play.

## Code guide

- `src/main/java/org/example/Main.java`: console dependency wiring.
- `src/main/java/org/example/content/CombatantDefinition.java`: immutable content contract.
- `src/main/java/org/example/content/ProvisionalCombatDefinitions.java`: all temporary roster stats and fresh battle setup.
- `src/main/java/org/example/combat/`: state, teams, action requests/results, validation, damage, TurnScheduler and BattleOutcome.
- `src/test/java/org/example/combat/BattleStateTest.java`: behavioural tests for damage, bounds, defeat, rejection, and state isolation.
- `src/test/java/org/example/combat/TurnProgressionTest.java`: ordering, ownership, passes, skipping, rounds and completion.

Combat has no dependency on UI, audio, saving, or run progression. Balance values
and formulas are temporary prototype decisions, not final character balance.
Earlier scaffold references to `com.projectfantasy` do not apply to this project.

- `src/main/java/org/example/presentation/ConsoleApplication.java`: menus, input and session/restart loop.
- `src/test/java/org/example/presentation/ConsoleApplicationTest.java`: console and restart verification.

## Planning documents

- [Verified continuation handoff](docs/11-context-handoff.md)
- [Roadmap](docs/01-development-roadmap.md)
- [Combat prototype](docs/02-combat-prototype.md)
- [Combat rules](docs/03-combat-rules.md)
- [Architecture](docs/04-architecture.md)
- [Coding standards](docs/05-coding-standards.md)
- [Art and audio](docs/06-art-and-audio.md)
- [Decision log](docs/07-decision-log.md)
- [Iteration backlog](docs/08-first-iteration-backlog.md)
- [Sources](docs/09-sources.md)

## Asset policy

All visual and audio assets must be human-made. No game assets were added. Future
human-authored masters belong in `assets-source/`; runtime exports belong in
`src/main/resources/` when a renderer is selected.





## Trying Shielding

On Saria's turn choose Shielding by name, then her self-target. It costs 1 SP and
regenerates 1 after activation. The roster shows Shielding active; the combat log
reports activation, protected physical damage, and expiration before her next action.
It protects every physical hit until that turn begins, including across rounds.
The normal enemy policy and balance are unchanged, so the enemy may prefer Ifrit.

For a reproducible protected/unprotected scenario run:
`./mvnw.cmd -Dtest=ShieldingTest test` (PowerShell: `.\mvnw.cmd '-Dtest=ShieldingTest' test`).
The controlled fixture starts Saria at 50 HP, below Ifrit: enemy damage is 1 while
protected (15 ATK - 12 DEF = 3, halved and rounded down), then 3 after expiration.
These are automated domain and injected-console tests, not manual IntelliJ testing.
Saria now gains Calc from direct enemy attack actions. Her existing Shielding skill continues to cost 1 SP. Calcium Shield spending is planned for the next increment. [Playable Calc review](docs/14-libgdx-combat.md#reproducible-calc-review)

## Separate desktop layout planning tool

The [battle layout mockup](docs/10-battle-layout-mockup.md) is a Java 17 Swing preview
with adjustable code-drawn artwork bounds. It uses fixed sample data and does not
run combat. Launch separately after building:

```powershell
java -cp target/classes org.example.presentation.mockup.LayoutMockupMain
```

The inspector edits reference coordinates; resizing only scales the preview.
Source artwork resolution and final party limits remain undecided. No assets were
created and no gameplay backlog items were changed.

The layout inspector now has compact controls and explicit **Save layout...** /
**Load layout...** buttons. Save preserves only versioned reference-space artwork
rectangles, not combat state or a full theme. Failed loads and dialog cancellation
leave the layout unchanged; Reset never overwrites files, and exit never autosaves.
The user verified that the startup inspector controls and formatting are visible.
Individual desktop checks are recorded in the [mockup guide](docs/10-battle-layout-mockup.md).

