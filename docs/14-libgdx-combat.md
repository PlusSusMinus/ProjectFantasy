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

Astgenne's third-slot sketch uses the same ground alignment and motion as the other party cards. To review a replacement, rebuild and launch with `--two-enemies`, watch her lunge on Strike, then use Saria's First Aid and click the transparent lower-left margin inside Astgenne's card. Her selection border and name should identify her. [Export specifications](06-art-and-audio.md#astgenne-in-the-three-versus-two-encounter)

**Short desktop check**

1. Resize the window. Have Ifrit use Sword Swing on the **original** enemy each round to isolate Astgenne's damage on the **reinforced** one.
2. Heavy Strike starts disabled at 1 SP. Use Strike on the reinforced enemy and expect 96/120 HP and 2 SP. On Saria's turn choose First Aid and click near the corner of Astgenne's rectangle. Confirm the selected name and watch the enemies act.
3. Use Heavy Strike on the same enemy next round (56/120 HP, 1 SP), then Strike in round three (32/120 HP, 2 SP). Confirm that only the selected dummy recoils. Restart during feedback or use Play again after victory to restore all five units.

**Verification.** The owner reported that the earlier two-enemy increment passed desktop review. For the Astgenne increment, root install and playable-client verification passed 65 and 15 tests, respectively. A scripted libGDX rendering check inspected the five cards at 1200 × 675 and after resizing to 1024 × 768, including target selection, the reinforced enemy's recoil and First Aid selection on Astgenne.

## Controls

Read the round and acting name at the top. Each card shows team, HP, SP and active
Shielding. On a party turn, click an affordable action, click a card labelled
**Valid target**, check **Selected target**, then click **Confirm**. Shielding
requires clicking Saria. **Cancel** or **Escape** clears a pending choice.
Buttons show the descriptions and SP costs, including an insufficient-SP reason.

Each event in an accepted action displays for 0.75 seconds. Attacks move toward
their targets and trigger a short recoil. HP bars ease to the resolved values.
EnemyPolicy automatically selects enemy attacks. The three most recent messages
stay in the log, including rejection and expiration feedback. After the last hit
finishes, the header shows victory or defeat and the roster shows final HP.
**Restart** (or **Play again**) creates a new encounter. **Exit** or closing the
window ends the desktop session.

## Manual desktop checks

**User-reported review.** The owner manually verified resizing, target selection,
duplicate-confirm prevention, action sequencing, restart and exit in the playable
libGDX client. The fixed 1920 × 1080 layout scales proportionally with
letterboxing. Text becomes harder to read in small windows. A minimum readable
size has yet to be established.

The owner specifically confirmed that check 7 (restart during a moving HP bar)
and check 8 (closing the application) worked as intended. Both appear in step 4
of the grouped checklist below. Exact attack HP transitions and individual
animation timing cues still await desktop confirmation.

1. Resize wide and tall. Check that Pyroclasm starts disabled and targets can
   be clicked at their visible positions. Click an action and target, then Escape.
2. Confirm Sword Swing twice rapidly. Check for one lunge, one enemy recoil,
   and a smooth HP transition from 60 to 38. Confirm self-targeted Shielding.
   Its feedback should finish before Training Enemy takes its turn.
3. Cast Pyroclasm and heal Ifrit. Check Shielding expiration in the log. Ignite can finish the enemy at its turn end. If it survives, finish with Sword Swing. The final feedback should finish before victory.
4. Play again. Restart during a moving HP bar, then wait. Check round 1, full HP,
   initial SP, an empty log and no leftover motion. Close the window.

## Reproducible Ignite review

After installing the root jar, run from the repository root in PowerShell:

```powershell
.\mvnw.cmd -f gdx-battle/pom.xml compile exec:java '-Dexec.args=--ignite-review'
```

In IntelliJ, use `--ignite-review` as the program argument to DesktopBattleMain. The isolated review factory gives Training Enemy 200 HP and resets seed 2 on each restart. Normal launch uses the standard 60 HP enemy and a fresh random stream.

1. Each round use **Sword Swing → Training Enemy**, then **First Aid → Ifrit**. The first Swing should move enemy HP from 200 to 178. A separate application message and five-tick counter should follow. Double-confirm should still produce one attack.
2. Watch the first Basic Attack move Ifrit from 100 to 90 while enemy HP holds at 178. Then the Ignite tick should move enemy HP from 178 to 174 and leave four ticks. Resize during playback to check that both bars keep their sequence.
3. Repeat the same choices. The first six rolls are 8, 72, 40, 67, 89 and 50 against 30%. Round-end enemy HP should be **174, 148, 122, 96, 70, 48**. In round five watch the last tick (74 to 70), then the separate expiration. Round six has only direct damage.
4. Restart during a moving tick bar. Expect round 1, enemy HP 200, all units at 1 SP, empty log and no Ignite. Repeat the first Swing to see the same application.

The owner reports that Ignite passed manual desktop review and behaved as intended.

## Review the static Ifrit image

This check uses the default encounter. The optional encounter adds Astgenne’s sketch and reuses the dummy sketch for the second enemy. The owner has tried the view with the new Astgenne asset and confirmed that it works.

1. The supplied Ifrit, Saria and dummy PNGs are in `gdx-battle/src/main/resources/art/characters/`. Replace the corresponding idle PNG to review a new sketch. The [art handoff](06-art-and-audio.md#static-ifrit-demo-for-the-playable-libgdx-client) gives export and anchor specifications.
2. From the project root run `.\mvnw.cmd -f gdx-battle/pom.xml clean compile exec:java`. Maven copies the PNG onto the client classpath. In IntelliJ, reload the desktop POM, rebuild the module so its resources are copied, then run DesktopBattleMain on its module classpath. Relaunch after replacing the file.
3. Check all three poses along the shared ground line. Resize wide and tall, then check proportions, active and target indicators, names, HP/SP and status text.
4. Use Sword Swing and watch Ifrit lunge and settle. On Saria's turn choose First Aid and click transparent space inside Ifrit's card. Confirm the selection. Watch Training Enemy hit Ifrit and check that she recoils and returns to the same resting position. Restart and check the pose again.
5. With the export absent the original labelled rectangle appears. An unreadable export also uses the rectangle and reports its path in the run console. After removing a previously copied export, use a clean build before checking the fallback.

The [Combat menu redesign](15-combat-menu-redesign.md) tracks the upcoming revision. The controls above describe the current build.
