# Architecture and extension boundaries

## Principles

Start as one Maven project with clear packages. Split into build modules only when actual dependencies justify it. Keep the domain usable without a graphical engine, file system, or run state.

`BattleState` owns HP, SP, Shielding, Ignite, and a battle-local random generator. It derives outcome from HP. `TurnScheduler` holds the frozen round order, cursor and round number. `ActionResult` preserves the direct action's damage, healing and target HP and carries an ordered list of immutable `CombatEvent` values. Each event identifies its affected unit and captures before/after roster values for presentation.

| Package | Owns | Must not own |
| --- | --- | --- |
| `app` | Startup and explicit dependency wiring | Damage formulas |
| `combat` | State, action validation/resolution, effects, turns, outcomes | UI widgets, currencies, disk I/O |
| `content` | Definitions and their validation/loading | Mutable battle state |
| `presentation` | Input mapping, views, log formatting, later animation/audio | Authoritative HP, costs, or turn rules |
| Future `run` | Map, inventory, recruitment, rewards, progression | Reimplementation of combat damage |
| Future `persistence` | Versioned snapshots and loading | Gameplay decisions |

Presentation calls combat application operations; combat does not call presentation widgets. The application entry point assembles concrete adapters. Engine-specific adapters remain outside combat rules.

## Broader design sketch (not exact current API)

- `CombatantDefinition`: stable content ID, base stats, available actions, passive definition.
- `CombatantState`: unique instance ID, current HP/SP, active conditions, temporary modifiers, named counters.
- `BattleState`: participants, current turn, ordered action processing, outcome.
- `ActionRequest`: acting instance, action ID, selected target IDs.
- `ActionResult`: accepted/rejected status, reason, and ordered domain events.
- A focused damage resolver and turn scheduler, extracted when their behaviour warrants separate responsibility.
- A battle-owned Java Random for Ignite. Enemy targeting is deterministic.

Prefer immutable definitions and values. Give authoritative mutable state one clear owner. Do not expose collections that presentation can mutate.

## Composable behaviour

An action may combine damage, healing, condition application, and stat modification. Add only effect kinds needed by the current character increment. Use a focused handler for genuinely special behaviour instead of forcing it into a universal script language.

For example, Fire Boost requires explicit target classification and an ordered combination of effects. It should not be implemented by UI code checking whether a display name is "Ifrit".

Counter effects use stable IDs and documented triggers. Saria can react to an attack-hit event while ignoring status damage. Preserve cause and damage category in events so that this distinction is reliable.

Do not create a subclass per character by default. A shared combatant model plus data and composed effects avoids inheriting unsupported behaviours.

## Determinism and presentation

Ignite already uses a seedable, battle-owned random source. Sort trigger processing and tie resolution explicitly. Do not use animation timing, wall-clock time, or unordered collection iteration for rules.

Resolve state changes once, then let the presentation consume events such as `DamageApplied`, `Healed`, `ConditionApplied`, and `UnitDefeated`. An animation may delay the next input, but it cannot reapply damage. Begin with a simple ordered result list; a global event bus is unnecessary.

## Later run integration contract

Design the boundary now; implement it at M6.

| Contract | Fields |
| --- | --- |
| Battle input | Encounter ID, party instance IDs and current HP, enemy definitions, accepted initial modifiers, seed |
| Battle output | Battle instance ID, outcome, final party HP/defeat state, explicitly persistent counters if adopted |

The run system awards currency/items and marks nodes complete. Apply a battle result once, keyed by its instance ID, to prevent duplicate rewards after retries or reloads. Temporary battle effects disappear unless a rule explicitly declares otherwise.

Later, item adapters convert appropriate item effects into combat modifiers or effect handlers. Combat does not need shop prices or rarity tables. Unusual items may require new extension points; avoid speculative interfaces for every imagined future item.

## Integration decisions to defer

- Whether defeated characters revive on the next floor and at what HP.
- Which resource/counter values persist between battles.
- Save timing, save-format versioning, and migration policy.
- Lucidity-to-enemy-strength formulas.
- Equipment slots and character-specific item conversion.

Keep these visible in the decision log without implementing them during the standalone prototype.


First Aid resolves in the existing validated execution path; Basic Attack shares physical resolution. EnemyPolicy returns requests without mutation. ConsoleApplication handles interactive allied selection. ActionResult now exposes actual healing and resulting target HP.

ConsoleApplication in presentation owns Reader/PrintWriter and a Supplier<BattleState>.
It reuses one EnemyPolicy and submits all choices through execute. Main only wires
these dependencies. The session loop is iterative; combat has no console imports.
This replaces the prior scripted allied choices in Main.

ActionId holds action names, descriptions, targeting and costs. Targeting is shared by domain validation and console filtering; no presentation damage or resource rules exist.

BattleState obtains a typed hit before spending SP. Its public constructor uses
Damage.forAttack to select physical ATK for Sword Swing and Basic Attack, or Arts ATK
for Pyroclasm. A package-private constructor lets a controlled encounter supply an
explicit true hit while exercising ordinary request validation and turn processing.
Damage.applyTo handles mitigation and Shielding feedback, then calls
CombatantState.takeDamage for the actual HP loss. BattleState retains responsibility
for action results, SP regeneration, defeat outcomes and scheduling.


Shielding uses one battle-owned boolean. `BattleState` expires it after actual scheduler advancement and records a separate expiration event. Reads remain pure.

The separate presentation.mockup package is a layout experiment with fixed sample display data. LayoutModel owns editable reference bounds and fit calculations; LayoutFiles handles versioned rectangle-only save/load with validation before mutation; LayoutMockupMain wires Swing on the EDT. It has no combat imports or gameplay bindings. See [layout mockup](10-battle-layout-mockup.md).

The playable Swing adapter lives in `presentation.battle`. BattleApplicationMain
wires the same fresh encounter factory used by the console. BattleView reads
combatant state, shared targeting metadata and the layout model's default guides.
BattleController owns the pending action, actor, target and display log. Every
refresh gives the controls and queued enemy task a new revision. Consuming or
canceling a selection, restarting, or closing invalidates earlier callbacks.
EnemyPolicy selects a request on the EDT and BattleState.execute resolves both
teams' requests. An enemy diagnostic stops further scheduling.

The independent `animation-demo` Maven project evaluates libGDX for desktop motion.
It owns its fixed sample scene and desktop dependencies. Its timeline has no
combat or presentation-adapter dependency.

The playable libGDX client in `gdx-battle` depends on the root Maven artifact
installed locally. Its controller is the same Java BattleController used by Swing.
In paced mode a successful execute captures a value-only request/result, round
and actor name. The domain has already advanced. A revision-checked presentation
completion displays the next event or, after the last event, releases the input lock and schedules any enemy request. Restart
invalidates the revision and clears feedback. Playback consumes elapsed seconds
on the render thread. Scene2D and its FitViewport share drawing and picking
coordinates. The stage, font and solid-colour drawing texture are disposed on exit.

## Combat menu redesign boundary

The [Combat menu redesign](15-combat-menu-redesign.md) covers the playable libGDX view. Keep hover, layout, and visual transitions in presentation. Use existing validated requests for confirmed actions and the controller’s captured event values during playback. Share coordinates between drawing and picking when cards move or the viewport resizes.
