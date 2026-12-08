# Development roadmap

The default encounter pairs Ifrit and Saria against Training Enemy (60 HP). The optional libGDX encounter adds Astgenne and Reinforced Training Enemy (120 HP). The owner verified increment E and closed the combat-menu redesign checkpoint. Saria’s Calc counter is playable and ready for review. Calcium Shield spending is the next increment. [Calc rules](03-combat-rules.md#sarias-calc-counter)

## Milestones

| Milestone | Deliverable | Exit gate |
| --- | --- | --- |
| M0: Foundation | IntelliJ project, rules glossary, package boundaries, build/test setup | Compile the starter and resolve the rules needed for the first action |
| M1: First battle | Ifrit and Saria versus the placeholder; one initial action each; HP, turn order, enemy action, result, restart | A complete battle can be played and restarted with clean state |
| M2: Core combat | Arts/physical/true damage, SP costs, target validation, healing, combat log | Invalid actions cannot consume resources; valid actions resolve predictably |
| M3: Character identities | Ifrit ignite and buffs; Saria counters and shields; then their multi-turn fourth actions | Both kits work under documented rules with interaction tests |
| M4: Combat checkpoint | Readable action/status UI, repeatable encounters, basic balance and usability | A playtester can understand and finish combat without developer explanation |
| M5: Floor sandbox | One handcrafted branching floor, run state, Hope/Ingots, recruitment, shop, safe house, encounter, a few items | Traverse a short route and save/reload between nodes using simulated battle outcomes |
| M6: First integration | Actual battles launched by nodes; HP/defeat carry-over; rewards and initial collectible modifiers | Complete a route with at least two battles and a recovery/reward decision |
| M7: Roguelike systems | Seeded generation, valid paths, Lucidity, Adventure Level, extra node types, bosses | Complete a standard run; generated floors satisfy route constraints |
| M8: Content expansion | Additional characters, advanced collectibles, optional floor, alternate endings, final assets | Meet an agreed release scope with regression and playtesting coverage |

Use both existing encounters for M4. The 3v2 encounter exercises five selectable cards and independent enemy feedback. The 2v1 encounter provides a simple first playthrough.

## Combat-view increments

These checks define the completed redesign. The [redesign index](15-combat-menu-redesign.md) records its gestures and design decisions.

| Step | Observable acceptance check | Human-made assets or content |
| --- | --- | --- |
| A · Base battlefield | In both 2v1 and 3v2, play a hit using the existing controls. Each sprite has its name and unnumbered HP/SP bars beneath it. Only the struck unit’s main HP fill drops on that hit, followed by its darker loss trail. | Reuse the supplied Ifrit, Saria, Astgenne and shared dummy PNGs. The provisional 1.95:1 frame uses a flat backdrop. |
| B · Portrait and skills | Keep the approved portrait-first entrance and slot order on presented turn changes. | Neutral faces or labelled placeholders and skill icons. |
| C · Skill details and targeting | Click Sword Swing to read it, then drag it in 3v2. Both living enemies brighten. Drop on Reinforced Training Enemy and observe one swing against that instance with no inspection panel opening. | Reuse B’s icons and the existing skill descriptions and costs. |
| D · Unit inspection | Click an ally, then inspect each dummy. Each focused sprite and its label stay bright against dim surroundings as the view zooms. The ally panel opens on the right and enemy panels on the left. Expand read-only skills without switching the actor. Check numeric HP/SP against the selected unit and scroll overflowing lore to its last line. | Reuse ally portraits. Supply enemy portrait artwork or approve a crop of the dummy. Supply short lore for each unit. |
| E · Full playtest | In both encounters, resize and cancel a drag, then complete a valid drop. Watch a heal and subsequent enemy attack separately, and the lethal event before the result. Restart during feedback and after victory. Verify fresh units, round 1 and no delayed action or lingering panel. | Reuse A–D assets. Record window sizes and owner observations. |

The larger milestone sequence remains M4 combat checkpoint, M5 standalone floor with simulated battles, then M6 integration.

## Why integration happens at M6

Complete one small version of each system, then connect them before producing all floors and collectibles. A tiny integrated run exposes HP persistence, reward duplication, modifier application, and defeat-handling problems early.

Retain a standalone combat sandbox throughout development. It should launch predefined encounters directly, bypassing the map.

## Later content order

After integration, a reasonable sequence is Ptilopsis (healing/stun), Magallan (summons), then Muelsyse (replacement and copying). Ferdinand requires inventory and equipment conversion; Silence's availability requires story progression. These are future proposals. Astgenne already has a playable physical kit. Her earlier aim/target-memory concept remains a separate, unapproved idea.

Stun, freeze, and necrotized can be added as isolated scenarios when needed. Their existence in the outline does not require forcing them into the placeholder enemy's first design.

## Work cadence

For each increment: select a small observable behaviour, record required rule decisions, implement it, verify it, update documentation, and play it. Use milestone gates rather than calendar estimates until team availability and implementation speed are known.
