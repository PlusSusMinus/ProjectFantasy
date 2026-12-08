# Decision log

## Confirmed project constraints

| ID | Decision | Origin |
| --- | --- | --- |
| C01 | Start with standalone combat | User request |
| C02 | Ifrit, Saria, and a placeholder enemy in the original default encounter | Initial scope; see I17 for the optional encounter |
| C03 | Exclude collectibles and other non-combat resources from the prototype | User request |
| C04 | Use readable, documented code following SOLID; support later roguelike systems | User request |
| C05 | All visual/audio assets are human-made | User request |
| C06 | Supply Markdown files and a directory usable in IntelliJ | Latest user request |

## Proposed implementation defaults

| ID | Proposal | Status / revisit point |
| --- | --- | --- |
| P01 | Keep existing Java 17, Maven and org.example; no graphics engine | Accepted for Iterations 0-1 after inspecting pom.xml and IntelliJ settings |
| P02 | Single project with package boundaries | Revisit if build-module isolation becomes useful |
| P03 | One action opportunity per unit per round; speed order frozen at round start | Accepted for the turn-scheduling increment; see I05 |
| P04 | Initial basic actions are free; add SP at M2 | Implemented; see I10-I12 |
| P05 | SP starts at one and gains one at owner-turn end | Superseded by precise accepted-action timing/cap in I12; passes do not regenerate |
| P06 | Shields, stat modifiers, and Calc counters are separate from two condition slots | Resolve before combined effects |
| P07 | Integrate a tiny floor before building all roguelike content | Proposed roadmap adjustment |

## Historical accepted increment decisions: 2026-11-09

- **I01 (user-authorized temporary mechanics):** Sword Swing is free, targets one
  living enemy, and deals `max(0, ATK - DEF)`. Clamp HP to zero/maximum; zero means
  defeated. Validate all inputs before mutation. Rejections return a readable reason.
  This does not decide final mitigation, SP costs, scheduling, or battle outcomes.
- **I02 (assistant-selected prototype balance):** Ifrit HP/ATK/DEF = 100/30/5;
  Saria = 140/20/12; Training Enemy = 60/15/8. Centralize in
  `ProvisionalCombatDefinitions`; revisit during battle-loop playtesting.
- **I03 (implementation choice):** Immutable definitions and battle-owned copied
  participant state, no character subclasses. Derive defeat from HP; report actual
  HP lost on overkill. Public HP views are live but have no mutation API.
- **I04 (foundation):** Preserve configured Java 17 and org.example. Add JUnit Jupiter
  5.11.4, Compiler Plugin 3.13.0 and Surefire 3.5.2. Use installed bundled Maven
  because Maven is absent from PATH. Main demonstrates one action without selecting
  the eventual interactive UI. No assets added.

Affected verification: `BattleStateTest`; rules: `03-combat-rules.md`; setup: README.
These decisions complete only Iterations 0-1, not all M1 rule decisions.

## Historical turn-scheduling increment: 2026-11-09

- **I05 (user-accepted prototype rules):** One opportunity per living unit per round;
  sort at round start by speed descending, stable instance ID ascending. Freeze the
  round order, skip defeated units, and rebuild for the next round. Only the active
  unit may act; accepted actions end turns, rejected requests change nothing.
- **I06 (assistant-selected balance):** Add nonnegative speed to definitions, provisionally
  Ifrit 30, Saria 20, Training Enemy 10. No mutable speed/modifier system yet.
- **I07 (user-requested development aid):** Expose `passTurnForDevelopment` separately
  from character actions. Validate completion, membership, life and ownership; passing
  changes only scheduling. Saria healing and enemy attack are still unimplemented.
- **I08 (completion):** Derive player victory/defeat from authoritative participant HP;
  stop turns when either team has no living units. For initially empty/both-dead inputs,
  choose DEFEAT as a documented implementation fallback. Simultaneous damaging effects
  remain future design. Completed battles have no active unit; no restart command yet.
- **I09 (implementation/verification):** BattleState owns HP and TurnScheduler owns only
  frozen round IDs, cursor and round number. Main scripts attacks/passes through round 3.
  Use `.\mvnw.cmd clean verify` for all builds; bundled Maven was only wrapper bootstrap
  history. The original nine tests remain, plus eleven turn tests (20 passing).

Affected: combat rules, architecture, README, backlog, BattleStateTest and TurnProgressionTest.
Iteration 2 is deliberately incomplete; no healing, enemy attack/AI, or interactive UI.

## Open questions by deadline

### Historical first-loop checklist (resolved except future simultaneous damage)

- Choose the first interactive adapter (console or graphical); Java/tooling is resolved.
- Turn/round and speed tie rules are resolved for this prototype (I05).
- Set temporary healing values; initial HP and physical damage are resolved for Iteration 1.
- Confirm Saria can heal herself and how enemy targeting works.
- Define future simultaneous-damage outcome handling; ordinary team defeat is implemented.

### Before full Ifrit/Saria mechanics

- Physical/Arts formulas and Shielding rounding are resolved in I12–I13. I14 covers true damage against current defences.
- SP cap/costs are resolved in I12-I13; separate action counters remain undecided.
- Define condition replacement, refresh, and cancellation.
- Decide Pyroclasm's conditional modifier and allied Fire Boost damage. I16 records the Ignite decision.
- Specify Calcium Shield hit consumption. The Calc gain decision is recorded in I19.
- Specify Scorched Earth upkeep/termination and Calcification action restrictions/duration.

### Before art production

- Choose pixel art or illustrated 2D, perspective, viewport, visible party cap, and animation approach.
- Validate proposed sprite sizes in the actual layout with rough human-made assets.

### Before run integration

- Resolve the outline's apparent conflict between run-long death and revival after a floor.
- Decide exactly what persists between battles.
- Reconcile node lists across the outlines and decide which document governs each rule.
- Define safe-house save behaviour and whether saving is allowed elsewhere.

## Decision record template

```text
ID:
Date:
Status: Proposed / Accepted / Superseded
Question:
Decision:
Reason:
Consequences:
Affected documents/tests:
```

An assistant-selected default is not automatically a user-confirmed requirement. Preserve that distinction when updating this log.


## Historical I10: First Aid and enemy attack (2026-11-11)

Accepted user prototype rules: free First Aid heals a living ally including self
for 12, or 24 strictly below 50% pre-heal HP. Exactly 50% uses 12; cap at maximum,
no revival; full-health healing consumes the turn. Named content constants hold
healing values. Report actual restoration/resulting HP. Training Enemy gets Basic
Attack using existing physical damage and validation. Availability remains per definition.
Enemy policy selects lowest-current-HP living party member, ascending ID ties,
and returns a request for normal execution. Allied demo choices remain in Main.
Development passes retained. No stats adjusted: demo terminates with round-3 victory.
Wrapper clean verify: 24 tests passed, preserving the preceding 20 tests.
Interactive input and restart remain unfinished. Earlier notes about missing healing
and enemy attacks describe historical increments and are superseded by this entry.

## I11: Interactive console and restart (2026-11-11)

User-authorized final Iteration 2 portion: ConsoleApplication owns menus, parsing,
output and an iterative session loop. Main wires Reader/PrintWriter, the existing
fresh-battle supplier and one reused EnemyPolicy. Menus use team and available
actions rather than character IDs. Target filtering is advisory; execute remains
authoritative, and its rejection is printed before re-reading the active turn.
Numbered choices, target cancellation (c), quit (q/quit), EOF and invalid input do
not mutate combat state. Missing/rejected enemy actions stop with a diagnostic.
No passes are exposed. Completion shows final party HP and offers replay or exit;
replay creates new state, never reuses participants or recursively calls main.

No balance, combat rules, Java or Maven changes. Wrapper verification: 33 tests
passed; piped-input Main session completed two victories with restart and exit.
Controlled-fixture defeat/restart is tested. No manual IntelliJ testing performed.
Iteration 2 complete; later iterations remain open. Corrected an accidentally
checked Calc-counter item: that feature has never been implemented.
Earlier scripted-demo and unfinished-restart descriptions are historical and
superseded by this entry.


## I12: SP and base Pyroclasm (2026-11-14, accepted temporary prototype)

Initial SP 1, maximum 3, regeneration 1 after each accepted normal action including
battle-ending actions. Validate everything, pay once before effects, regenerate
once after effects. Development passes do not regenerate. Restart restores SP.
Pyroclasm costs 2 and uses max(0, Arts ATK - RES), without ignite/conditional bonuses.
Arts ATK/RES: Ifrit 40/5, Saria 0/10, Training Enemy 0/10. Other actions stay free;
physical formula unchanged. ActionId and Targeting centralize metadata and legality.
Console remains interactive; enemy selection remains deterministic lowest HP/ID.
38 tests pass and the scripted console affordability sequence is verified.
True damage and Shielding remain open; this does not complete Iteration 3.

## I13: Shielding (2026-11-15, accepted temporary prototype)

Self-only, Saria-only availability, cost 1 SP. Apply normal payment/regeneration.
Halve every incoming physical hit after DEF with integer floor; Arts is unaffected.
One battle-owned boolean replaces rather than stacks. Explicit beginTurn expiration
runs on scheduler advancement, including round boundaries, never on read access.
Expiration is returned in the accepted operation's combat message. Fresh battles
clear protection. No general status/event framework or condition-slot decision.
42 tests passed, retaining existing coverage; controlled damage 3 -> 1 while
protected, then 3 after expiration. Zero remains zero; Arts still deals 30 in the
controlled fixture. Default enemy policy and encounter balance unchanged.
True damage keeps Iteration 3 partial. Ignite remains a later-iteration feature.

## Verification checkpoint: 2026-11-19

Documentation-only reconciliation against current source/tests: Iterations 0-2 are
complete; Iteration 3 remains partial for true damage. Mockup inspector fixes,
contained action slots, short labels and versioned layout save/load already exist
in LayoutMockupMain, LayoutModel and LayoutFiles. No new gameplay decision or
backlog completion is introduced. Fresh wrapper clean verify passed 47 tests
(0 failures/errors/skips). GUI appearance/dialog interactions were not verified.
Earlier counts and scripted-demo descriptions above remain historical evidence.
See [current handoff](11-context-handoff.md) for scope and next review criteria.

## I14: True damage (2026-11-22, accepted temporary prototype)

The source provides an explicit nonnegative integer. True damage ignores DEF, RES
and physical-only Shielding, leaves protection active and has no automatic stat scaling.
Zero resolves normally. Negative input rejects before payment or any battle mutation.
All three damage types share HP clamping, actual loss reporting and outcome processing.
Only a controlled test source produces true hits. This keeps the existing roster,
action costs and console menus intact. Interactions with future mechanics remain open.

## I15: Playable libGDX increment (2026-11-29)

The user tested the isolated demo and reported working controls, animations,
reset, resizing and shutdown. Movement felt smooth on their computer. This was
a qualitative review. libGDX 1.14.2 with LWJGL3 is the chosen framework for
this playable increment. A separate Maven client consumes the existing root jar.
Swing remains available. The shared controller gates interaction on presentation
completion, and BattleState remains the sole executor for both teams.

## I16 — Ignite (2026-11-29, owner-approved temporary rules)

Ifrit's Sword Swing and base Pyroclasm each roll once on a damaging direct hit that leaves the opponent alive. Use one percentage point per pre-mitigation attack stat, capped at 50%, and a battle-owned seeded integer roll from 0 through 99 strictly below that chance. Rejections and ineligible hits leave the random stream untouched.

Apply five affected-unit turn-end ticks of 4 true damage. Success refreshes to five, failure preserves the counter, and ticks neither stack nor change SP or Shielding. Check the direct action's outcome first. A lethal tick reports defeat and checks survival before scheduling. Restart clears status and playback. The graphical client shows action, application or refresh, tick, and expiration or defeat as distinct ordered events before exposing the next turn or outcome. [Detailed rules](03-combat-rules.md#ignite-approved-iteration-4-increment-2026-11-29)

## I17 — Optional encounter and combat menu priority (2026-12-06 reconciliation)

The optional libGDX encounter fields Ifrit, Saria and Astgenne against 60-HP and 120-HP training enemies. Astgenne has Strike, Heavy Strike and an integrated human-made static sketch. The owner confirmed the gameplay and later the in-game view with the new sketch.

The owner prioritized the [combat menu redesign](15-combat-menu-redesign.md) before Calc. The four sketches establish playable-character hover, click for skill details, valid drop to confirm once, and click for unit inspection. Ally panels appear on the right and enemy panels on the left. The index records remaining owner decisions by increment and labels proposed defaults.

## I18 — Turn-owned controls (2026-12-07)

After C passed the owner’s playtest, the owner assigned the bottom strip to the presented acting ally. Unit clicks inspect that instance and its skills. Only the acting strip casts. See [acting controls and unit inspection](15e-active-turn-and-unit-inspection.md).

## I19 — Redesign checkpoint and Saria’s Calc counter (2026-12-07)

The owner reported that the combat-menu redesign passed manual playtesting. Increment E is owner-verified and the redesign checkpoint is closed.

The owner approved 0 starting Calc, a cap of 5 and one gain per direct enemy attack action that lands on Saria, including zero-damage hits. Multiple hits within one action share that gain. Separate actions qualify independently. Status damage, healing, rejections and hits on other allies grant none. Combat records increases after the direct attack. Calcium Shield spending is next, following review of the counter. [Combat rules](03-combat-rules.md#sarias-calc-counter)
