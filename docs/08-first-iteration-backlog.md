# First iteration backlog

Iterations 0–3 are complete. The console exposes five production actions. Controlled encounters also verify true damage and defeat. Victory and repeated fresh-state restart are covered.

## Iteration 0: Verify the foundation

- [x] Inspect existing Maven/IntelliJ Java 17 configuration, build with bundled Maven, and run `Main` from the command line.
- [x] Confirm the existing language/tooling choice (Java 17, Maven, org.example).
- [x] Record accepted temporary rules required for Iteration 1 in the decision log; remaining M1 decisions stay open.
- [x] Add a test framework and one meaningful test alongside the first implemented rule.

Acceptance: a new contributor can follow the README and explain what is implemented versus planned.

## Iteration 1: HP and one action

- [x] Add combatant definitions and independent per-battle state.
- [x] Define temporary Ifrit, Saria, and placeholder-enemy stats.
- [x] Implement Sword Swing against a legal enemy target.
- [x] Implement defeat and HP bounds.
- [x] Test invalid targets and defeated actors without state mutation.

Acceptance: an explicit action request changes only the intended state and produces a readable result.

## Iteration 2: Complete battle loop

- [x] Implement agreed turn order and advancement, ownership validation, and defeated-unit skipping.
- [x] Add a temporary development pass and scripted round demonstration.
- [x] Stop scheduling and report player victory/defeat when a team has no living units.
- [x] Add Saria's First Aid, including threshold and maximum-HP handling.
- [x] Add one placeholder-enemy attack and legal target selection.
- [x] Add a simple input/view adapter for action selection and the combat log.
- [x] Complete console victory/defeat flows and repeated fresh-battle restart.

Acceptance: Ifrit and Saria can win or lose a battle, and restart clears all state. A console is sufficient if accepted; it is not a substitute for the later graphical UI.

## Iteration 3: Core combat resources

- [x] Implement prototype physical and Arts damage rules.
- [x] Implement true damage rules through the shared combat hit path (controlled source).
- [x] Add SP regeneration, limits, and action-cost validation.
- [x] Add Pyroclasm's base Arts action.
- [x] Add Saria's Shielding with self-targeting and start-of-next-turn expiration.
- [x] Show costs and rejection reasons to the player.

Acceptance: insufficient resources or illegal targets spend nothing; valid actions spend their cost once.

## Presentation integration milestone after Iteration 3

- [x] Play the existing encounter through a separate Swing entry point using the default layout.
- [x] Select an action and target, cancel or confirm, and display authoritative results and effects.
- [x] Run one enemy request per turn, stop at completion, and replay with fresh state.
- [x] Exercise button wiring, controlled defeat, replay and stale callbacks in automated tests.

Desktop readability and mouse interaction remain open for manual review in the
[graphical battle guide](12-graphical-battle.md).

## Playable libGDX presentation increment

- [x] Share the existing combat jar and controller across desktop clients.
- [x] Sequence structured action feedback, enemy turns, terminal results and fresh restart.
- [x] Review native gameplay. The owner verified resizing, target selection, duplicate-confirm prevention, action sequencing, restart and exit. The guide records the scope of this report and the remaining individual checks. [Desktop checklist](14-libgdx-combat.md#manual-desktop-checks)

## Combat menu redesign — checkpoint closed

- [x] Reconcile the four sketch guides in the [redesign index](15-combat-menu-redesign.md).
- [x] A. Arrange the base battlefield and add per-unit labels, HP/SP bars and HP-loss trails for both encounters.
- [x] B. Preview a living ally with a portrait and animated skills in slot order. The owner reported that B passed visual review after polish. [Verification record](14-libgdx-combat.md#manual-desktop-checks)
- [x] C. Click to inspect any skill. Drag an available skill to highlight legal targets and submit once on a valid drop. The owner confirmed C passed.
- [x] D. Keep the bottom row on the presented actor. Inspect allies and enemies with zoom and scrollable side panels, including read-only skills. See [acting controls and unit inspection](15e-active-turn-and-unit-inspection.md).
- [x] D polish. The owner confirmed the acting row and click-to-inspect controls. Frame the visible figure beside a centered panel, preserve the view on same-instance clicks, pan directly on a switch and ease back to overview on dismissal. [Framing decision](15f-inspection-framing-and-camera-motion.md)
- [x] E. The owner reported that the combat-menu redesign passed manual playtesting. This closes the redesign checkpoint. [Acceptance checks and assets](01-development-roadmap.md#combat-view-increments)

## Iteration 4: Status and character counters

- [x] Implement Ignite application, refresh, affected-unit turn-end damage, expiration and lethal ticks.
- [x] Add Ifrit's strength-based ignition chance with battle-owned seeded randomness.
- [x] Add Saria’s battle-owned Calc counter, capped at 5. Each qualifying enemy attack action grants once, including a zero-damage hit.
- [x] Show Ignite and its remaining ticks with ordered graphical feedback.
- [x] Show each gain after its attack, expose the count in Saria’s inspection panel and reset it on restart. The controlled encounter covers two enemy actions in one round. The multi-hit case awaits a playable multi-hit skill.

Acceptance: identical seed and choices reproduce outcomes; status damage does not incorrectly grant Calc.

## Iteration 5: Combined effects

- [ ] Complete Pyroclasm's accepted conditional behaviour.
- [ ] Implement Fire Boost for each target relationship.
- [ ] Implement Calcium Shield and its Calc cost.
- [ ] Verify condition-slot, modifier-expiration, and shield-consumption interactions.

Acceptance: all three target relationships behave as documented; temporary effects leave base stats unchanged.

## Iteration 6: Multi-turn abilities and checkpoint

- [ ] Implement Scorched Earth under an accepted upkeep/termination rule.
- [ ] Implement Calcification under an accepted duration/action-lock rule.
- [ ] Playtest readability and choices in both the default 2v1 and optional 3v2 encounters.
- [ ] Document known limitations and any balance changes.

Acceptance: the M4 gate in [the roadmap](01-development-roadmap.md) is satisfied. No extra character, floor, or collectible is required to finish this prototype.





