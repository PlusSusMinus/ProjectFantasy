# Play the libGDX encounter

From the Project Fantasy root in PowerShell, with JDK 17:

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -f gdx-battle/pom.xml clean verify
.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java
```

The first command verifies and installs the root jar in your local Maven repository.
Repeat it after editing root combat or controller code so the desktop build sees
those edits. For subsequent launches the last command suffices. Maven fetches
uncached dependencies on first use. The packaged jar requires its runtime
classpath and an OpenGL-capable desktop.

**IntelliJ:** Run the first command above. In the Maven tool window select
**Add Maven Projects**, choose `gdx-battle/pom.xml`, and reload. Select JDK 17
as SDK and Maven runner. Run `org.example.gdxcombat.DesktopBattleMain.main`
using the `fantasy-gdx-battle` module classpath. No asset directory is required.

## Two-enemy encounter

The normal launch starts the original 60 HP encounter. To face both training enemies, run this from the project root after installing the root jar:

```powershell
.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java '-Dexec.args=--two-enemies'
```

In IntelliJ, run `org.example.gdxcombat.DesktopBattleMain` on the `fantasy-gdx-battle` module classpath with program argument **`--two-enemies`**. Restart and Play again recreate the encounter selected at launch.

The left enemy card is Training Enemy (`enemy-1`, 60 HP). The right is Reinforced Training Enemy (`enemy-2`, 120 HP). Both use the dummy sketch and the same attack, defences, speed and lowest-current-HP targeting policy. Each surviving enemy acts once per round, original first on the speed tie.

The party cards show Ifrit, Saria and Astgenne from left to right. Speed gives the opening turn order **Ifrit → Astgenne → Saria → Training Enemy → Reinforced Training Enemy**. Astgenne has 110 HP, 32 ATK, 6 DEF, 25 Speed, 0 Arts ATK and 5 RES. Strike costs 0 SP. Heavy Strike costs 2 SP and adds 16 attack power to its one physical hit. Both use the normal 1 SP regeneration and neither rolls Ignite.

Astgenne's third-slot sketch uses the same ground alignment and motion as the other party cards. To review a replacement, rebuild and launch with `--two-enemies`, watch her lunge on Strike, then use Saria's First Aid and drop the skill on the transparent lower-left margin inside Astgenne's card. Check her name in the action log. [Export specifications](06-art-and-audio.md#astgenne-in-the-three-versus-two-encounter)

**Short desktop check**

1. Resize the window. Have Ifrit use Sword Swing on the **original** enemy each round to isolate Astgenne's damage on the **reinforced** one.
2. Heavy Strike starts disabled at 1 SP. Use Strike on the reinforced enemy and expect 96/120 HP and 2 SP. On Saria's turn drag First Aid to a corner of Astgenne's rectangle. Check the target name in the log and watch the enemies act.
3. Use Heavy Strike on the same enemy next round (56/120 HP, 1 SP), then Strike in round three (32/120 HP, 2 SP). Confirm that only the selected dummy recoils. Restart during feedback or use Play again after victory to restore all five units.

**Verification.** The owner reported that the earlier two-enemy increment passed desktop review. For the Astgenne increment, root install and playable-client verification passed 65 and 15 tests, respectively. A scripted libGDX rendering check inspected the five cards at 1200 × 675 and after resizing to 1024 × 768, including target selection, the reinforced enemy's recoil and First Aid selection on Astgenne.

## Controls

Read the round and acting name at the top. Allies stand on the left and enemies on the right. Beneath each sprite are its name, green HP bar, blue SP bar and applicable status text. The bars have no numeric labels. The action log gives exact HP after a hit.

Click a bottom-row skill to inspect its name, cost, description and effect. Grey skills explain why they are unavailable. Escape or a background click closes details. To act, drag an available skill directly onto a bright green frame. Release anywhere inside that unit’s rectangle, including a transparent corner, to confirm once. Escape or release over an ineligible target to cancel. The row stays attached to the original ally throughout a drag. Restart or **R** starts the launch encounter again, even while dragging.

The bottom portrait and skills belong to the presented acting ally. On a turn change the old strip slides down, and the incoming ally’s portrait leads the skills into place. Moving across units leaves this row steady. Hover a skill icon to enlarge it. During playback and enemy turns the last ally’s strip remains visible and inactive.

During player input, click a sprite or its clear margin to inspect that battle instance. The battlefield zooms toward it, keeping the sprite and its labels bright. Ally panels open on the right and enemy panels on the left. The header stays fixed. Scroll the body to see numeric HP/SP, status, skills and lore. The list shows each skill’s SP cost. Click an entry to expand its description and effect, including skills the unit cannot currently use. Panel entries are read-only.

Allies share Ifrit’s inspection zoom and foot line for the encounter. The details panel stays centered in the half opposite the selected unit as the camera moves. Click the same unit again to keep reading at the same scroll position, even during the zoom. Click another visible unit to pan directly to it. Its panel opens immediately and the surroundings stay dim. In 3v2, part of the reinforced dummy stays visible at the right edge when you inspect the original dummy.

Click empty battlefield space, **Close** or **Escape** to ease back to overview as the scene brightens. You can click another visible unit during the return. Starting a bottom-row gesture also dismisses the panel. Restart restores the opening view immediately. [Inspection framing and motion](15f-inspection-framing-and-camera-motion.md)

Each ally can use one neutral face PNG at every HP state. With the PNG absent, the portrait placeholder shows the expression derived from the green HP fill. Full applies above 70%, Serious above 40% through 70%, Injured above 10% through 40%, and Weak at 10% or below. [Portrait folder and export bounds](06-art-and-audio.md#neutral-face-portraits-for-the-acting-ally)

Each event in an accepted action displays for 0.75 seconds. Attacks move toward
their targets and trigger a short recoil. On damage, the main HP fill drops at impact and a darker green trail catches up on the affected unit. Healing rises smoothly and SP updates directly.
EnemyPolicy automatically selects enemy attacks. The three most recent messages
stay in the log, including rejection and expiration feedback. After the last hit
finishes, the header shows victory or defeat and the roster shows final HP.
**Restart** (or **Play again**) creates a new encounter. **Exit** or closing the
window ends the desktop session.

## Manual desktop checks

**Combat controls and inspection checks**

1. Click Sword Swing with slight pointer movement. Read its zero cost and base damage, then click the background. Click the initially grey Pyroclasm to see the SP restriction. On Ifrit’s turn, hover Saria and Astgenne in 3v2. Click Saria and expand First Aid. Read the healing rule and 0 SP cost, close the panel and use Ifrit’s Sword Swing.
2. In 3v2, drag Sword Swing from Ifrit. Both living enemies should brighten. Resize, then drop inside the clear margin of Reinforced Training Enemy. Watch one lunge, one target HP loss and its darker trail.
3. On Saria’s turn, drag First Aid across Ifrit and hold. Her skill row should remain visible and all living allies should brighten. Press Escape and release. Drag Shielding and check that only Saria brightens.
4. Release an attack over an ally or empty ground. Check that the same turn remains available. Press **R** during a new drag and release over an enemy. Round 1 should remain fresh.
5. Play through enemy actions and lethal feedback. Check the last event finishes before the result appears. Restart during feedback to check that the launch encounter returns with full HP, starting SP and an empty log.

6. Inspect each dummy separately. Check 60/60 and 120/120 starting HP, then inspect the struck dummy after a hit. Watch Astgenne’s portrait lead Strike and Heavy Strike. Restart once inside a panel and once during a row change.

**Verification record**

- **Owner-reported.** Increment B passed the owner’s visual review after polish.
- **Automated for C.** Root clean install passed 65 tests. Client clean verify passed 17, including duplicate drops, stale releases after restart, ordered enemy and Ignite events and lethal outcomes.
- **Scripted desktop for C.** Both encounters ran at 1200 × 675 and resized to 1024 × 768. Checks covered shaky clicks, grey-skill explanations, background dismissal, legal frame colours, invalid drops, Escape, restart during a drag, transparent-margin picking, single execution, and Saria retaining First Aid over Ifrit.
- **Owner-reported after C.** C passed the owner’s playtest before the 15e change.
- **Automated for D.** The clean client build passed all 17 tests.
- **Scripted desktop for D.** In both encounters Angela exercised steady turn-owned controls, skill expansion, scrolling, enemy HP by instance, cancellation and a single First Aid drop, input lock through enemy feedback, and restart during inspection and row motion. After inspection, the opening attack produced the same event sequence as an untouched encounter with the same seed. The 3v2 run also covered the change to Astgenne and resized from 1200 × 675 to 1024 × 768.
- **Owner-reported for D.** The acting ally’s bottom row and click-to-inspect controls worked as intended.
- **Automated for D polish.** Client Maven verification passed 17 tests.
- **Scripted desktop for D polish.** Both encounters ran at 1200 × 675 and after resizing to 1024 × 768. Checks covered opposite-panel centering, clear-margin picking during movement, repeated clicks with First Aid expanded and scrolled, switching between the two dummies, interrupting a pan, selecting during the return, restart during motion and Ifrit retaining the acting row. At 1200 px, Saria spanned about 212–213 px and Training Enemy 240 px. At 1024 px they spanned about 181–182 px and 205 px. These widths use the artwork’s nontransparent bounds. These measurements precede the [shared ally zoom revision](15f-inspection-framing-and-camera-motion.md).
- **Owner-reported for E.** The combat-menu redesign passed manual playtesting. The redesign checkpoint is closed.

## Reproducible Calc review

From the project root, after installing the updated root jar, launch the seeded review encounter:

```powershell
.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java '-Dexec.args=--calc-review'
```

1. Inspect Saria. She starts at **60/140 HP and 0/5 Calc**. Both 300-HP dummies use the ordinary lowest-HP targeting rule.
2. Each round, use Ifrit’s Sword Swing on Training Enemy, Astgenne’s Strike on Light Training Enemy, and Saria’s First Aid on Ifrit. Saria stays the lowest-HP ally.
3. Training Enemy deals **3 damage**, then Saria gains 1 Calc. Light Training Enemy deals **0 damage**, then she gains another. Each increase has its own feedback step. Inspect Saria between rounds to see **2/5, 4/5, then 5/5**. The sixth attack still lands at the cap.
4. Press **R** at the cap or during a gain. Inspect Saria again for 0/5, round 1 and an empty log. The review encounter reopens with its original HP.

## Reproducible Ignite review

After installing the root jar, run from the repository root in PowerShell:

```powershell
.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java '-Dexec.args=--ignite-review'
```

In IntelliJ, use `--ignite-review` as the program argument to DesktopBattleMain. The isolated review factory gives Training Enemy 200 HP and resets seed 2 on each restart. Normal launch uses the standard 60 HP enemy and a fresh random stream.

1. Each round use **Sword Swing → Training Enemy**, then **First Aid → Ifrit**. The first Swing should move enemy HP from 200 to 178. A separate application message and five-tick counter should follow. The drop should produce one attack.
2. Watch the first Basic Attack move Ifrit from 100 to 90 while enemy HP holds at 178. Then the Ignite tick should move enemy HP from 178 to 174 and leave four ticks. Resize during playback to check that both bars keep their sequence.
3. Repeat the same choices. The first six rolls are 8, 72, 40, 67, 89 and 50 against 30%. Round-end enemy HP should be **174, 148, 122, 96, 70, 48**. In round five watch the last tick (74 to 70), then the separate expiration. Round six has only direct damage.
4. Restart during a moving tick bar. Expect round 1, enemy HP 200, all units at 1 SP, empty log and no Ignite. Repeat the first Swing to see the same application.

The owner reports that Ignite passed manual desktop review and behaved as intended.

## Review the static Ifrit image

This check uses the default encounter. The optional encounter adds Astgenne’s sketch and reuses the dummy sketch for the second enemy. The owner has tried the view with the new Astgenne asset and confirmed that it works.

1. The supplied Ifrit, Saria and dummy PNGs are in `gdx-battle/src/main/resources/art/characters/`. Replace the corresponding idle PNG to review a new sketch. The [art handoff](06-art-and-audio.md#static-ifrit-demo-for-the-playable-libgdx-client) gives export and anchor specifications.
2. From the project root run `.\mvnw.cmd -f gdx-battle/pom.xml clean compile exec:java`. Maven copies the PNG onto the client classpath. In IntelliJ, reload the desktop POM, rebuild the module so its resources are copied, then run DesktopBattleMain on its module classpath. Relaunch after replacing the file.
3. Check all three poses along the shared ground line. Resize wide and tall, then check proportions, active and target indicators, names, HP/SP and status text.
4. Use Sword Swing and watch Ifrit lunge and settle. On Saria's turn drop First Aid on transparent space inside Ifrit's card and check his name in the log. Watch Training Enemy hit Ifrit and check that she recoils and returns to the same resting position. Restart and check the pose again.
5. With the export absent the original labelled rectangle appears. An unreadable export also uses the rectangle and reports its path in the run console. After removing a previously copied export, use a clean build before checking the fallback.

The [combat-menu redesign](15-combat-menu-redesign.md) records the completed interaction design.
