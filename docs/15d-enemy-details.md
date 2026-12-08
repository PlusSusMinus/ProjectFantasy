# Enemy details

Sketch 4 of 4 for the [combat menu redesign](15-combat-menu-redesign.md). Source sketch: `grafik(20261206-153756).webp`.

## Callout 14 — click an enemy to inspect it

Clicking an enemy in the [base combat view](15a-base-combat-view.md) opens the same inspection view described in [character details, callouts 7–13](15c-character-details.md). This sketch resolves the earlier question about whether enemies can be inspected.

| Element | Behaviour |
| --- | --- |
| Battlefield focus | Smoothly zoom toward the clicked enemy. Dim the surrounding battlefield while keeping that enemy, its name and both attached bars at their usual brightness. |
| Panel placement | The sketch places the enemy’s details on the **left**, with the focused enemy visible on the **right**. The ally sketch places its panel on the opposite side. |
| Panel contents | Show the selected enemy’s portrait and name, then its HP and SP bars with numeric values, status, read-only expandable skills with SP costs and effects, and short lore. Show a vertical scrollbar when the content overflows. The battlefield labels continue to use bars without numbers. Status icons are planned for a later increment. |
| Target identity | Read the selected enemy’s own values. In the current two-enemy encounter, Training Enemy and Reinforced Training Enemy share a sprite but have independent HP, SP and Ignite state. |

## Click and drop are different gestures

A click inspects the enemy without spending SP or advancing the turn. Releasing a dragged skill on that same enemy follows the [skill targeting rules](15b-skill-details-and-targeting.md). A valid drop submits the action once; that release must not also open the details panel.

## Desktop review

1. In a fresh two-enemy encounter, click Training Enemy. Check that the panel appears on the left, names Training Enemy and shows 60/60 HP. The focused enemy and its battlefield label should be visible on the right.
2. Inspect Reinforced Training Enemy. Its name and 120/120 HP should identify it even though it uses the same dummy sketch. After one enemy takes damage, inspect each again and compare its own displayed HP.
3. Compare an ally click with an enemy click. Both should give the same zoom, dimming and inspection behaviour, with room to see the selected unit beside the panel.
4. Drop a valid attack onto an enemy. Verify that the attack resolves once and its feedback remains visible.

## Shared inspection controls

Use the dummy artwork as the training enemy portrait fallback. Both enemies retain independent instance values. Escape, Close or a background click dismisses inspection. Click another visible unit to switch. Inspection is available during player input. See [acting controls and unit inspection](15e-active-turn-and-unit-inspection.md).
