# Base combat view

Sketch 1 of 4 for the [combat menu redesign](15-combat-menu-redesign.md). The owner’s reference drawing is `grafik(20261206-152505).webp`. The numbers below match the red callouts in that drawing.

## Composition

Use the black frame as the width-to-height reference for the battle view. Increment A uses a provisional 1950 × 1000 frame with proportional scaling, letterboxing and a flat backdrop. Increment B fills the lower-left strip with the portrait and skill preview. The red outlines and numbered circles identify which elements belong together. They are annotations for reading the sketch.

| Callout | Region | Placement and contents |
| --- | --- | --- |
| 1 | Player party | Place transparent character sprites on the left. Directly beneath each sprite, group its name, HP bar and SP bar. Support the current three-character party and the smaller existing encounter. Allow room for a future party capacity of five when roguelike progression introduces it. |
| 2 | Enemies | Place transparent enemy sprites on the right. Give each enemy the same name-and-bars treatment as a party member. The illustrated formation is a layout reference; use the roster of the encounter being played. |
| 3 | Character portrait | Reserve the lower-left area for the face of the acting playable character. Choose the expression from that character’s HP. |
| 4 | Skill row | Place the acting character’s skill icons in a horizontal row immediately to the right of the portrait. Align them along the bottom of the view. |
| 5 | Background | Fill the entire framed combat view behind the entities, labels, portrait and skill row. |

## Bars beneath each entity

Show HP and SP as bars without numeric values on the entity label. When HP decreases, the main fill drops first. A darker shade of the same colour lingers at the previous level, then smoothly catches up to the new value. The lag makes the loss visible even when the player is watching another combatant. Drive the animation from the HP change currently being presented so a later hit cannot appear during an earlier heal.

## Portrait on party turns

Show the presented actor’s portrait in region 3. See [acting controls and unit inspection](15e-active-turn-and-unit-inspection.md). The sketch specifies four HP reference points:

| HP | Portrait |
| --- | --- |
| 100% | Full |
| 70% | Serious |
| 40% | Injured |
| 10% | Weak |

B uses an optional human-cropped neutral face for all four states. Its labelled fallback uses the HP currently displayed: Full above 70%, Serious above 40% through 70%, Injured above 10% through 40%, and Weak at 10% or below. [Portrait export specification](06-art-and-audio.md#neutral-face-portraits-for-the-acting-ally)

## Skill reveal, order and hover

1. The portrait rises over 220 ms. The first skill starts rising at 120 ms and each subsequent slot starts 180 ms after its predecessor. Changing active allies sends the old portrait and skills down together over 160 ms, with their contents attached. When they clear, the new acting ally enters.
2. Display skills in acquisition order. A replacement inherits its predecessor’s slot. For example, replacing skill 1 makes the replacement the first icon to appear. A newly acquired fifth skill appends at the right and appears last. This defines the display behaviour for future progression.
3. Usable skills use their regular colours. Unusable skills appear greyed out.
4. When the pointer hovers over a skill, smoothly enlarge that icon and shift the neighbouring icons slightly outward to make room.

## Review examples

- In the 3v2 encounter, each unit’s name and both bars can be matched to its sprite. After a hit, the target’s main HP fill drops before the darker trailing fill.
- Hover two allies during Ifrit’s turn. Her row stays steady. Click Saria and read First Aid inside her panel.
- With a sample skill row, replace the first skill and append a fifth. The replacement still enters first and the addition enters last. Hover the middle icon to check that the icons on its left and right move outward.

## Decisions for the current encounters

- Each party turn starts with the acting ally’s preview. Only a presented party turn change switches its owner. [Sketch 2](15b-skill-details-and-targeting.md) confines skill use to the acting character and makes a valid drop the confirmation gesture.
- Increment A uses the trail for HP loss only. HP gains ease up, and SP updates directly.
- All icons respond to hover in fixed slot regions, including grey icons for unavailable skills. Drag an available skill from the acting ally’s row to a legal target to act.
- What is the smallest readable size for the letterboxed frame? Five-member parties and longer acquired skill rows are later layout considerations.

Until the designs settle these details, use the existing combat rules and ordered playback as the baseline. All visual and audio assets are human-made.
