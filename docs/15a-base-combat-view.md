# Base combat view

Sketch 1 of 4 for the [combat menu redesign](15-combat-menu-redesign.md). The owner’s reference drawing is `grafik(20261206-152505).webp`. The numbers below match the red callouts in that drawing.

## Composition

Use the black frame as the width-to-height reference for the battle view. Its drawn proportions are approximately 1.95:1; the exact production dimensions are open. The red outlines and numbered circles identify which elements belong together. They are annotations for reading the sketch.

| Callout | Region | Placement and contents |
| --- | --- | --- |
| 1 | Player party | Place transparent character sprites on the left. Directly beneath each sprite, group its name, HP bar and SP bar. Support the current three-character party and the smaller existing encounter. Allow room for a future party capacity of five when roguelike progression introduces it. |
| 2 | Enemies | Place transparent enemy sprites on the right. Give each enemy the same name-and-bars treatment as a party member. The illustrated formation is a layout reference; use the roster of the encounter being played. |
| 3 | Character portrait | Reserve the lower-left area for the face of the playable character under the pointer. Choose the expression from that character’s HP. |
| 4 | Skill row | Place the inspected character’s skill icons in a horizontal row immediately to the right of the portrait. Align them along the bottom of the view. |
| 5 | Background | Fill the entire framed combat view behind the entities, labels, portrait and skill row. |

## Bars beneath each entity

Show HP and SP as bars without numeric values on the entity label. When HP decreases, the main fill drops first. A darker shade of the same colour lingers at the previous level, then smoothly catches up to the new value. The lag makes the loss visible even when the player is watching another combatant. Drive the animation from the HP change currently being presented so a later hit cannot appear during an earlier heal.

## Portrait on character hover

Hovering over a playable entity shows that character’s portrait in region 3. The sketch specifies four HP reference points:

| HP | Portrait |
| --- | --- |
| 100% | Full |
| 70% | Serious |
| 40% | Injured |
| 10% | Weak |

Use human-created portrait artwork for these expressions. The exact ranges between the reference points and the portrait behaviour at defeat still need a decision.

## Skill reveal, order and hover

1. Hovering over a playable character reveals their skill row. Each icon slides **up from below** into its own slot. The leftmost icon enters first, followed by the others in order.
2. Display skills in acquisition order. A replacement inherits its predecessor’s slot. For example, replacing skill 1 makes the replacement the first icon to appear. A newly acquired fifth skill appends at the right and appears last. This defines the display behaviour for future progression.
3. Usable skills use their regular colours. Unusable skills appear greyed out.
4. When the pointer hovers over a skill, smoothly enlarge that icon and shift the neighbouring icons slightly outward to make room.

## Review examples

- In the 3v2 encounter, each unit’s name and both bars can be matched to its sprite. After a hit, the target’s main HP fill drops before the darker trailing fill.
- Hover over two different party members in turn. The portrait and skill row should both correspond to the same inspected character. Hover previews must not spend SP or advance combat.
- With a sample skill row, replace the first skill and append a fifth. The replacement still enters first and the addition enters last. Hover the middle icon to check that the icons on its left and right move outward.

## Details to reconcile with the remaining sketches

- Which portrait and skill row appear before the first hover? What keeps the row available while the pointer travels from a character to their skills? How does inspection interact with the active turn and a confirmed selection?
- Should SP loss use the same trailing fill as HP loss? How should gains animate?
- Which HP ranges select each expression, and how should an unavailable skill respond to hover?
- How should the framed view fit wide and tall windows, and how should five allies or a longer skill row fit at the smallest supported size?

Until the designs settle these details, use the existing combat rules and ordered playback as the baseline. All visual and audio assets are human-made.
