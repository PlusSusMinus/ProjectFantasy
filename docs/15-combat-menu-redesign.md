# Combat menu redesign

**Checkpoint closed.** The owner reported that the redesign passed manual playtesting and verified increment E.

After the owner’s successful C playtest, the [acting controls and unit inspection](15e-active-turn-and-unit-inspection.md) decision revised the sketches. Follow the [roadmap](01-development-roadmap.md#combat-view-increments). For the build you can play today, use the [playable-client controls](14-libgdx-combat.md#controls).

## Reading the sketches together

1. [Base combat view](15a-base-combat-view.md). Allies stand on the left and enemies on the right, with a name and unnumbered HP/SP bars beneath each sprite. On HP loss, the main fill drops first and a darker fill catches up. At a presented party turn change the new actor’s portrait leads the skills into place in slot order.
2. [Skill details and targeting](15b-skill-details-and-targeting.md). Click an icon to read its name, cost, damage or effect information and description. Drag a usable skill to brighten all legal target frames. A valid drop confirms once for that target. Releasing elsewhere clears the preview and leaves the turn available. Only the acting character can use a skill.
3. [Character details](15c-character-details.md). Click an ally to zoom toward them, dim the surroundings and open the panel on the right. Keep the sprite, name and bars bright. The panel adds the portrait, numeric HP/SP, status, read-only skill descriptions and short lore reachable by scrolling.
4. [Enemy details](15d-enemy-details.md). Click an enemy for the same inspection, with its panel on the left. Identify each dummy by its battle instance so its name, HP, SP and conditions follow the clicked unit even though both use the same sprite. A skill drop consumes the release so it cannot also open inspection.

The owner confirmed D’s acting row and click-to-inspect controls. The [inspection framing and camera motion addendum](15f-inspection-framing-and-camera-motion.md) sets the close-up size, centers the opposite panel and defines repeat clicks, direct pans and an interruptible return to overview.

## Carry forward from the playable build

Increment A uses a provisional 1950 × 1000 letterboxed stage, unnumbered HP/SP bars and an HP-loss trail. Increment C uses the bottom row for inspection and drag-to-target input. Use full entity hit regions, including transparent margins, and keep drawing and picking aligned after resize or zoom. Distinguish the acting unit from a hovered unit and a chosen target.

Hover, inspection, zoom and bar animation belong to presentation. For a drag, use the acting unit’s available skills, shared costs and targeting rules. Submit the chosen instance ID through the controller’s revision-checked input path. Combat validates and resolves costs, damage, turn changes and outcomes. Drive the display from each event’s captured values so a heal is visible before a subsequent enemy hit and lethal feedback finishes before the result appears. Restart recreates the launch encounter and invalidates pending input, playback and queued enemy work. Clear any hover, drag, panel and trailing fill with it. [Architecture](04-architecture.md)

## Visual review criteria used for the redesign

| When | Decision for the owner | Proposed default for playtesting |
| --- | --- | --- |
| A · Visual review | How readable are the labels and bars at 1200 × 675 and 1024 × 768 in the provisional 1.95:1 frame? | Use the two reviewed sizes as reference points while deciding on a minimum. |
| D polish · Visual review | Do the close-ups feel comfortable when switching or dismissing? | Allies share Ifrit’s zoom and foot line. Enemies aim for 20% of playable width. Keep the full pose and labels visible. |

Use the [roadmap checks and asset list](01-development-roadmap.md#combat-view-increments) for A–E. Five-member parties, acquired or replaced skills and status icons inform spacing and slot order for later work. All artwork and audio come from the owner or human collaborators. [Art handoff](06-art-and-audio.md)
