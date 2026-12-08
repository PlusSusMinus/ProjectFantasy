# Character details

Sketch 3 of 4 for the [combat menu redesign](15-combat-menu-redesign.md). Source sketch: `grafik(20261206-153258).webp`. The red callout numbers below match the owner's annotations.

## Opening the view

The bottom strip stays on the acting ally. Clicking the character opens their detail view. This is an inspection gesture. Dropping a dragged skill on an eligible character follows the [skill targeting interaction](15b-skill-details-and-targeting.md) and should resolve only that gesture.

| Callout | Element | Behaviour |
| --- | --- | --- |
| 7 | Focused character | Smoothly zoom the battlefield view toward the clicked character. Darken the surrounding scene while preserving the usual brightness of the selected sprite and its attached name, HP bar and SP bar. Keep the battlefield bars free of numbers. |
| 8 | Details window | Show a readable panel for the selected entity. The sketch places it on the right, leaving the focused character and their label visible beside it. |
| 9 | Portrait and name | Put the portrait in the panel’s upper-left corner and the entity’s name immediately to its right. Use the inspected ally’s neutral crop for every HP state, or its named HP-expression fallback. |
| 10 | Detailed HP and SP | Show both bars with numeric HP and SP inside the details window. They should correspond to the same entity and displayed combat state as the battlefield bars. |
| 11 | Status | Place the status section below HP and SP. Reserve this area for the different status icons planned for a later increment. |
| 12 | Scrollbar | When the content exceeds the panel height, provide a vertical scrollbar along its right edge. Scrolling reveals the rest of the panel’s content. |
| 13 | Lore | Place read-only Skills above the lore. Click any entry for cost, description and effect. Follow the Skills section with a short flavour description of the entity. Make the text reachable by scrolling when it falls below the visible area. |

## Review examples

- Click a party member whose HP is below maximum. Watch the zoom and dimming. The sprite and the name and bars beneath it should stay legible at their usual brightness. The portrait and name inside the panel should identify that same party member.
- Compare the two HP/SP displays. The battlefield uses bars alone, while the panel also exposes the values. Opening or scrolling the panel should leave HP, SP and turn ownership unchanged.
- Try short content and content that puts the lore below the fold. In the latter case, use the panel scrollbar to reach the last line. The selected entity should stay in focus while reading.
- Drop First Aid on a valid ally to check the distinction between inspection and skill targeting. That release should submit one action without also opening character details.

## Inspection controls

During player input, click a unit to inspect or switch subjects. Escape, Close or a background click dismisses the view. Scroll the body below the fixed header. The acting row stays with its owner. [Enemy placement](15d-enemy-details.md) · [acting controls and unit inspection](15e-active-turn-and-unit-inspection.md)
