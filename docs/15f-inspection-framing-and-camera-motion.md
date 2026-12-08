# Increment D polish — inspection framing and camera motion

**Owner playtest, 2026-12-07.** The owner played increment D and confirmed that the acting ally’s bottom row and click-to-inspect behaviour work as intended. Four presentation adjustments remain before the full increment E playtest. This addendum refines the [ally](15c-character-details.md) and [enemy](15d-enemy-details.md) inspection guides and carries forward the [acting-row decision](15e-active-turn-and-unit-inspection.md).

## 1. Move closer and center the opposite panel

On entry, smoothly frame the selected ally on the **left**, with the details panel centered both horizontally and vertically within the **right half** of the battlefield. Mirror the composition for an enemy. Position the panel relative to the usable letterboxed viewport, independently of the battlefield camera. Keep its header visible and let long content scroll inside the panel. The selected sprite, name, HP and SP stay readable and bright against the dimmed scene.

**Allies share Ifrit’s inspection zoom for the encounter.** Use 2.17877× in 2v1 and 2.45112× in 3v2. Apply that camera scale to each ally’s normal battlefield drawing, preserving its relative size, aspect ratio and foot alignment. Center the selected ally using its full rendered image bounds. Set one foot line for the party, leaving room above for the tallest rendered image and below for the name and bars. Once the close-up settles, switching allies pans horizontally at constant zoom. Differences in visible silhouette width are intentional.

**Enemies retain the 20% framing rule.** Aim for the visible figure, excluding transparent margins, to span one fifth of the playable viewport width. At 1200 pixels of playable width that is about 240 pixels. Fit the full pose, weapon and captions within the available height.

## 2–4. Respond to the click from the view already on screen

| Input | Required response |
| --- | --- |
| Click the selected unit again (2) | Treat the click as already satisfied, including during the initial zoom or a pan toward that unit. Continue the current movement or stay at rest. Keep the panel, scroll offset and expanded skill as they are. Match the battle instance ID so the two training dummies remain distinct. |
| Click another unit while inspecting (3) | Stay in inspection mode and glide directly from the **currently displayed** camera position to the new unit’s framing. Maintain close-up scale or ease any necessary scale adjustment during the same pan. Keep the backdrop dim. Update the panel to the new instance and its proper side. Rapid clicks should retarget the running motion toward the latest selection without playing a queue of old zooms. |
| Click empty battlefield space to deselect (4) | Ease the camera position and zoom back to the normal battlefield framing. Restore the scene’s brightness in step with the zoom-out. Use the same return transition for the existing inspection-dismissal shortcut. A click consumed by a panel control or a skill drop must not also dismiss or reopen inspection. |

Use elapsed time and tune entry, pan and exit by feel. A change of destination starts from the actual on-screen framing, including when the user dismisses mid-pan or selects a unit during the return. Keep full-unit hit regions aligned with the moving sprites. Restart should still clear pending camera motion and open a fresh encounter with its normal framing.

## Visual review before E

1. In 2v1, inspect Saria. Check the full pose and bars on the left and the panel centered on the right. Expand First Aid, click Saria again, and verify that the camera and expanded description stay steady. Repeat a click while the first zoom is still running.
2. In 3v2, inspect the 60-HP dummy, then click the 120-HP dummy while both are visible. Watch for one continuous pan and verify that the new panel identifies the reinforced enemy. Switch back to a visible ally to check the mirrored framing and panel placement.
3. Click empty space halfway through a pan. Check that the view eases out from that exact position and settles into the usual overview. Repeat using the dismissal shortcut. Check that camera motion and panel interaction leave the acting ally and its skill row intact.
4. At **1200 × 675** and **1024 × 768**, inspect Ifrit in 3v2. Let the move settle, click Astgenne, then click Saria. Check for a level foot line and steady magnification through both pans, with each selected ally’s artwork, name and bars fully visible. Inspect a dummy to compare the enemy framing.

**Scripted desktop verification.** The Ifrit → Astgenne → Saria sequence passed at both sizes. All three kept 2.45112× zoom throughout the pans and shared a foot line at 345.27 battlefield reference units. The full rendered images and captions fit beside the panel. In 2v1, Ifrit and Saria shared 2.17877×. Training Enemy retained its previous position and zoom in both encounters.

**Owner verification.** The owner subsequently reported that the combat-menu redesign passed manual playtesting. Increment E closes the redesign checkpoint.
