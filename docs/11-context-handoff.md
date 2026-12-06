# Project Fantasy continuation handoff

**Start here.** Iterations 0–3 and the bounded Ignite increment are complete. Iteration 4 remains open for Calc. **Next: review the owner’s combat-menu sketches** using the [Combat menu redesign](15-combat-menu-redesign.md). Console, Swing and libGDX use the same combat rules. [Backlog](08-first-iteration-backlog.md) · [Decision log](07-decision-log.md)

## Implemented combat

- **Iterations 0–1** established Java 17, immutable combatant definitions, independent battle state, bounded HP, defeat, validated requests and Ifrit's Sword Swing.
- **Iteration 2** added rounds, active-turn ownership, Saria's First Aid, Training Enemy's Basic Attack, player input, victory/defeat and fresh restart. Each round freezes living units in descending speed order, breaking ties by ascending instance ID. Defeated units are skipped. The enemy chooses the living party member with the lowest current HP, then lowest ID.
- **Iteration 3** added SP (start 1, cap 3), base Pyroclasm (2 SP, Arts), self-targeted Shielding (1 SP) and true damage. Shielding halves post-DEF physical damage until the owner's next turn starts.
- **Iteration 4, Ignite** gives Ifrit a seeded talent roll after eligible Sword Swing and Pyroclasm hits. Ignite deals 4 true damage at each of five affected-unit turn ends. Successful reapplication refreshes the counter.
- **Astgenne** occupies the third party slot in the optional two-enemy encounter. She has 110 HP, 32 ATK, 6 DEF, 25 Speed, 0 Arts ATK and 5 RES. Strike is free. Heavy Strike costs 2 SP and adds 16 attack power for one physical hit. Both use normal SP regeneration and neither rolls Ignite. [Character notes](02-combat-prototype.md#astgenne)

These are accepted **temporary** mechanics. The exact formulas, healing threshold and timing are in the [combat rules](03-combat-rules.md). Stats and fresh encounter setup live in [ProvisionalCombatDefinitions](../src/main/java/org/example/content/ProvisionalCombatDefinitions.java).

## Where gameplay and presentation meet

`BattleState.execute` owns validation and resolution for both teams. `ActionId` and `Targeting` provide shared metadata and legal targets. `EnemyPolicy` selects a request. Combat owns HP, SP, protection, turns and outcome. The console calls combat directly. Swing and libGDX reuse the plain-Java [BattleController](../src/main/java/org/example/presentation/battle/BattleController.java). [Architecture](04-architecture.md)

The playable desktop client is `gdx-battle` (libGDX 1.14.2, LWJGL3). Combat resolves once. Each presentation revision displays one immutable event with captured HP, SP, Shielding and Ignite values. Only the final revision releases the next turn or reveals the outcome. Restart invalidates pending feedback, selections and deferred enemy work. The animation demo and Swing layout editor still use fixed sample data. [Playable guide](14-libgdx-combat.md) · [Architecture](04-architecture.md)

## Build, test and launch

Run from the project root in PowerShell with JDK 17. The wrapper downloads Maven and uncached dependencies on first use. The root and two desktop projects have separate POMs. **Install the root jar before building the playable client**, and repeat the install after changing shared code. Root `clean install` already includes verification. For a root-only check, use `.\mvnw.cmd clean verify`. [README](../README.md)

```powershell
Set-Location 'C:\Users\Public\myGames\ProjectFantasy'
.\mvnw.cmd clean install
.\mvnw.cmd -f gdx-battle/pom.xml clean verify
.\mvnw.cmd -f animation-demo/pom.xml clean verify
```

After building, choose one entry point. The linked guides include controls and IDE setup.

| Application | Main class | PowerShell launch from root |
| --- | --- | --- |
| [Playable libGDX battle](14-libgdx-combat.md) | `org.example.gdxcombat.DesktopBattleMain` | `.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java` |
| [Two-enemy libGDX battle](14-libgdx-combat.md#two-enemy-encounter) | Same main class, IntelliJ program argument `--two-enemies` | `.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java '-Dexec.args=--two-enemies'` |
| [Playable console](../README.md) | `org.example.Main` | `java -cp target/classes org.example.Main` |
| [Playable Swing battle](12-graphical-battle.md) | `org.example.presentation.battle.BattleApplicationMain` | `java -cp target/classes org.example.presentation.battle.BattleApplicationMain` |
| [Swing layout editor](10-battle-layout-mockup.md) | `org.example.presentation.mockup.LayoutMockupMain` | `java -cp target/classes org.example.presentation.mockup.LayoutMockupMain` |
| [Isolated animation demo](13-libgdx-animation-demo.md) | `org.example.animation.AnimationDemoMain` | `.\mvnw.cmd -f animation-demo/pom.xml compile exec:java` |

## Verification checkpoint

- **Recorded Ignite build checkpoint, 2026-11-29.** The Ignite increment ran root `clean install`, playable-client `clean verify` and animation-demo `clean verify`. The suites passed 64, 9 and 4 tests respectively, with zero failures, errors or skips.
- **Ignite desktop review, user-reported.** The owner confirmed that Ignite passed manual review and behaved as intended.
- **Static artwork integration, user-reported desktop review.** The owner confirmed that all three sketches display correctly and stay aligned with their cards during movement and recoil.
- **Two-enemy encounter, 2026-12-02.** Root `clean install` and playable-client `clean verify` passed 64 and 14 tests with zero failures, errors or skips. Seeded tests exercise both target choices, each enemy's turn, direct and Ignite kills, victory and fresh restart. The default launch retains the single enemy.
- **Two-enemy desktop review, user-reported.** The owner confirmed the two-enemy increment passed manual review before Astgenne was added.
- **Astgenne increment.** Root install passed 65 tests and playable-client verification passed 15, with zero failures, errors or skips. A separate scripted render check inspected all five cards at 1200 × 675 and 1024 × 768, the reinforced enemy recoiling from Strike, and Astgenne selected for First Aid.
- **Astgenne gameplay, user-reported.** The owner confirmed her gameplay worked as intended in their playtest.
- **Astgenne artwork, 2026-12-06.** The playable-client clean build passed 15 tests and packaged the supplied PNG. A scripted run in a hidden libGDX desktop window showed the sketch with all five cards at 1200 × 675 and 1024 × 768. Captured frames showed the name and HP/SP labels, Strike lunge and enemy recoil, and the First Aid selection highlight after clicking transparent space inside Astgenne's card.
- **Astgenne artwork, owner playtest.** The owner tried the playable view with the supplied Astgenne asset and confirmed it works. The individual scenarios above retain their original verification sources.
- **Playable libGDX, user-reported.** The owner verified resizing, target selection, duplicate-confirm prevention and action sequencing. The owner also confirmed that check 7 (restart during a moving HP bar) and check 8 (closing the application) worked as intended. The fixed 1920 × 1080 layout scales proportionally and letterboxes. Text shrinks with the scene and can be hard to read in small windows. A minimum readable window size, exact attack HP transitions and individual animation timing cues still await desktop confirmation. [Desktop review and repeatable checks](14-libgdx-combat.md#manual-desktop-checks)
- **Other desktop tools.** The owner previously verified the animation demo's controls, motion, reset, resizing and shutdown. Smooth movement was a qualitative observation. The owner also confirmed the editor's startup inspector fix. Carry forward the guides' outstanding checks separately, including the native Swing battle review. [Animation demo](13-libgdx-animation-demo.md) · [Layout editor](10-battle-layout-mockup.md) · [Swing battle](12-graphical-battle.md)

## Next work, in order

1. **Combat menu redesign.** Start with the [Combat menu redesign](15-combat-menu-redesign.md). Next input: the owner’s sketches or annotated screenshots. Record agreed positions and interactions, then implement and playtest in small presentation increments.
2. **Calc** follows as its own combat task. Confirm qualifying hit semantics, including blocked and multi-hit attacks, before implementation. [Character outline](02-combat-prototype.md) · [Iteration 4 backlog](08-first-iteration-backlog.md)
