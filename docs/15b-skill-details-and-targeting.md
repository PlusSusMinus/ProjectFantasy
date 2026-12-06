# Skill details and drag-to-target controls

Sketch 2 of 4 for the [combat menu redesign](15-combat-menu-redesign.md). Builds on the skill row in the [base combat view](15a-base-combat-view.md). Source sketch: `grafik(20261206-152930).webp`.

## Callout 6 — skill details

Clicking a skill icon opens its detail panel. The sketch shows a panel above the skill row, with a pointer connecting it visually to the inspected icon. The skill name is the most prominent line. Show the cost and damage information requested by the owner, together with the skill description shown in the drawing. Use the skill’s actual resource and cost, including zero for a free skill.

Clicking to inspect is safe. The player can read the details without choosing a target, spending SP or advancing the turn.

## Activating a skill

| Player input | Visible response | Combat effect |
| --- | --- | --- |
| Drag a usable skill from the skill row | The frames of **all** entities eligible for that skill smoothly brighten as the drag begins. This helps the player see the available choices before reaching one. | Preview only. Use the existing combat targeting rules. |
| Move across the battlefield while holding the skill | Eligible frames stay highlighted. Ineligible entities keep their normal frame appearance. | Crossing an entity does not submit an action. |
| Drop on a valid entity | End the drag highlight and begin the existing action feedback sequence if combat accepts the request. | Submit the skill once for the chosen target. The drop is the confirmation gesture. |
| Release outside a valid target | End the drag highlight. | No action, SP payment or turn advancement. |

Use the full target region, including transparent parts of an entity’s artwork, as in the existing client. Resolve availability and targets for the acting character. Inspecting another character’s skills does not grant them a turn.

## Playtest examples

- Click Sword Swing. Read its name, zero SP cost, damage information and description. The enemy HP bars should remain still.
- Drag Sword Swing in the two-enemy encounter. Both living enemy frames should brighten smoothly while the party frames retain their resting appearance. Drop on the reinforced enemy and verify that only that enemy takes the direct hit.
- Drag First Aid. Living allies, including Saria, should light up. Drag Shielding instead and check that Saria alone lights up.
- Release an attack over an ally or empty ground. Verify that HP, SP and turn ownership are unchanged and the drag highlights clear. After resizing, repeat a valid drop to check that target regions still align with the artwork.

## Details still open

- Does the detail panel stay visible, move, or close when dragging begins? How is it dismissed after an inspection-only click? If it overlaps a target, the player must still be able to reach that target.
- For damaging skills, should the initial panel show attack power, a damage formula, or an estimate that updates over each target? For healing and defensive skills, what should occupy the damage field?
- May players inspect a greyed-out skill to see its cost and why it is unavailable? Can they begin dragging directly from a resting icon or is a separate inspection click required first?

The redesign changes the mouse gesture used to submit an action. Existing combat validation, turn ownership, single execution and ordered playback still apply.
