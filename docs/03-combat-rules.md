# Combat rules and decision checklist

Iterations 0–3, Ifrit's Ignite talent and Saria's Calc counter are implemented. The dated sections preserve the decisions for each increment.

## Implemented temporary rules (Iterations 0-1)

- Physical damage is `max(0, ATK - DEF)` using nonnegative integer stats.
- HP is clamped to `[0, maximum HP]`, including initial state. Maximum HP is positive.
- Zero HP means defeated immediately; no separate defeat flag can drift from HP.
- Sword Swing is free and selects exactly one living opposing battle participant.
- Validate actor membership, living actor, available action, and target membership,
  opposing team and living state before any mutation. Null/missing IDs, null requests,
  unavailable actions, self/allied targets, and defeated targets are rejected with a reason.
- Damage/healing changes target HP and actor SP; Shielding also changes defensive state and turn-start expiration can clear it. Accepted operations advance scheduling. Result damage is actual HP lost (capped by remaining HP),
  and feedback reports target defeat. Zero damage is a valid action.
- Only the active unit may act. Duplicate-request tracking remains deferred.
- Definitions are immutable; battle constructors copy participant state. Public roster
  access is unmodifiable, with read-only live HP views. Combat is single-threaded.

Default-encounter values are listed below. For Astgenne and the additional 120-HP enemy, see the [character specification](02-combat-prototype.md#astgenne) and [two-enemy encounter](14-libgdx-combat.md#two-enemy-encounter). Temporary values live in `org.example.content.ProvisionalCombatDefinitions`:

| Combatant | Maximum HP | ATK | DEF | Speed | Implemented actions |
| --- | --- | --- | --- | --- | --- |
| Ifrit | 100 | 30 | 5 | 30 | Sword Swing, Pyroclasm |
| Saria | 140 | 20 | 12 | 20 | First Aid, Shielding |
| Training Enemy | 60 | 15 | 8 | 10 | Basic Attack |

These assistant-selected balance values exercise the user-authorized prototype rules.
Arts ATK and RES are implemented; other unused stats remain deferred. No status, duration,
stacking, resource cost, or passive effect applies to Sword Swing in this increment.

## Accepted turn model (Iteration 2, scheduling portion only)

- A turn is one combatant's opportunity to act. Each round gives each living unit
  one opportunity, unless defeated before its scheduled turn or the battle ends.
- At round start, sort living participants by descending nonnegative integer speed,
  then ascending stable instance ID (Java String natural, case-sensitive order).
- Freeze that order for the round. Skip defeated scheduled units, and rebuild the
  living order when starting the next round. Speed is immutable for now; no speed
  modifiers are implemented.
- Only the active living participant may submit an action. A successfully resolved
  action ends the turn, including an action dealing zero damage. Rejections change
  neither participant state nor round, active unit, or outcome.
- `passTurnForDevelopment(actorId)` is an explicit temporary development aid, not an
  ActionId or character ability. It requires a living active actor and an ongoing
  battle, has no target/cost/effect, and advances exactly one turn without changing HP.
- Check team survival at initialization and after each accepted operation. No living
  enemies means VICTORY; no living party means DEFEAT. Stop scheduling immediately
  and reject all subsequent actions and passes. Outcome is derived from existing HP.
- For initially empty or both-defeated inputs, DEFEAT takes priority (implementation
  fallback, not a finalized simultaneous-damage rule; such damage is not implemented).
- Rounds begin at 1; initially completed battles remain at round 0. Completion retains
  the last round number and exposes no active combatant.

## Future timing mechanics

Every duration must state its clock: owner-turn start/end, round start/end, next incoming hit, or battle end. Avoid a field called only `duration` with no timing semantics.

Proposed turn processing: start-of-turn effects; defeat check; action eligibility; choice and validation; atomic action resolution; resulting triggers/defeat checks; end-of-turn effects and duration updates; final outcome check. Define exactly when newly applied effects start counting so a one-turn buff does not vanish immediately.

## Ignite (approved Iteration 4 increment, 2026-11-29)

- Only the Ifrit content identity rolls, once after Sword Swing or base Pyroclasm directly removes HP from a surviving opponent. Rejections, zero damage, lethal hits, other actions and status ticks consume zero rolls.
- Provisional chance is one percentage point per point of pre-mitigation ATK (Sword Swing) or Arts ATK (Pyroclasm), capped at 50%. A battle-owned Java Random draws nextInt(100). A roll strictly below the chance succeeds. A supplied seed and identical choices replay the sequence. Normal battles start a fresh stream.
- Application gives the target five ticks. Successful reapplication resets the count to five. Failure preserves it. Application and refresh cause no immediate damage. There is one Ignite per target.
- A tick deals 4 true damage, clamped to remaining HP, bypassing DEF, RES and Shielding. Ignite costs and regenerates zero SP. Direct actions keep their usual SP payment and regeneration.
- Check outcome after the direct action. If both sides survive, tick at the end of the affected living unit's turn, including a development pass. The first tick occurs at its next turn end after application. Its fifth tick deals damage and then expires. Invalid input and other units' turns never advance the counter.
- Defeat clears the target's Ignite. After lethal tick damage, report defeat and immediately check team survival before scheduler advancement. Stop if a side is gone. A direct action ending the encounter skips the pending tick. Restart clears every counter and pending presentation step.
- Combat records immutable, ordered before/after values. Present the direct action first, then application or refresh. At the affected turn end show the damage separately, then expiration or defeat when due. The paced client releases input or displays the outcome after the final step. Numeric defaults live in [ProvisionalCombatDefinitions](../src/main/java/org/example/content/ProvisionalCombatDefinitions.java).

## Saria’s Calc counter

Each Saria battle instance starts at 0 Calc and can hold up to 5. When a validated direct enemy attack lands on her, she gains 1 Calc even if mitigation reduces HP loss to zero. A single attack action grants at most 1 across all its hits on her. Two separate attacks can each grant 1, including two enemies acting in the same round. Ignite ticks, healing, rejected requests and attacks on other allies leave her count alone.

Resolve the direct attack and record its HP result first. If the count rises, record a separate Calc gain with its before and after counts before subsequent turn-end events. At 5 the next hit still resolves and produces only its usual feedback. Saria’s inspection panel shows the current count. Restart restores 0. [Controlled playable encounter](14-libgdx-combat.md#reproducible-calc-review)

All implemented attacks are single-hit. The gain is evaluated once per resolved attack action. A future multi-hit skill needs a regression test that lands several hits on Saria within one action. Calcium Shield spending belongs to the next increment.

## Stats and damage

| Value | Meaning |
| --- | --- |
| HP / maximum HP | Current and maximum health |
| ATK | Physical attack strength |
| Arts ATK | Arts attack strength |
| DEF | Physical mitigation |
| RES | Arts mitigation |
| Speed | Initiative ordering |
| SP | Combat skill resource |

**True damage (accepted 2026-11-22).** The source supplies a nonnegative integer, independently of ATK and Arts ATK. DEF, RES and active Shielding have no effect on this amount. A true hit leaves Shielding in place for later physical hits until its usual expiration. Zero is valid. A negative amount rejects the action before HP, SP, Shielding, turn position or outcome can change. All damage types report actual HP lost, bounded by remaining HP, and use the same defeat and battle-completion rules. Ignite supplies true damage in playable encounters.

Current physical/Arts flat mitigation, zero minimum damage and Shielding rounding are accepted below. Future modifiers remain open. Keep formulas in combat and balance values in definitions.

Proposed invariants: current HP stays between zero and maximum HP; healing cannot revive by default; counters cannot become negative; base stats are not permanently changed by temporary modifiers.

## Actions and targeting

Each action declares a stable ID, display name, description, targeting rule, resource costs, and ordered effects. Talent triggers are separate from selectable actions.

Validate the acting unit, action availability, targets, and all costs before mutation. Rejected actions spend nothing. Resolve a valid action once; emit ordered events for presentation afterward. The UI may preview legality, but the domain is authoritative.

Define target types explicitly: self, one ally, one enemy, all allies, all enemies. State whether a rule includes self or defeated units. Proposed: only living units are legal unless an ability explicitly permits otherwise.

## SP and action counters

SP timing, cap and current costs are accepted below. Behaviour while stunned remains deferred.

Current prototype: start at 1, cap at 3, and gain 1 after accepted normal actions; costs are defined per action.

Action counters are separately mentioned in the source material. Do not treat them as SP. Their existence, limits, recovery, and persistence need a separate decision. Defer them unless required for the accepted Ifrit/Saria kits.

## Conditions and modifiers

The outline proposes one positive and one negative condition slot. Decide how that rule applies before implementing Fire Boost and shields.

Proposed model: designated conditions occupy those slots; stat modifiers, shields, and named character counters are separate capabilities. This interpretation requires acceptance because it permits effects outside the two slots.

For each condition define: polarity, replacement/refresh policy, stacking policy, duration clock, application timing, removal timing, and cancellation pairs. Do not implement universal positive/negative cancellation.

Later conditions: stun prevents acting and changes DEF; necrotized drains SP then HP; freeze reduces speed and eventually prevents acting while increasing DEF. Exact values, interaction order, and slot rules remain open. They are not required for the first basic battle.

## Defeat and battle completion

Current Sword Swing applies defeat and checks completion before scheduling another turn. Future multi-effect actions need the following additional decisions: Check for battle completion after the current action's required effects and triggers finish, with an explicit policy for simultaneous defeat. Never let container iteration order decide the winner.

Open questions include simultaneous party/enemy defeat, lethal self-damage costs, multi-hit targeting after a target dies and interactions with future shields.

Restart creates fresh HP, SP, scheduling and random state and clears Shielding, Ignite and Calc.


## First Aid and Basic Attack increment (accepted 2026-11-11)

First Aid is free and available only to Saria in the production roster. It targets
one living ally, including herself. Restore 12 HP, doubled to 24 only when target
HP is strictly below half maximum before healing; exactly half receives 12.
Values are named constants in ProvisionalCombatDefinitions. Compare with long
arithmetic to avoid overflow and handle odd maximum HP correctly. Cap restoration
at maximum HP; never revive. Full-health healing is valid, restores zero, and ends
the turn. Enemy, missing, defeated, unavailable-action and out-of-turn requests
are rejected without HP or scheduling changes. ActionResult reports actual healing
and resultingHp separately from damage; resultingHp is null for rejections/passes.

Training Enemy alone has Basic Attack in the production roster. It uses the same
physical damage path as Sword Swing and requires one living opponent. All actions
validate availability and ownership before mutation and use existing defeat handling.
EnemyPolicy selects a request only: lowest current HP living player unit, ascending
instance ID for ties. The caller submits it through BattleState.execute. No policy
mutates HP. Party choices use interactive console menus and restart creates a new battle.


## Console interaction and restart (2026-11-11)

Party choices now come from numbered console action/target menus. Target filtering
never replaces execute validation. Cancellation, invalid input and quit do not
consume turns. Quit/EOF end the session without assigning a battle outcome.
Enemy selection is unchanged; an unavailable/rejected enemy action stops the session
with a diagnostic rather than passing. Development passes are not player abilities.
After completion, replay calls the existing newBattle factory, resetting HP,
outcome, round and turn state. Interactive input and restart are now implemented.


## Accepted temporary SP and base Pyroclasm rules (2026-11-14)

Every fresh battle starts all units at 1 SP, maximum 3. Validate ownership,
availability, shared targeting and sufficient SP before any mutation. Pay the cost,
resolve the effect, then regenerate 1 SP capped at 3, even after a lethal action.
Invalid requests, menu navigation, cancellation and quit change nothing. Development
passes advance scheduling only and do not regenerate. Restart restores initial SP.
Initial/max/regeneration constants live in ProvisionalCombatDefinitions; ActionId
holds readable names, descriptions, targeting and provisional costs. Targeting has
living ally (including self), living opponent and self; both console and execute
use the same predicate, with execute enforcing battle membership and validation.

Sword Swing, First Aid and Basic Attack cost 0. Pyroclasm costs 2, is available to
Ifrit, targets one living opponent, and applies max(0, Arts ATK - RES). Physical
attacks retain max(0, ATK - DEF). Arts ignores DEF; physical ignores RES. Report
actual HP lost, capped by remaining HP. Iteration 4 adds the separate Ignite talent roll after the direct hit. The conditional bonus remains deferred.

| Unit | Arts ATK | RES |
| --- | --- | --- |
| Ifrit | 40 | 5 |
| Saria | 0 | 10 |
| Training Enemy | 0 | 10 |

All stats are nonnegative integers. General status effects and separate action-use counters remain deferred.


## Accepted temporary Shielding rules (2026-11-15)

Saria's Shielding costs 1 SP and targets only the acting combatant through shared
SELF targeting. Validate availability, ownership, self-target and SP before mutation.
Activate a single battle-owned boolean effect, then use ordinary SP regeneration
and turn advancement. Reapplication replaces protection; it never stacks.

For every incoming physical hit while active, apply
`floor(max(0, ATK - DEF) / SHIELDING_DAMAGE_DIVISOR)`, with divisor 2 in provisional
configuration. Arts damage is unchanged. Protection is not consumed by a hit.
Expire explicitly at the start of the protected unit's next turn, after scheduler
advancement (including round changes), before action selection. State/menu reads
never expire effects. The preceding accepted action/pass result includes expiration
feedback, so the console logs it without owning state. Rejected requests do not
advance lifecycle or change HP, SP, protection, turn position or outcome.

New battles start without Shielding, even when initialized from existing participant
HP. This is a temporary defensive effect, not Calcium Shield or a decision about
positive/negative condition slots. Ignite belongs to Iteration 4.


