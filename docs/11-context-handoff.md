# Project Fantasy continuation handoff

**Start here.** The owner verified increment E in manual play and closed the combat-menu redesign checkpoint. Iterations 0–3, Ignite and Saria’s Calc counter are implemented. The counter is ready for owner review in the [controlled Calc encounter](14-libgdx-combat.md#reproducible-calc-review). Calcium Shield spending comes next. The default encounter is Ifrit and Saria against the 60-HP Training Enemy. The optional 3v2 adds Astgenne and the 120-HP Reinforced Training Enemy. [Backlog](08-first-iteration-backlog.md) · [Decision log](07-decision-log.md)

## Implemented combat

- **Iterations 0–1** established Java 17, immutable combatant definitions, independent battle state, bounded HP, defeat, validated requests and Ifrit's Sword Swing.
- **Iteration 2** added rounds, active-turn ownership, Saria's First Aid, Training Enemy's Basic Attack, player input, victory/defeat and fresh restart. Each round freezes living units in descending speed order, breaking ties by ascending instance ID. Defeated units are skipped. The enemy chooses the living party member with the lowest current HP, then lowest ID.
- **Iteration 3** added SP (start 1, cap 3), base Pyroclasm (2 SP, Arts), self-targeted Shielding (1 SP) and true damage. Shielding halves post-DEF physical damage until the owner's next turn starts.
- **Iteration 4, Ignite** gives Ifrit a seeded talent roll after eligible Sword Swing and Pyroclasm hits. Ignite deals 4 true damage at each of five affected-unit turn ends. Successful reapplication refreshes the counter.
- **Iteration 4, Calc** gives Saria 1 per direct enemy attack action that lands on her, including a zero-damage hit. Each battle starts at 0 and caps at 5. The inspection panel reads battle state and the log presents each gain after its attack. [Calc rules](03-combat-rules.md#sarias-calc-counter)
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
- **Playable libGDX, user-reported.** The owner verified resizing, target selection, duplicate-confirm prevention and action sequencing. The owner also confirmed that check 7 (restart during a moving HP bar) and check 8 (closing the application) worked as intended. That review used the previous 1920 × 1080 layout. Text shrinks with the scene and can be hard to read in small windows. A minimum readable window size, exact attack HP transitions and individual animation timing cues still await desktop confirmation. [Desktop review and repeatable checks](14-libgdx-combat.md#manual-desktop-checks)
- **Other desktop tools.** The owner previously verified the animation demo's controls, motion, reset, resizing and shutdown. Smooth movement was a qualitative observation. The owner also confirmed the editor's startup inspector fix. Carry forward the guides' outstanding checks separately, including the native Swing battle review. [Animation demo](13-libgdx-animation-demo.md) · [Layout editor](10-battle-layout-mockup.md) · [Swing battle](12-graphical-battle.md)

## Redesign verification history

**Increment A verification, Angela.** The playable-client clean build passed 15 tests, including event-scoped damage, healing and Ignite playback. A scripted libGDX desktop run exercised click–target–Confirm at 1200 × 675 and after resizing to 1024 × 768 in each encounter. It clicked the clear margin of Training Enemy in 2v1 and Reinforced Training Enemy in 3v2, sampled the struck unit’s loss trail and checked the other units’ HP fills. Restart during the trail restored round 1, full HP and starting SP in all four cases. The owner’s earlier gameplay and artwork observations are recorded above.

**Increment B verification, Angela**

- **Automated.** The client clean build passed 16 tests, including the portrait thresholds at 70%, 40% and 10% of displayed HP.
- **Scripted desktop.** Both encounters passed at 1200 × 675 and 1024 × 768. Hovering Saria and crossing to First Aid retained her row, enlarged the icon once and shifted its neighbour while Ifrit kept the pending Sword Swing. Rapid switches, restart during entrance, restored acting-ally previews and First Aid through a transparent target margin passed. The four human-drawn sprites are the available artwork. Portraits and skills use labelled code-drawn placeholders.
- **Owner review of the original B.** The owner confirmed the bottom portrait and skills appeared, the skills slid in on character hover and hover enlargement worked.
- **B polish, Angela.** The clean client build passed 16 tests. Scripted desktop runs at 1200 × 675 and 1024 × 768 in both encounters checked overlapping entrance timing, latest-hover switching, stable skill hover and restart midway through exit and entrance. Saria retained First Aid while hovering and clicking Ifrit’s transparent margin, and Confirm executed it on Ifrit. A temporary copy of Saria’s idle PNG exercised optional portrait loading. A dimension-only 384 × 288 drawable verified the centred fit. [Portrait export specification](06-art-and-audio.md#neutral-face-portraits-for-the-acting-ally)
- **B visual review, user-reported.** The owner confirmed increment B passed visual review after polish.

**Increment C verification, Angela**

- **Automated.** Root clean install passed 65 tests and client clean verify passed 17. A revision-checked drop submits one complete request through the shared controller. Duplicate and stale submissions are covered alongside existing ordered playback and restart tests.
- **Scripted desktop.** Both encounters passed click and drag checks, including non-acting and insufficient-SP inspection, faded-in legal frames, invalid drops, Escape, Saria dragging First Aid across Ifrit, and Shielding self-targeting. A transparent-margin drop after resizing selected the intended instance once. Restart during a drag discarded the old release.
- **C playtest, user-reported.** The owner confirmed C passed and then requested the turn-driven controls in 15e. [Review steps](14-libgdx-combat.md#manual-desktop-checks)

**Increment D verification, Angela.** The clean playable-client build passed 17 tests. Desktop scripts exercised the 15e acceptance sequence in 2v1 and 3v2, including independent dummy HP, read-only skill expansion, Astgenne’s row entrance, locked feedback, First Aid drop versus click, and restart in a panel or during a row change.

**D playtest, user-reported.** The owner confirmed the turn-driven row and click-to-inspect behaviour, then requested closer framing with a centered opposite panel, steady repeat clicks, direct pans and an eased dismissal. [D polish decision](15f-inspection-framing-and-camera-motion.md)

**D polish verification, Angela.** Client Maven verification passed 17 tests. Scripted desktop checks in both encounters at both review sizes exercised all four refinements, picking after resize and restart during camera motion. The later shared ally zoom also passed the Ifrit → Astgenne → Saria pan check at both sizes. [Framing verification](15f-inspection-framing-and-camera-motion.md)

| Playable step | What to look for |
| --- | --- |
| A · Base battlefield | The 1.95:1 frame and HP-loss trail remain playable with shorter, centred bar groups. |
| B · Owner review passed | Check the diagonal path to First Aid, icon movement and readability in both layouts. [Review steps](14-libgdx-combat.md#manual-desktop-checks) |
| C · Owner review passed | Inspect a skill, drag to see legal targets, then drop on the intended dummy for one action. |
| D polish · Framing | Compare Saria and the dummy at both sizes, then switch and dismiss mid-pan. |
| E · Owner-verified | The owner reported that the redesign passed manual playtesting. Redesign checkpoint closed. |

## Calc counter verification and next increment

- **Automated, Angela.** Root Maven install passed 68 tests and playable-client clean verify passed 17. The combat tests exercised damaging and fully mitigated hits, two separate attacks in one round, the cap, hits on Ifrit, rejected input, healing, fresh battle state and an Ignite tick that dealt damage to Saria without increasing Calc.
- **Scripted desktop, Angela.** In the Calc encounter, the panel showed 0, 2, 4 and 5 across four round starts. Each gain followed its own Basic Attack in the log. Restart from the cap and during gain feedback each restored the opening count and cleared the log.
- **Review boundary.** Only single-hit attacks exist. The accepted multi-hit rule grants at most 1 per action. Verify that case when the first multi-hit skill lands. Owner review of Calc comes before implementing Calcium Shield spending. [Review steps](14-libgdx-combat.md#reproducible-calc-review)

The broader combat checkpoint precedes the standalone floor prototype and their integration. [Roadmap](01-development-roadmap.md)
