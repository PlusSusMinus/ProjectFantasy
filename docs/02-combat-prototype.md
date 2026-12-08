# Combat prototype specification

The playable prototype covers Iterations 0–3, Ifrit's Ignite talent and Saria’s Calc counter. Console, Swing and libGDX share the standalone encounter.

## Confirmed scope

- The default encounter pairs Ifrit and Saria against Training Enemy. The optional libGDX two-enemy encounter adds Astgenne in the third party slot and Reinforced Training Enemy on the opposing side.
- Standalone battle scene or console prototype with a restart command.
- No collectibles, currencies, floors, equipment, recruitment, or progression.
- No AI-created visual or audio assets.

The first milestone is a complete loop with partial kits. Full kits arrive incrementally; do not implement all eight actions before the first playable battle.

## Historical first playable baseline (now implemented)

1. Create a fresh battle with Ifrit, Saria, and the placeholder enemy.
2. Display combatant names, HP, and whose turn it is.
3. On Ifrit's turn, allow Sword Swing against the enemy.
4. On Saria's turn, allow First Aid on a living ally, including herself under the accepted rule.
5. The enemy chooses a valid living ally to attack.
6. Remove defeated units from subsequent action opportunities.
7. Declare victory when the enemy is defeated; defeat when both allies are defeated.
8. Restart from fresh state, with no values carried over.

Use configurable test values, visibly labelled provisional. The initial actions remain free; SP and costs for Pyroclasm/Shielding are now implemented.

## Implementation order

| Increment | Ifrit | Saria | Shared capability |
| --- | --- | --- | --- |
| A | Sword Swing | First Aid | Single-target physical damage and healing |
| B | Pyroclasm | Shielding | Arts damage, self-targeted defence, SP cost validation |
| C | Ignite talent | Calc-counter talent | Trigger timing, damage categories, duration, stacking caps |
| D | Fire Boost | Calcium Shield | Ally/enemy/self targeting, modifiers, resource costs, one-hit shields |
| E | Scorched Earth | Calcification | Area effects, multi-turn modes, recurring effects, expiration |

## Character fidelity and open details

### Ifrit

- Sword Swing: physical damage to one enemy.
- Pyroclasm: Arts damage; the outline describes increased attack while no enemy is ignited. Decide whether this modifies this action's damage or Ifrit's lasting stats.
- Talent: attacks may ignite, with probability influenced by attack strength. Sword Swing and base Pyroclasm now implement the approved single-target chance. Area attacks remain deferred.
- Ignite: the outline's five turns are implemented as five affected-unit turn-end ticks. [Approved timing and refresh rules](03-combat-rules.md#ignite-approved-iteration-4-increment-2026-11-29)
- Fire Boost: can target an ally, herself, or an enemy. Specify whether allied ignition also causes damage, and how the buff/debuff interacts with condition slots.
- Scorched Earth: attacks all enemies, amplifies damage against ignited enemies, and causes escalating self-damage. Duration, activation cost, upkeep, and stopping rules are open.

### Saria

- Shielding: halve physical damage after DEF, rounded down, until the start of Saria's next turn. Arts is unaffected; cost 1 SP.
- First Aid: heal an ally, with stronger healing below 50% HP. Accepted: evaluate the threshold before healing and allow self-targeting.
- Saria starts at 0 Calc and gains 1 per direct enemy attack action that lands on her, including a fully blocked hit, up to 5. Multiple hits within a single action share one gain. [Calc rules](03-combat-rules.md#sarias-calc-counter)
- Calcium Shield: spend two Calc, shield herself and an ally, and reduce one enemy hit. Define whether self-targeting creates only one shield and when shields expire if unused.
- Calcification: three-turn mode, maximum Calc, stat increases, repeated group healing below 70% HP, and enemy RES reduction. Define whether Saria loses all action opportunities or only attacking actions, and when each effect ends.

### Astgenne

The two-enemy encounter uses Astgenne's provisional physical-attacker kit. Her stats are **110 HP, 32 ATK, 6 DEF, 25 Speed, 0 Arts ATK and 5 RES**. She acts between Ifrit and Saria. Her card displays the supplied static sketch and falls back to a labelled rectangle when the export is unavailable.

| Action | Cost | Effect on one living opponent |
| --- | --- | --- |
| Strike | 0 SP | One physical hit using 32 ATK. |
| Heavy Strike | 2 SP | One physical hit using 48 attack power (32 + 16). Subsequent attacks use base ATK again. |

Both use ordinary DEF, physical Shielding and accepted-action SP regeneration. Ignite rolls belong to Ifrit. Saria can use First Aid on Astgenne.

## Placeholder enemy

Use the content identifier `placeholder_enemy` and display name `Training Enemy`. Keep HP, ATK, DEF, RES, and speed configurable. Start with a single basic attack; choose the living player unit with lowest current HP, breaking ties by ascending instance ID. It has no special passive, drops, or story identity.

The representation can be text-only. A graphical placeholder must come from the user or a human artist.

## Combat checkpoint acceptance

- Both victory and defeat are reachable.
- All exposed actions display targets, cost, and effects accurately.
- Invalid targets/costs produce an explanation without partially changing battle state.
- One input triggers at most one action; animation or double-clicking cannot duplicate it.
- Effects expire at documented times and do not leak into restarted battles.
- The combat log explains damage, healing, costs, condition changes, and defeat.
- The same seed and player choices reproduce the same outcomes.






