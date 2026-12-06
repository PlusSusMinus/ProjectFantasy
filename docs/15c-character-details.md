# Character details

Sketch 3 of 4 for the [combat menu redesign](15-combat-menu-redesign.md). Source sketch: `grafik(20261206-153258).webp`. The red callout numbers below match the owner's annotations.

## Opening the view

Hovering over a playable character previews their portrait and skills in the [base combat view](15a-base-combat-view.md). Clicking the character opens their detail view. This is an inspection gesture. Dropping a dragged skill on an eligible character follows the [skill targeting interaction](15b-skill-details-and-targeting.md) and should resolve only that gesture.

| Callout | Element | Behaviour |
| --- | --- | --- |
| 7 | Focused character | Smoothly zoom the battlefield view toward the clicked character. Darken the surrounding scene while preserving the usual brightness of the selected sprite and its attached name, HP bar and SP bar. Keep the battlefield bars free of numbers. |
| 8 | Details window | Show a readable panel for the selected entity. The sketch places it on the right, leaving the focused character and their label visible beside it. |
| 9 | Portrait and name | Put the portrait in the panel’s upper-left corner and the entity’s name immediately to its right. Reuse the face asset and HP expression displayed for the same character in callout 3. |
| 10 | Detailed HP and SP | Show both bars with numeric HP and SP inside the details window. They should correspond to the same entity and displayed combat state as the battlefield bars. |
| 11 | Status | Place the status section below HP and SP. Reserve this area for the different status icons planned for a later increment. |
| 12 | Scrollbar | When the content exceeds the panel height, provide a vertical scrollbar along its right edge. Scrolling reveals the rest of the panel’s content. |
| 13 | Lore | Follow the status section with a short flavour description of the entity. Make the text reachable by scrolling when it falls below the visible area. |

## Review examples

- Click a party member whose HP is below maximum. Watch the zoom and dimming. The sprite and the name and bars beneath it should stay legible at their usual brightness. The portrait and name inside the panel should identify that same party member.
- Compare the two HP/SP displays. The battlefield uses bars alone, while the panel also exposes the values. Opening or scrolling the panel should leave HP, SP and turn ownership unchanged.
- Try short content and content that puts the lore below the fold. In the latter case, use the panel scrollbar to reach the last line. The selected entity should stay in focus while reading.
- Drop First Aid on a valid ally to check the distinction between inspection and skill targeting. That release should submit one action without also opening character details.

## Details still open

- The sketch shows a party member. Does clicking an enemy open this same panel? If so, what portrait should be used for an enemy without a face asset?
- How does the player close the view or switch directly to another entity? What happens to a previously inspected skill on return?
- Can inspection open during combat playback? If the details view can remain open during playback, how should it respond to new events?
- Is the portrait header fixed while the body scrolls, or does the entire panel scroll? Zoom amount, transition duration and dimming strength also remain to be chosen during visual review.
